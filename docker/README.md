# Docker execution

Start Selenium Grid:
```bash
docker compose -f docker/docker-compose-grid.yml up -d
```

Run the suite against Grid:
```bash
./scripts/run-grid.sh
```

Stop Grid:
```bash
docker compose -f docker/docker-compose-grid.yml down
```


## Architecture notes

- The shared compose files no longer force `linux/amd64` for Chrome or Edge nodes. This keeps Apple Silicon Macs on the smoother multi-arch path by default while still allowing teams to add local overrides if they truly need x86 emulation.
- `./scripts/run-grid.sh` and `./scripts/run-grid.ps1` default to Firefox, `http://localhost:4444`, and `threads=2`, but you can override those values with `GRID_BROWSER`, `GRID_URL`, and `GRID_THREADS`.
- the Grid helper scripts now perform a short readiness wait against `${GRID_URL}/status` before launching Maven; use `WAIT_FOR_GRID=0` to skip the wait, or `GRID_WAIT_SECONDS` to tune the timeout.

## Apple Silicon override example

If you truly need x86 emulation on an Apple Silicon Mac, keep the shared repo files unchanged and add a local override such as:

```yaml
services:
  chrome:
    platform: linux/amd64
```

Use that override only on the service that needs it so the default project path stays multi-arch-friendly.


## Grid vs standalone browser containers

Use `docker-compose-grid.yml` when you want the framework's normal Selenium Grid shape: one hub endpoint at `http://localhost:4444`, multiple browser nodes behind it, and helper-script compatibility out of the box. This is the default path for `./scripts/run-grid.sh`.

Use `docker-compose-standalone-browsers.yml` when you want one self-contained browser container per port for quick ad hoc debugging or manual remote-WebDriver experiments. In that compose file:
- Chrome listens on `http://localhost:4444`
- Firefox listens on `http://localhost:4445`
- Edge listens on `http://localhost:4446`

The standalone compose file is not the default target for `./scripts/run-grid.sh`, because that helper assumes the hub-style Grid endpoint at `http://localhost:4444`. If you choose a standalone browser container instead, point `grid.url` or `GRID_URL` at that browser's port explicitly.
