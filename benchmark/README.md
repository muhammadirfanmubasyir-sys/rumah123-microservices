# Benchmark — Performance Tests

Four alternative ways to run performance/load tests against the same target, so you can pick whichever fits your workflow.

| Tool | Folder | Style | Best for |
|---|---|---|---|
| **Gatling** | [`gatling/`](gatling/) | Java DSL, run via Maven | Rich HTML reports, CI pipelines, code-reviewed tests |
| **k6** | [`k6-grafana`](k6-grafana/) | JavaScript scripts | Quick modern CLI runs, threshold gates |
| **JMeter** | [`jmeter/`](jmeter/) | `.jmx` script | GUI-based tuning, team-wide familiarity |
| **CLI** | [`cli-hey-wrk-ab`](cli-hey-wrk-ab/) | hey / wrk / ab scripts | Zero-setup smoke benchmarks |

Each folder has its own `README.md` with install + run instructions and where to find **latency** and **throughput** numbers.

## 1. Start the stack (required for all tools)

From the repository root (Docker runs from **WSL** on this machine):

```bash
wsl -e bash -c "cd /mnt/d/PROJECTS/rumah123-microservices && docker compose up -d"
```

Wait ~30–60 seconds for Eureka registration, then verify the gateway is up:

```powershell
Invoke-WebRequest http://localhost:8888/api/listings -UseBasicParsing | Select-Object StatusCode
```

All benchmarks target the **API gateway** (`http://localhost:8888`) — the public entry point. The internal services are never hit directly.

| Endpoint | Method | Purpose |
|---|---|---|
| `/api/listings?page_num=1&page_size=10` | GET | Read-heavy workload |
| `/api/users?page_num=1&page_size=10` | GET | Read-heavy workload |
| `/api/listings` (form: `user_id`, `listing_type`, `price`) | POST | Write workload (hits Postgres) |

## 2. Standard load profile

All tools are pre-configured with the same profile so results are comparable:

| Scenario | Concurrency | Shape |
|---|---|---|
| Read (`GET /api/listings`, `GET /api/users`) | **100** | 10 s ramp-up → **60 s** steady → 10 s ramp-down |
| Write (`POST /api/listings`, `POST /api/users`) | **100** | 10 s ramp-up → **60 s** steady → 10 s ramp-down |
| ab (fixed-count mode) | **100** | **1000 requests** per endpoint (ab has no duration mode) |

Each benchmark type writes its output into a `result/` folder next to the script:

```
benchmark/
├── gatling/result/          # console logs + copied HTML reports
├── k6-grafana/result/       # *.txt summaries + *.json (--summary-export)
├── jmeter/result/           # results.jtl + HTML report/ + console log
└── cli-hey-wrk-ab/
    ├── hey/result/          # hey-*.txt
    ├── ab/result/           # ab-*.txt
    └── wrk/result/          # wrk-*.txt
```

## 3. How to read latency & throughput (summary)

| Tool | Latency | Throughput |
|---|---|---|
| Gatling | HTML report → *Response Time* percentiles (median, p95, p99) | HTML report → *Throughput* (req/s) in the statistics table |
| k6 | Terminal summary → `http_req_duration` (avg, med, p95) | Terminal summary → `http_reqs` `rate` (req/s) |
| JMeter | HTML report → *Apdex & Statistics* / *Response Times Over Time* | HTML report → *Requests per Second* (Under Time → Throughput) |
| hey | `Latency distribution` (50%, 90%, 99%) | `Requests/sec` |
| wrk | `Latency Distribution` (50%, 90%, 99%) | `Requests/sec` |
| ab | `50%, 90%, 99% percentile` | `Requests per second` |

## 4. Benchmark etiquette

- **Warm up first**: the first run is slower (JIT, connection pools, Hikari warm-up). Discard run #1 or run each test twice.
- **Run on a quiet machine** — ideally the load generator is not the same box as the stack (or accept the overhead).
- **Writes grow the database**: `POST` tests keep inserting rows; the listing table grows across runs (fine for benchmarking, but reset with `docker compose down -v` + `up -d` if you want a clean slate).
- **Compare like with like**: same tool, same profile, same machine, same data size.
