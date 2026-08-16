package simulations;

import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;

import java.time.Duration;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

public class ResolveSimulation extends Simulation {

    HttpProtocolBuilder httpProtocol = http
            .baseUrl("http://urlsh.local")
            .acceptHeader("application/json")
            .contentTypeHeader("application/json");

    ScenarioBuilder scn = scenario("Shorten then resolve")
            .exec(
                    http("shorten request")
                            .post("/api/urlshortener/shorten")
                            .body(StringBody("{\"destinationUrl\": \"https://example.com\"}"))
                            .check(jsonPath("$.url").saveAs("shortUrl"))
            )
            .exec(session -> {
                String shortUrl = session.getString("shortUrl");
                String hash = shortUrl.substring(shortUrl.lastIndexOf('/') + 1);
                return session.set("hash", hash);
            })
            .exec(
                    http("resolve request")
                            .get("/api/urlshortener/resolve")
                            .queryParam("hash", "#{hash}")
                            .check(status().is(200))
            );

    {
        setUp(
                scn.injectOpen(rampUsers(2_000).during(Duration.ofSeconds(30)))
        ).protocols(httpProtocol);
    }
}
