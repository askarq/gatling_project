package emulator;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;
import java.time.Duration;

public class EmulatorSimulation extends Simulation {

    HttpProtocolBuilder httpProtocol =
        http.baseUrl("http://186.246.49.19:9093")
            .contentTypeHeader("application/json")
            .acceptHeader("application/json");

    ChainBuilder emulateIn = exec(
        http("POST /api/emulate/in")
            .post("/api/emulate/in")
            .body(StringBody("{\"id\":\"mdmid-1231\", \"transaction_name\":\"error_response\"}"))
            .check(status().is(200))
    );

    ChainBuilder emulateOut = exec(
        http("POST /api/emulate/out (prepared)")
            .post("/api/emulate/out")
            .body(StringBody("{\"id\":\"mdmid-1231\", \"transaction_name\":\"prepared\"}"))
            .check(status().is(200))
    );

    ChainBuilder emulateRs = exec(
        http("POST /api/emulate/rs (execute)")
            .post("/api/emulate/rs")
            .body(StringBody("{\"id\":\"mdmid-1231\", \"transaction_name\":\"execute\"}"))
            .check(status().is(201))
    );

    ScenarioBuilder users = scenario("Emulator load test")
        .exec(emulateIn)
        .pause(1)
        .exec(emulateOut)
        .pause(1)
        .exec(emulateRs);

    {
        setUp(
            users.injectOpen(
                rampUsers(10).during(10),
                constantUsersPerSec(2).during(30)
            )
        ).protocols(httpProtocol)
         .maxDuration(Duration.ofMinutes(1));
    }
}