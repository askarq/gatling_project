package mypackage;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;

public class ApiToKafkaCombinedSimulation extends Simulation {

    HttpProtocolBuilder httpProtocol =
        http.baseUrl("http://186.246.49.19:9093")
            .contentTypeHeader("application/json")
            .acceptHeader("application/json");

    ChainBuilder postToKafkaOut = exec(session -> {
            int randomNum = ThreadLocalRandom.current().nextInt(10000000, 99999999);
            String txName = ThreadLocalRandom.current().nextBoolean() ? "prepared" : "error";
            return session.set("randomId", "mdmid-" + randomNum).set("txName", txName);
        })
        .exec(
            http("API to Kafka Out")
                .post("/api/emulate/out")
                .body(StringBody("{\"id\":\"#{randomId}\",\"transaction_name\":\"#{txName}\"}"))
                .check(status().is(session -> "prepared".equals(session.getString("txName")) ? 200 : 500))
        );

    ChainBuilder postToKafkaRs = exec(session -> {
            int randomNum = ThreadLocalRandom.current().nextInt(10000000, 99999999);
            String txName = ThreadLocalRandom.current().nextBoolean() ? "execute" : "error_response";
            return session.set("randomId", "mdmid-" + randomNum).set("txName", txName);
        })
        .exec(
            http("API to Kafka Rs")
                .post("/api/emulate/rs")
                .body(StringBody("{\"id\":\"#{randomId}\",\"transaction_name\":\"#{txName}\"}"))
                .check(status().is(session -> "execute".equals(session.getString("txName")) ? 201 : 409))
        );

    ScenarioBuilder scn = scenario("Combined API Scenario")
        .exec(postToKafkaOut)
        .pause(1)
        .exec(postToKafkaRs);

    {
        if ("debug".equals(System.getProperty("load"))) {
            setUp(scn.injectOpen(atOnceUsers(1))).protocols(httpProtocol);
        } else {
            setUp(scn.injectOpen(
                incrementUsersPerSec(3)
                    .times(2)
                    .eachLevelLasting(Duration.ofSeconds(20))
                    .startingFrom(3)
            )).protocols(httpProtocol).maxDuration(Duration.ofSeconds(60));
        }
    }
}