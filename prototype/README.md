# SkillProof prototype

Synthetic data only. Local demonstration use.

Needs Docker with Docker Compose. Node 22 is needed only for the demonstration script.

## Run
    cp .env.example .env      # fill in three local passwords and a 32+ character JWT secret
    docker compose up --build
Open http://localhost:8088. The first start takes a few minutes. Sign-in works once the
demonstration data is loaded.

## Demonstration accounts
admin01, staff01, staff02, learner01, learner02, verifier01, verifier02 (each `@example.test`),
all with the `SEED_PASSWORD` from your `.env`.

## Test (needs Docker)
    cd backend && ./mvnw test

## Demonstration script
Walks through issue, share, verify, revoke, withdraw and audit history in a headless browser.
It needs a freshly seeded database (see Reset).

    cd e2e && npm install
    SEED_PASSWORD=<value from ../.env> npm run demo

Add `SHOTS=../../diagrams/manual` to save screenshots, and `BASE_URL=...` for another address.

## Reset
    docker compose down -v    # deletes the local database and everything in it
    docker compose up --build
