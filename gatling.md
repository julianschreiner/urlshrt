Setting up Gatling in your Maven project — step by step

Total time: ~30-40 min for first setup + one working simulation.

1. Add the Gatling Maven plugin (~5 min)

In pom.xml, add to <build><plugins>:
<plugin>
<groupId>io.gatling</groupId>
<artifactId>gatling-maven-plugin</artifactId>
<version>4.16.0</version>
</plugin>
Check Maven Central for the current version — Gatling ships frequently. Note: Gatling simulations are written in Java (or
Scala/Kotlin) — the plugin compiles a separate source root, so no extra language toolchain needed since you're already on Java 21.

2. Create the simulation source folder (~2 min)

Gatling convention: src/test/java/ (or a dedicated src/gatling/java/ if you configure it) — simplest is to drop simulations under
src/test/java/simulations/. Create that package.

3. Write your first simulation class (~15 min)

A Gatling simulation has three parts — HTTP protocol config, a scenario (the sequence of calls a "user" makes), and a load
injection profile (how many users, ramp pattern). Skeleton shape (not code, just structure to know before you write it):
class ResolveSimulation extends Simulation {
HttpProtocolBuilder httpProtocol = http.baseUrl("http://localhost:8080");

      ScenarioBuilder scn = scenario("Resolve hash")
          .exec(http("resolve request")
              .get("/api/urlshortener/resolve?hash=SOME_KNOWN_HASH"));
              
      setUp(
          scn.injectOpen(rampUsers(100).during(30))
      ).protocols(httpProtocol);
}
Key decision for you: you need real hashes to test /resolve against — since hashes only exist after /shorten creates them, either
(a) chain a /shorten call first in the scenario and feed its response into /resolve, or (b) pre-seed known hashes via your
HashPoolCreateService/admin endpoint and hardcode/feed a list. I'd lean (a) — it exercises the full path and doesn't need test
fixtures.

4. Run it (~2 min)

./mvnw gatling:test
Produces an HTML report under target/gatling/<simulation-name>-<timestamp>/index.html — open it in a browser for latency
percentiles, throughput, error breakdown.

5. Point it at what actually matters for your system (~10 min thinking, not typing)

Given your architecture, the two scenarios worth separating:
- /shorten under load — stresses AvailableHashesRepository.lockNextHash() (row-locking contention under concurrent writers) and
  the DB insert path
- /resolve under load — stresses the Redis cache hit path mostly, DB fallback only on miss — so vary your test between "always
  cache hit" (repeat same hash) vs "always cache miss" (unique hashes each time, forces DB) to see both paths separately

That split matters more than raw RPS numbers — it tells you which layer breaks first.

Ping me if you hit plugin config issues or want a second pass reviewing your simulation once you've drafted it.
