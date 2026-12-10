# CLI Performance Tests (hey / wrk / ab)

Zero-setup, single-command benchmarks. Best for quick smoke numbers — no scenario modeling, just raw latency and throughput.

## Prerequisites

- The stack running: `docker compose up -d` (from the repo root), gateway on `:8888`
- At least one of the tools:

| Tool | Install |
|---|---|
| **hey** | `scoop install hey` · `choco install hey` · `go install github.com/rakyll/hey@latest` |
| **wrk** | `brew install wrk` · `scoop install wrk` · WSL/`apt install wrk` |
| **ab** | `choco install httpd` (add its `bin/` to `PATH`) · ships with Apache/httpd · `apt install apache2-utils` |

## Files

| File | Purpose |
|---|---|
| `run-hey.ps1` | Runs all 3 endpoints with hey (PowerShell) |
| `run-ab.ps1` | Runs all 3 endpoints with ab (PowerShell) |
| `run-wrk.sh` | Runs all 3 endpoints with wrk (bash/WSL/macOS/Linux) |
| `post.lua` | wrk POST body script (form-urlencoded create-listing) |
| `post-listing.txt` | ab POST body file (no trailing newline — keep it that way) |

## Run

```powershell
# PowerShell (from benchmark/cli/)
.\run-hey.ps1
.\run-ab.ps1 -Requests 500
```

```bash
# bash / WSL / macOS
chmod +x run-wrk.sh
./run-wrk.sh
```

Single commands, if you prefer:

```powershell
# hey — reads (60 s, 10 concurrent)
hey -c 10 -z 60s "http://localhost:8888/api/listings?page_num=1&page_size=10"

# hey — write
hey -m POST -T "application/x-www-form-urlencoded" -d "user_id=1&listing_type=rent&price=5000" -c 5 -z 60s "http://localhost:8888/api/listings"

# ab — reads (500 requests, 10 concurrent)
ab -n 500 -c 10 "http://localhost:8888/api/listings?page_num=1&page_size=10"

# ab — write
ab -n 250 -c 5 -p .\post-listing.txt -T "application/x-www-form-urlencoded" "http://localhost:8888/api/listings"
```

```bash
# wrk — reads
wrk -t4 -c10 -d60s "http://localhost:8888/api/listings?page_num=1&page_size=10"

# wrk — write (uses post.lua)
wrk -t4 -c5 -d60s -s post.lua "http://localhost:8888/api/listings"
```

## Where to find latency & throughput

| Tool | Latency | Throughput |
|---|---|---|
| **hey** | `Latency distribution` — **50%, 90%, 99%** percentiles (ms); also `min / max / avg` in the header | **`Requests/sec`** line |
| **wrk** | `Latency Distribution` — **50%, 90%, 99%** percentiles (ms); `Latency (avg, stdev, max, ±stdev)` | **`Requests/sec`** line (also `Transfer/sec`) |
| **ab** | `50%, 90%, 99% percentile` lines (ms) under *Percentage of the requests served within a certain time*; also `min/mean/median/max` | **`Requests per second`** line (under *Time taken for tests*) |

Also check: **Non-2xx responses** (hey/ab) and **Non-2xx or failed responses** (wrk) — must be `0`.

## Tuning

- hey: `-c` concurrency, `-z` duration (e.g. `30s`, `2m`)
- ab: `-n` total requests, `-c` concurrency (no duration mode — it runs exactly `-n` requests)
- wrk: `-t` threads, `-c` connections, `-d` duration
- For max throughput, remember real clients have think time — CLI tools here run flat-out with no pauses.
