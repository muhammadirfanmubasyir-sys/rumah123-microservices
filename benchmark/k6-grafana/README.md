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
| `read-listings.js` | `GET /api/listings` | **100** |
| `read-users.js` | `GET /api/users` | **100** |
| `create-listing.js` | `POST /api/listings` | **100** |
| `create-user.js` | `POST /api/users` | **100** |

Load shape: 10 s ramp-up → **60 s** steady → 10 s ramp-down (`options.stages`).

## Run

From `benchmark/k6-grafana/` (results land in `result/`):

```powershell
foreach ($s in 'read-listings','read-users','create-listing','create-user') {
  k6 run --summary-export="result\$s.json" "$s.js" 2>&1 | Tee-Object -FilePath "result\$s.txt"
}
```

Or a single script:

```bash
k6 run --summary-export=result/read-listings.json read-listings.js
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
