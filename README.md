# RIDR — Spring Boot App

Spring Boot + H2 SQL port of `ridr-website` for motorcycle telemetry, component health tracking, and closed-beta waitlist signups.

## Stack
- Java 25, Spring Boot 4.0.10
- Spring Web MVC, Spring Data JPA, Jakarta Bean Validation
- H2 SQL database (`./data/ridrdb` locally, in-memory H2 for tests)
- Static HTML/CSS/JS frontend served from `src/main/resources/static/`

## Endpoints
- `GET /api/health` — app health check
- `GET /api/telemetry` — current HUD telemetry
- `POST /api/telemetry/ride/toggle?riding=true|false` — start or stop ride
- `POST /api/telemetry/tick` — update odometer, fuel, mileage, and range
- `POST /api/telemetry/refuel` — reset fuel to 100%
- `GET /api/garage` — list component health rows
- `POST /api/garage/{componentKey}/service` — mark a component serviced (100% life)
- `POST /api/beta` & `GET /api/beta/count` — beta waitlist signup and total count
- `POST /api/coach/ask` — telemetry-aware coach response

## Run & Test
```bash
./mvnw test
./mvnw spring-boot:run
```
Open `http://localhost:8080` (H2 console: `http://localhost:8080/h2-console`, JDBC URL `jdbc:h2:file:./data/ridrdb`, user `sa`, blank password).
