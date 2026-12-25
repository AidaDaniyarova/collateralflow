# CollateralFlow

Helps a clearing member see whether it has enough eligible collateral to meet a margin requirement, and which assets to allocate.

All data is synthetic and all haircuts are illustrative. The system does not move assets and is not connected to any CCP.

## Status

Working: database schema, demo portfolio, haircut calculation, versioned eligibility rules, `GET /api/v1/portfolios`, `GET /api/v1/portfolios/{portfolioId}/holdings` with an optional `asOf` time.
Next: margin requirements and coverage.

## Run locally

Needs JDK 21 and Docker.

```
docker compose up -d
./mvnw spring-boot:run "-Dspring-boot.run.profiles=demo"
```

On Windows use `.\mvnw.cmd` instead of `./mvnw`. Then open http://localhost:8080/api/v1/portfolios.

## Test

```
./mvnw verify
```

Integration tests start their own PostgreSQL through Testcontainers, so Docker must be running.

## Decisions

- [001: Modular monolith with history kept from day one](docs/adr/001-monolith-and-history.md)
