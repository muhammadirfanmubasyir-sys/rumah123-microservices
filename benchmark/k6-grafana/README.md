# k6 Performance Tests

k6 (Grafana) scripts — lightweight, scriptable load tests with a clean terminal summary.

## Prerequisites

- k6 installed: https://grafana.com/docs/k6/latest/get-started/installation/
  - Windows: `choco install k6` or `scoop install k6`
  - macOS: `brew install k6`
  - Docker: `docker run -i --rm grafana/k6 run - < script.js`
- The stack running: `docker compose up -d` (from the repo root), gateway on `:8888`

## Files

| Script | Endpoint | Target VUs |
|---|---|---|
| `read-listings.js` | `GET /api/listings` | 10 |
| `read-users.js` | `GET /api/users` | 10 |
| `create-listing.js` | `POST /api/listings` | 5 |
| `create-user.js` | `POST /api/users` | 5 |

Load shape: 10 s ramp-up → 60 s steady → 10 s ramp-down (`options.stages`).

## Run

From ``:

```bash
k6 run read-listings.js
k6 run read-users.js
k6 run create-listing.js
k6 run create-user.js
```

Custom base URL and exported JSON results:

```bash
k6 run --env BASE_URL=http://localhost:8888 --summary-export=results-read-listings.json read-listings.js
```

## Where to find latency & throughput

In the terminal **summary** at the end of the run:

- **Latency** → `http_req_duration` (milliseconds): `avg`, `min`, `med`, `max`, `p(90)`, `p(95)`. The `med` is p50, `p(95)` is p95.
- **Throughput** → `http_reqs`: the `rate` column is **requests per second** (total `count` ÷ duration).
- **Errors** → `http_req_failed` `rate` (should be `0.00%`).

Charts (optional): pipe to InfluxDB/Grafana with `--out influxdb=http://localhost:8086` or use `k6 run --summary-export=results.json` to post-process.

## Tuning

- **Base URL**: `--env BASE_URL=...` or edit the `BASE_URL` const.
- **VUs / duration**: edit `options.stages`.
- **Remove `sleep(1)`** from the script to measure raw maximum throughput (adds no think time).
- k6 exits non-zero if a `thresholds` entry fails — useful as a CI gate.
