# Sleep Cycle & Productivity

This repository contains a school project built as a Java enterprise application with Spring Boot.

The application explores how sleep, lifestyle habits, emotional state, demographics, and work performance relate to each other. It exposes a REST API for managing individual datasets and also provides analytical endpoints that combine multiple domains to calculate averages and correlations.

## What the application does

- stores sleep, activity, emotional stress, demographic, and work productivity data in PostgreSQL
- imports starter data from CSV files when the database is empty
- provides CRUD endpoints for each domain
- exposes analytical endpoints for cross-domain statistics
- documents the API through Swagger UI
- uses Liquibase for database migrations
- includes Keycloak-based security for the protected `/secret` endpoint
- contains unit tests, integration tests, and a JMeter performance test file

## Main API areas

- `/sleep_metrics` - sleep duration and sleep quality records
- `/activities_lifestyle` - exercise, caffeine intake, and screen time before bed
- `/emotional_stress` - mood score and stress level records
- `/demographics` - age and gender data
- `/work_productivity` - work hours and productivity score
- `/statistics` - aggregated analytics across multiple datasets
- `/secret` - a protected endpoint used for security and performance testing

## Analytical endpoints

The statistics module combines records by `personId` and date to answer questions such as:

- average work hours and productivity by gender
- average mood and stress level by gender
- average activity metrics by gender
- correlation between daily activity and sleep quality
- correlation between worked hours and productivity

## Tech stack

- Java 17
- Spring Boot 3
- Spring Web
- Spring Data JPA
- PostgreSQL
- Liquibase
- Spring Security OAuth2 Resource Server
- Keycloak
- Springdoc OpenAPI / Swagger UI
- JUnit 5 and Rest Assured

## Running the project

### Prerequisites

- Java 17
- Docker

### 1. Start PostgreSQL

```bash
docker run --rm --name postgres -p 5433:5432 -e POSTGRES_PASSWORD=123 postgres
```

### 2. Start Keycloak

```bash
docker run -p 8091:8080 -e KEYCLOAK_ADMIN=admin -e KEYCLOAK_ADMIN_PASSWORD=123 quay.io/keycloak/keycloak start-dev
```

If you want to use the protected endpoint or OAuth flow in Swagger UI, configure Keycloak to match the application settings:

- realm: `EA`
- client id: `web-app`
- issuer URI expected by the app: `http://localhost:8091/realms/EA`

The repository also contains `07-realm-export.json` and example authentication requests in `debug-requests/auth.http`.

### 3. Run the application

Start the Spring Boot application from your IDE or with:

```bash
./gradlew bootRun
```

The API will be available at:

- `http://localhost:8090`
- Swagger UI: `http://localhost:8090/swagger-ui/index.html`

## Data loading

When the application starts and the database is empty, it automatically imports sample data from:

- `src/main/resources/data/sleep_metrics.csv`
- `src/main/resources/data/activities_lifestyle.csv`
- `src/main/resources/data/emotional_stress.csv`
- `src/main/resources/data/demographics.csv`
- `src/main/resources/data/work_productivity.csv`

## Testing and debugging

- unit and integration tests are located in `src/test/java`
- HTTP request examples are stored in `debug-requests`
- JMeter performance tests are available in `performanceTests.jmx`

## Notes

- most API endpoints are public
- only the `/secret` endpoint is protected by Keycloak in the current setup
- database connection and security settings are defined in `src/main/resources/application.properties`

## Project context

This repository was created as a school project focused on enterprise application development, REST API design, data persistence, security, testing, and API documentation.
