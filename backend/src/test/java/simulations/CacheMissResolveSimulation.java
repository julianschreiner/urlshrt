package simulations;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.gatling.javaapi.core.ScenarioBuilder;
import io.gatling.javaapi.core.Simulation;
import io.gatling.javaapi.http.HttpProtocolBuilder;
import io.lettuce.core.RedisClient;
import io.lettuce.core.api.StatefulRedisConnection;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static io.gatling.javaapi.core.CoreDsl.*;
import static io.gatling.javaapi.http.HttpDsl.*;

public class CacheMissResolveSimulation extends Simulation {

    private static final int SEED_COUNT = 2_000;
    private static final Queue<String> uncachedHashes = new ConcurrentLinkedQueue<>();

    HttpProtocolBuilder httpProtocol = http
            .baseUrl("http://urlsh.local")
            .acceptHeader("application/json")
            .contentTypeHeader("application/json");

    ScenarioBuilder scn = scenario("Resolve distinct hashes (cache miss)")
            .exec(session -> session.set("hash", uncachedHashes.poll()))
            .exec(
                    http("resolve request")
                            .get("/api/urlshortener/resolve")
                            .queryParam("hash", "#{hash}")
                            .check(status().is(200))
            );

    @Override
    public void before() {
        try {
            HttpClient client = HttpClient.newHttpClient();
            ObjectMapper mapper = new ObjectMapper();

            ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
            List<Future<?>> futures = new ArrayList<>(SEED_COUNT);
            try {
                for (int i = 0; i < SEED_COUNT; i++) {
                    futures.add(executor.submit(() -> {
                        HttpRequest request = HttpRequest.newBuilder()
                                .uri(URI.create("http://urlsh.local/api/urlshortener/shorten"))
                                .header("Content-Type", "application/json")
                                .POST(HttpRequest.BodyPublishers.ofString(
                                        "{\"destinationUrl\": \"https://example.com\"}"))
                                .build();
                        HttpResponse<String> response =
                                client.send(request, HttpResponse.BodyHandlers.ofString());

                        JsonNode json = mapper.readTree(response.body());
                        String shortUrl = json.get("url").asText();
                        uncachedHashes.add(shortUrl.substring(shortUrl.lastIndexOf('/') + 1));
                        return null;
                    }));
                }
            } finally {
                executor.shutdown();
                executor.awaitTermination(10, TimeUnit.MINUTES);
            }

            int failures = 0;
            for (Future<?> future : futures) {
                try {
                    future.get();
                } catch (ExecutionException e) {
                    failures++;
                }
            }
            if (failures > 0) {
                throw new RuntimeException(failures + " of " + SEED_COUNT + " seed requests failed"
                        + " — cache-miss scenario will run short on hashes");
            }

            RedisClient redisClient = RedisClient.create("redis://localhost:6379");
            try (StatefulRedisConnection<String, String> connection = redisClient.connect()) {
                connection.sync().flushall();
            } finally {
                redisClient.shutdown();
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to seed uncached hashes before load test", e);
        }
    }

    {
        setUp(
                scn.injectOpen(rampUsers(SEED_COUNT).during(Duration.ofSeconds(30)))
        ).protocols(httpProtocol);
    }
}
