# url-shortener

A URL shortener backend: Spring Boot + Postgres + Redis, fronted by nginx.

## Stack
- Java 21, Spring Boot
- Postgres (persistent storage), Liquibase (migrations)
- Redis (hash → destination URL cache)
- nginx (reverse proxy, port 80)

## Running locally
```bash
docker compose up
```
Add to `/etc/hosts`:
```
127.0.0.1  urlsh.local
```

## API

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/urlshortener/shorten` | Create a short link. Body: `{"destinationUrl": "..."}` |
| `GET` | `/api/urlshortener/resolve?hash=...` | Resolve a hash to its destination URL (JSON) |
| `GET` | `/{hash}` | Redirect (302) to the destination URL |
| `POST` | `/api/urlshortener/admin/pool` | Bulk-generate the available-hash pool (one-time/admin op) |

Swagger UI: `http://urlsh.local/swagger-ui.html`

## How hash assignment works
- A pool of random 6-character hashes is pre-generated into `available_hashes` (`HashPoolCreateService`).
- `POST /shorten` atomically claims one via `SELECT ... FOR UPDATE SKIP LOCKED` and moves it to `assigned_hashes`.
- Resolved URLs are cached in Redis (3h TTL) to avoid a DB hit on every redirect.

## Not yet Finished
- Rate limiting / real API gateway concerns (nginx currently just proxies)
- Multiple app services
- Load testing (Gatling)
- pool create endpoint authorization
- Hit-count tracking per short URL
