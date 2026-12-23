package mypackage;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;

import java.time.Duration;

public class EmulateSimulation extends Simulation {

    HttpProtocolBuilder httpProtocol =
        http.baseUrl("http://186.246.49.19:9093")
            .contentTypeHeader("application/json")
            .acceptHeader("application/json");

    ChainBuilder postEmulate = exec(
        http("Emulate POST")
            .post("/api/emulate/in")
            .body(StringBody("{\"id\":\"mdmid-1231\",\"transaction_name\":\"error_response\"}"))
            .check(status().is(200))
    );

    ScenarioBuilder scn = scenario("Emulate Scenario")
        .exec(postEmulate);

    {
        setUp(
            scn.injectOpen(
                rampUsers(10).during(Duration.ofSeconds(10)),
                constantUsersPerSec(5).during(Duration.ofSeconds(30))
            )
        ).protocols(httpProtocol)
         .maxDuration(Duration.ofMinutes(2));
    }
}