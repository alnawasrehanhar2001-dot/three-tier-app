# Time Capsule

Write a message, choose when it opens, and nobody can read it until then. Once a
capsule opens, anyone can read it and send it a heart.

The backend enforces the lock: a sealed message is never sent to the browser.
It is stored unencrypted, so whoever runs the database can read it.

The app has three tiers, each in its own container:

| Tier | Service | Technology |
|---|---|---|
| Presentation | `frontend` | Caddy: static UI, reverse proxy, load balancer |
| Application | `backend` | Spring Boot 4 on Java 21, stateless REST API |
| Data | `db` | MySQL 8.4 LTS, schema managed by Flyway |

Only `frontend` publishes a port. `db` sits on an internal network that only `backend` can reach.

## Run

Requires Docker with Compose.

```bash
cp .env.example .env
```

Change `MYSQL_PASSWORD` and `MYSQL_ROOT_PASSWORD` in `.env`, then:

```bash
docker compose up -d --build --wait
```

Open http://localhost:8080. Change `HTTP_PORT` in `.env` if that port is taken.

MySQL reads the passwords only when its volume is first created. Changing them
in `.env` later does not change them in an existing database.

## Scale

```bash
docker compose up -d --scale backend=4
```

Caddy picks up new replicas within about 5 seconds. The page footer and the
`X-Served-By` response header show which replica answered. To make the count
permanent, set `BACKEND_REPLICAS` in `.env`.

Keep `replicas x DB_POOL_SIZE` below 151, MySQL's default connection limit.

Compose scales on one machine. `frontend` and `db` are single instances; running
over several hosts needs an orchestrator such as Kubernetes and a replicated or
managed database.

## API

| Method | Path | |
|---|---|---|
| GET | `/api/capsules?page=0&size=12` | List, newest first |
| GET | `/api/capsules/{id}` | Read; `message` is null while sealed |
| POST | `/api/capsules` | Seal a new capsule |
| POST | `/api/capsules/{id}/hearts` | Send a heart to an open capsule |

Body: `{"title": "...", "message": "...", "opensAt": "2030-01-01T00:00:00Z"}`.
Titles can have 200 characters and messages 10,000. Capsules cannot be edited or deleted.
There is no authentication. Add it, and HTTPS, before exposing the app publicly.

## Change Caddy's settings without a restart

After editing `frontend/Caddyfile`, copy it into the running container and reload:

```bash
docker compose cp frontend/Caddyfile frontend:/etc/caddy/Caddyfile
```

```bash
docker compose exec frontend caddy reload --config /etc/caddy/Caddyfile
```

Rebuild with `docker compose up -d --build frontend` to make the change permanent.
Caddy's admin API listens on port 2019 inside the container only. It has no
password, so never publish that port.

## HTTPS

The app serves plain HTTP. Caddy can obtain and renew certificates itself once
you have a public domain: in `frontend/Caddyfile` replace `:8080` with the domain
and remove `auto_https off`; in `compose.yaml` publish ports 80 and 443 and add a
volume, writable by the `app` user, for `/data`, where Caddy keeps certificates.
See https://caddyserver.com/docs/automatic-https.

## Test

Requires Java 21 and Maven. The integration test starts its own MySQL and is
skipped when Docker is not running.

```bash
cd backend && mvn verify
```

## Stop

```bash
docker compose down
```

Data is kept in the `capsule-data` volume. Adding `-v` deletes it.
