package kafka;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.github.amerousful.kafka.javaapi.KafkaDsl.*;

import io.gatling.javaapi.core.*;
import io.github.amerousful.kafka.javaapi.KafkaProtocolBuilder;

import java.time.Duration;
import java.util.Collections;
import java.util.function.Function;

public class KafkaSimulation extends Simulation {

    FeederBuilder<String> messageFeeder = csv("messages.csv").random();

    KafkaProtocolBuilder kafkaProtocol = kafka
        .broker(KafkaBroker("localhost", 9092))
        .acks("1")
        .producerIdenticalSerializer("org.apache.kafka.common.serialization.StringSerializer")
        .consumerIdenticalDeserializer("org.apache.kafka.common.serialization.StringDeserializer")
        .replyTimeout(30)
        .matchByKey()
        .replyConsumerName("gatling-load-test-consumer");

    ChainBuilder fireAndForget = exec(
        kafka("Fire and forget")
            .send()
            .topic("input-topic")
            .payload("#{message}")
            .key("#{id}")
            .header("source", "gatling-test")
            .headers(Collections.singletonMap("timestamp", "#{timestamp}"))
    );

    ChainBuilder requestReply = exec(
        kafka("Request with reply")
            .requestReply()
            .topic("input-topic")
            .payload("{\"m\": \"#{message}\"}")
            .replyTopic("output-topic")
            .key("#{id}")
            .check(jsonPath("$.m").is("#{message}_processed"))
    );

    ScenarioBuilder fireAndForgetScenario = scenario("Fire and forget scenario")
        .feed(messageFeeder)
        .exec(fireAndForget);

    ScenarioBuilder requestReplyScenario = scenario("Request with reply scenario")
        .feed(messageFeeder)
        .exec(requestReply);

    {
        setUp(
            fireAndForgetScenario.injectOpen(
                rampUsers(10).during(10),
                constantUsersPerSec(5).during(30)
            ),
            requestReplyScenario.injectOpen(
                rampUsers(5).during(10),
                constantUsersPerSec(2).during(20)
            )
        ).protocols(kafkaProtocol)
         .maxDuration(Duration.ofMinutes(2));
    }
}