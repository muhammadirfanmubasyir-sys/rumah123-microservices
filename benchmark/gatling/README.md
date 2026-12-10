# Gatling Performance Tests

Code-as-test simulations written in the **Gatling Java DSL**, run via Maven. Produces a detailed HTML report with latency percentiles and throughput charts.

## Prerequisites

- JDK 11–25 and Maven 3.6+
- The stack running: `docker compose up -d` (from the repo root), gateway on `:8888`

## Files

| Simulation | Endpoint | Virtual users |
|---|---|---|
| `ReadListingsSimulation` | `GET /api/listings` | 10 |
| `ReadUsersSimulation` | `GET /api/users` | 10 |
| `CreateListingSimulation` | `POST /api/listings` | 5 |

Load shape for each: 10 s ramp-up → 60 s steady → 10 s ramp-down (edit the `injectOpen(...)` block to change it).

## Run

From `benchmark/gatling/`:

```bash
# run one simulation (required: there are 3, so always pick one)
mvn gatling:test -Dgatling.simulationClass=benchmark.ReadListingsSimulation

mvn gatling:test -Dgatling.simulationClass=benchmark.ReadUsersSimulation

mvn gatling:test -Dgatling.simulationClass=benchmark.CreateListingSimulation
```

Without `-Dgatling.simulationClass`, Maven runs in interactive mode and prompts you to choose.

## Where to find latency & throughput

After the run, open the report printed in the console (also under `target/gatling/<simulation>-<timestamp>/index.html`):

- **Latency** → *Statistics* table: `Response Time` columns — **median, 95th pct, 99th pct** (ms). Charts: *Response Time Over Time*, *Response Time Distribution*.
- **Throughput** → *Statistics* table: **`Requests/s`** row/column (overall and per request name). Chart: *Requests per Second Over Time*.
- **Errors** → `KO` column / *Failures* panel (should be 0).

## Tuning

- **Base URL**: edit `BASE_URL` in the simulation class (default `http://localhost:8888`).
- **Users / duration**: change the three `rampConcurrentUsers` / `constantConcurrentUsers` steps.
- **CI**: exit code is non-zero if a simulation fails (e.g., an assertion fails or the target is unreachable).
