# CLI Performance Tests (hey / wrk / ab)

Zero-setup, single-command benchmarks. Best for quick smoke numbers — no scenario modeling, just raw latency and throughput.

## Prerequisites

- The stack running (Docker from **WSL**): gateway on `:8888`
- At least one of the tools (each lives in its own subfolder):

| Tool | Folder | Install |
|---|---|---|
| **hey** | [`hey/`](hey/) | `scoop install hey` · `go install github.com/rakyll/hey@latest` |
| **wrk** | [`wrk/`](wrk/) | WSL: `apt install wrk` · macOS: `brew install wrk` |
| **ab** | [`ab/`](ab/) | `choco install httpd` (add its `bin/` to `PATH`) · `apt install apache2-utils` |

## Load profile

| Tool | Mode | Setting |
|---|---|---|
| hey | duration | **100 concurrent**, 60 s per endpoint |
| wrk | duration | **100 connections**, 60 s per endpoint |
| ab | fixed count | **1000 requests**, 100 concurrent per endpoint |

Every run writes its output into the tool's `result/` folder (`hey/result/`, `ab/result/`, `wrk/result/`).

## Files

| File | Purpose |
|---|---|
| `hey/run.ps1` | All 3 endpoints with hey (PowerShell) |
| `ab/run.ps1` | All 3 endpoints with ab (PowerShell) |
| `ab/post-listing.txt` | ab POST body (no trailing newline — keep it that way) |
| `wrk/run.sh` | All 3 endpoints with wrk (bash/WSL/macOS/Linux) |
| `wrk/post.lua` | wrk POST body script (form-urlencoded create-listing) |

## Run

```powershell
# PowerShell (from benchmark/cli-hey-wrk-ab/)
.\hey\run.ps1
.\ab\run.ps1
```

```bash
# wrk from WSL (Docker/WSL machine)
wsl -e bash /mnt/d/PROJECTS/rumah123-microservices/benchmark/cli-hey-wrk-ab/wrk/run.sh

# or directly on macOS/Linux
chmod +x wrk/run.sh && ./wrk/run.sh
```

Single commands, if you prefer:

```powershell
# hey — reads (60 s, 100 concurrent)
hey -c 100 -z 60s "http://localhost:8888/api/listings?page_num=1&page_size=10"

# hey — write
hey -m POST -T "application/x-www-form-urlencoded" -d "user_id=1&listing_type=rent&price=5000" -c 100 -z 60s "http://localhost:8888/api/listings"

# ab — reads (1000 requests, 100 concurrent)
ab -n 1000 -c 100 "http://localhost:8888/api/listings?page_num=1&page_size=10"

# ab — write
ab -n 1000 -c 100 -p .\ab\post-listing.txt -T "application/x-www-form-urlencoded" "http://localhost:8888/api/listings"
```

```bash
# wrk — reads
wrk -t4 -c100 -d60s "http://localhost:8888/api/listings?page_num=1&page_size=10"

# wrk — write (uses post.lua)
wrk -t4 -c100 -d60s -s post.lua "http://localhost:8888/api/listings"
```

## Where to find latency & throughput

| Tool | Latency | Throughput | Saved to |
|---|---|---|---|
| **hey** | `Latency distribution` — **50%, 90%, 99%** percentiles (ms); also `min / max / avg` | **`Requests/sec`** line | `hey/result/*.txt` |
| **wrk** | `Latency Distribution` — **50%, 90%, 99%** percentiles (ms); `Latency (avg, stdev, max, ±stdev)` | **`Requests/sec`** line (also `Transfer/sec`) | `wrk/result/*.txt` |
| **ab** | `50%, 90%, 99% percentile` lines (ms) under *Percentage of the requests served within a certain time*; also `min/mean/median/max` | **`Requests per second`** line (under *Time taken for tests*) | `ab/result/*.txt` |

Also check: **Non-2xx responses** (hey/ab) and **Non-2xx or failed responses** (wrk) — must be `0`.

## Tuning

- hey: `-c` concurrency, `-z` duration (e.g. `30s`, `2m`)
- ab: `-n` total requests, `-c` concurrency (no duration mode — it runs exactly `-n` requests)
- wrk: `-t` threads, `-c` connections, `-d` duration
- For max throughput, remember real clients have think time — CLI tools here run flat-out with no pauses.
