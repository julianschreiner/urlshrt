package simulations;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

public class CacheHitResolveSimulation extends Simulation {

    private static String knownHash;

    HttpProtocolBuilder httpProtocol = http
            .baseUrl("http://urlsh.local")
            .acceptHeader("application/json")
            .contentTypeHeader("application/json");

    ScenarioBuilder scn = scenario("Resolve same hash repeatedly (cache hit)")
            .exec(
                    http("resolve request")
                            .get("/api/urlshortener/resolve")
                            .queryParam("hash", session -> knownHash)
                            .check(status().is(200))
            );

    @Override
    public void before() {
        try {
            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("http://urlsh.local/api/urlshortener/shorten"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString("{\"destinationUrl\": \"https://example.com\"}"))
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            JsonNode json = new ObjectMapper().readTree(response.body());
            String shortUrl = json.get("url").asText();
            knownHash = shortUrl.substring(shortUrl.lastIndexOf('/') + 1);
        } catch (Exception e) {
            throw new RuntimeException("Failed to seed known hash before load test", e);
        }
    }

    {
        setUp(
                scn.injectOpen(rampUsers(2_000).during(Duration.ofSeconds(30)))
        ).protocols(httpProtocol);
    }
}
