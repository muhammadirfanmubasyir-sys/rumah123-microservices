package benchmark;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

import io.gatling.javaapi.core.*;
import io.gatling.javaapi.http.*;

import java.time.Duration;

public class CreateListingSimulation extends Simulation {

    private static final String BASE_URL = "http://localhost:8888";

    HttpProtocolBuilder httpProtocol = http
            .baseUrl(BASE_URL)
            .acceptHeader("application/json");

    ScenarioBuilder scn = scenario("Create Listing")
            .exec(http("POST /api/listings")
                    .post("/api/listings")
                    .formParam("user_id", "1")
                    .formParam("listing_type", "rent")
                    .formParam("price", "5000")
                    .check(status().is(201)));

    {
        setUp(scn.injectClosed(
                rampConcurrentUsers(0).to(100).during(Duration.ofSeconds(10)),
                constantConcurrentUsers(100).during(Duration.ofSeconds(60)),
                rampConcurrentUsers(100).to(0).during(Duration.ofSeconds(10))
        )).protocols(httpProtocol);
    }
}
