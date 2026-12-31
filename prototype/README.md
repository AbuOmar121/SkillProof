# SkillProof prototype

Synthetic data only. Local demonstration use.

## Run
    cp .env.example .env      # fill in three local passwords (letters and digits)
    docker compose up --build
Open http://localhost:8088.

## Test (needs Docker)
    cd backend && ./mvnw test

## Demonstration accounts
admin01, staff01, staff02, learner01, learner02, verifier01, verifier02 (each `@example.test`),
all with the `SEED_PASSWORD` from your `.env`. Sign-in arrives in increment B2.
