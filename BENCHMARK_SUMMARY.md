# Benchmark Summary

**Date:** 2026-12-10 · **Target:** API gateway `http://localhost:8888` · **Stack:** Docker (WSL), Spring Boot 4.2.0 microservices

## Load profile

| Setting | Value |
|---|---|
| Concurrency | **100** (all tools) |
| Duration | **60 s** steady per endpoint (k6/Gatling/JMeter/hey/wrk) |
| ab | **1000 requests @ 100 concurrent** per endpoint (fixed-count mode) |
| Shape | 10 s ramp-up → 60 s steady → 10 s ramp-down |
| Endpoints | `GET /api/listings`, `GET /api/users`, `POST /api/listings` (form) |

Raw outputs: `benchmark/<tool>/result/` (see [benchmark/README.md](benchmark/README.md)).

## Results by tool

### k6 — 100 VUs, 1 s think time

| Script | RPS | avg | p50 | p90 | p95 | max | Failed |
|---|---|---|---|---|---|---|---|
| read-listings | 82.5 | 55.1 ms | 13.5 ms | 123.1 ms | 247.8 ms | 1.49 s | 0% |
| read-users | 85.5 | 21.7 ms | 9.4 ms | 38.2 ms | 77.0 ms | 886 ms | 0% |
| create-listing | 86.6 | 12.5 ms | 9.4 ms | 18.0 ms | 24.8 ms | 172 ms | 0% |
| create-user | 86.1 | 11.8 ms | 9.4 ms | 16.8 ms | 22.3 ms | 179 ms | 0% |

### Gatling — 100 concurrent users (closed model)

| Simulation | Requests | RPS | mean | p50 | p95 | p99 | max | KO |
|---|---|---|---|---|---|---|---|---|
| ReadListings | 7,694 | 96.2 | 902 ms | 905 ms | 1,382 ms | 1,748 ms | 2,078 ms | 0 |
| ReadUsers | 7,696 | 95.0 | 906 ms | 934 ms | 1,380 ms | 1,469 ms | 1,610 ms | 0 |
| CreateListing | 8,457 | 104.4 | 825 ms | 841 ms | 1,263 ms | 1,608 ms | 1,828 ms | 0 |

HTML reports: `benchmark/gatling/result/<Simulation>/index.html`.

### JMeter — 100 threads, 10 s ramp, 60 s, 1 s think time (mixed workload)

| Label | Throughput |
|---|---|
| GET /api/listings | 30.8/s |
| GET /api/users | 31.0/s |
| POST /api/listings | 31.0/s |
| **Total** | **90.7/s** (5,328 samples, 0 errors) |

| avg | p50 | p90 | p95 | p99 | max |
|---|---|---|---|---|---|
| 18.7 ms | 13 ms | 30 ms | 50 ms | 98.7 ms | 342 ms |

HTML report: `benchmark/jmeter/result/report/index.html`.

### hey — 100 concurrent, 60 s

| Endpoint | Requests/sec | p50 | p90 | p99 | Errors |
|---|---|---|---|---|---|
| GET /api/listings | 217.0 | 430 ms | 784 ms | 1,288 ms | 0 |
| GET /api/users | 335.5 | 266 ms | 516 ms | 808 ms | 0 |
| POST /api/listings | 344.5 | 256 ms | 486 ms | 801 ms | 0 (20,000×201) ¹ |

¹ POST run in count mode (`-n 20000`) — hey's `-z` duration mode corrupts the summary when in-flight requests hit the cutoff.

### ab — 1000 requests @ 100 concurrent (no keep-alive ²)

| Endpoint | Requests/sec | p50 | p90 | p99 | Failed |
|---|---|---|---|---|---|
| GET /api/listings | 74.9 | 1,325 ms | 1,582 ms | 1,733 ms | 0 |
| GET /api/users | 123.6 | 755 ms | 960 ms | 1,052 ms | 0 |
| POST /api/listings | 122.1 | 714 ms | 1,077 ms | 1,281 ms | 0 |

² `ab -k` fails against the Netty gateway on Windows (`apr_pollset_poll` timeout) — runs use ab's default one-connection-per-request mode, so latency includes TCP connect.

### wrk — 4 threads, 100 connections, 60 s (run from WSL)

| Endpoint | Requests/sec | avg | p50 | p90 | p99 | max | Requests | Errors |
|---|---|---|---|---|---|---|---|---|
| GET /api/listings | 78.4 | 1,290 ms | 1.22 s | 1.95 s | 3.38 s | 5.19 s | 4,708 | 0 |
| GET /api/users | 390.2 | 265 ms | 233 ms | 472 ms | 764 ms | 1.29 s | 23,427 | 0 |
| POST /api/listings | 465.6 | 220 ms | 201 ms | 380 ms | 590 ms | 1.04 s | 27,961 | 0 |

## Cross-tool comparison (same endpoint, no think time)

| Endpoint | Gatling | hey | ab | wrk |
|---|---|---|---|---|
| GET /api/listings | 96 rps / p95 1.38 s | 217 rps / p99 1.29 s | 75 rps / p99 1.73 s | 78 rps / p99 3.38 s |
| GET /api/users | 95 rps / p95 1.38 s | 336 rps / p99 0.81 s | 124 rps / p99 1.05 s | 390 rps / p99 0.76 s |
| POST /api/listings | 104 rps / p95 1.26 s | 344 rps / p99 0.80 s | 122 rps / p99 1.28 s | 466 rps / p99 0.59 s |

## Caveats

- **Think time**: k6 and JMeter scripts include 1 s sleep between requests → low effective in-flight concurrency and small latencies; rps ≈ `VUs / (1 s + latency)`. For raw max throughput, remove the sleep/timer.
- **Ordering bias**: benchmarks ran sequentially over ~25 min; write tests inserted **~70k+ rows** into `listings`, so `/api/listings` reads degraded during the session (hey early: 217 rps → ab/wrk late: ~78 rps). Reset with `docker compose down -v` before comparing runs.
- **ab** has no duration mode (fixed `-n`) and no keep-alive on this stack — not directly comparable to the keep-alive tools.
- **wrk** needs `--latency` for percentiles and `--timeout 10s` (default 2 s caused socket timeouts).
- First run of each tool is a warm-up (JIT, connection pools) — discard or rerun for stable numbers.
