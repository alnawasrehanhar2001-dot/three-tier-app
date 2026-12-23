# Three-tier task app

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
| GET | `/api/tasks?page=0&size=20&sort=id,desc` | List |
| GET | `/api/tasks/{id}` | Read |
| POST | `/api/tasks` | Create |
| PUT | `/api/tasks/{id}` | Replace |
| DELETE | `/api/tasks/{id}` | Delete |

Body: `{"title": "...", "description": "...", "completed": false}`; only `title` is required.
There is no authentication. Add it, and HTTPS, before exposing the app publicly.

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

Data is kept in the `mysql-data` volume. Adding `-v` deletes it.
