# JMeter Performance Test

A single `.jmx` plan that runs a mixed workload (2 reads + 1 write per iteration) through the API gateway.

## Prerequisites

- Apache JMeter 5.6+ (https://jmeter.apache.org/download_jmeter.cgi)
  - Windows: `choco install jmeter` or download the zip and add `bin/` to `PATH`
  - macOS: `brew install jmeter`
- The stack running: `docker compose up -d` (from the repo root), gateway on `:8888`

## What the plan does

- **100 virtual users**, 10 s ramp-up, runs for **60 s** (`ThreadGroup.duration`), 1 s think time between requests
- Each iteration executes, in order:
  1. `GET /api/listings?page_num=1&page_size=10`
  2. `GET /api/users?page_num=1&page_size=10`
  3. `POST /api/listings` (form: `user_id=1`, `listing_type=rent`, `price=5000`)
- Target: `localhost:8888` — change `BASE_URL` / `PORT` in the plan's *User Defined Variables*

## Run (non-GUI — recommended for benchmarking)

```bash
cd benchmark/jmeter
jmeter -n -t rumah123-benchmark.jmx -l result/results.jtl -e -o result/report
```

- `-n` non-GUI, `-l` raw sample log, `-e -o` generate the HTML report (folder must not exist/be empty)

Windows (PowerShell):

```powershell
jmeter -n -t .\rumah123-benchmark.jmx -l .\result\results.jtl -e -o .\result\report
```

Then open `result/report/index.html` in a browser. Raw samples: `result/results.jtl`.

## Where to find latency & throughput

In the HTML report (`result/report/index.html`):

- **Latency** →
  - *Apdex & Statistics* table: **Median, 90th, 95th, 99th percentile** columns (ms), plus Average/Min/Max — filtered per sampler label (`GET /api/listings`, `GET /api/users`, `POST /api/listings`)
  - *Response Times Over Time* and *Response Times Distribution* charts
- **Throughput** →
  - *Apdex & Statistics* table: **`req/s`** column (per label and total)
  - *Over Time → Throughput* chart (requests per second over the test)
- **Errors** → *Errors* section / `%` column in statistics (should be 0 for reads; watch `POST` if the DB fills up)

Without the HTML report, open the same numbers via **Analysis** of `result/results.jtl`, or run with GUI and add a *Summary Report* listener (already in the plan).

## Tuning

- **Users / ramp / duration**: Thread Group → `ThreadGroup.num_threads`, `ThreadGroup.ramp_time`, `ThreadGroup.duration` (seconds)
- **Think time**: the `Think Time 1s` Constant Timer (remove it for max-throughput runs)
- **Endpoint mix**: enable/disable samplers in the tree; each keeps its own label in the report
- Never run JMeter GUI during a real benchmark — GUI mode distorts results.
