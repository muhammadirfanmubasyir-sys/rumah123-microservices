package benchmark;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;

import java.time.Duration;

public class ReadUsersSimulation extends Simulation {

    private static final String BASE_URL = "http://localhost:8888";

    HttpProtocolBuilder httpProtocol = http
            .baseUrl(BASE_URL)
            .acceptHeader("application/json");

    ScenarioBuilder scn = scenario("Read Users")
            .exec(http("GET /api/users")
                    .get("/api/users?page_num=1&page_size=10")
                    .check(status().is(200))
                    .check(jsonPath("$.users").exists()));

    {
        setUp(scn.injectClosed(
                rampConcurrentUsers(0).to(100).during(Duration.ofSeconds(10)),
                constantConcurrentUsers(100).during(Duration.ofSeconds(60)),
                rampConcurrentUsers(100).to(0).during(Duration.ofSeconds(10))
        )).protocols(httpProtocol);
    }
}
