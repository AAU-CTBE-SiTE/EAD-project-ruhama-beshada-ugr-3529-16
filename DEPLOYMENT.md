# Deployment

## Prerequisites
Docker Desktop with Compose, about 8 GB of free memory, and internet on first start.

## Setup and start
1. `cp .env.example .env` and set DB_PASSWORD, JWT_SECRET (32+ characters), INTERNAL_TOKEN, ADMIN_EMAIL, ADMIN_PASSWORD.
2. `docker compose up --build`

The first start downloads the AI model (about 2 GB).

## URLs
- Website: http://localhost:3000
- API gateway: http://localhost:8080

## Test users
- Admin: the ADMIN_EMAIL and ADMIN_PASSWORD from .env
- Customer: register on the website

## Troubleshooting
- Status: `docker compose ps`
- Logs: `docker compose logs <service>`
- AI says unavailable: check `docker compose logs ollama-model`

## Stop and remove
- `docker compose down` keeps data; `docker compose down -v` deletes it.
