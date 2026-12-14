# Gym CRM — Spring Boot Application (Submodule 04.01)

Spring Boot 3 migration of Gym CRM with Spring profiles (`local`, `dev`, `stg`, `prod`), custom Actuator health indicators and Micrometer Prometheus metrics.

## Requirements
- Java 21
- Maven 3.9+
- MySQL 8 (only for `dev`, `stg` and `prod`)

## Quick start
The default profile is `local`. It uses an in-memory H2 database, so no setup is needed.

```bash
mvn spring-boot:run
```

- Application: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- H2 console (`local` only): `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:gym_crm_local`, user `sa`, empty password)

## Profiles

| Profile | Database | Schema (`ddl-auto`) | Credentials | Log level (`com.epam.gym`) |
|---|---|---|---|---|
| `local` | H2 in memory | `create-drop` | built in | `DEBUG` |
| `dev` | MySQL `gym_crm_dev` | `update` | defaults, can be overridden | `DEBUG` |
| `stg` | MySQL `gym_crm_stg` | `validate` | required | `INFO` |
| `prod` | MySQL `gym_crm_prod` | `validate` | required | `WARN` |

Run with a specific profile (the quotes are needed in PowerShell):

```bash
mvn spring-boot:run "-Dspring-boot.run.profiles=dev"
```

The profile can also be set with the `SPRING_PROFILES_ACTIVE` environment variable.

### Environment variables (`dev`, `stg`, `prod`)

| Variable | Description |
|---|---|
| `DB_URL` | JDBC URL. Each profile has a default. |
| `DB_USERNAME` | Database user. Required for `stg` and `prod`. |
| `DB_PASSWORD` | Database password. Required for `stg` and `prod`. |

`stg` and `prod` only validate the schema, so the tables must exist before the first start. The project has no migration scripts. For a training setup, you can start the application once with the `dev` profile and `DB_URL` pointing to the target database.

## API

Registration is public. All other `/api/v1` endpoints require HTTP Basic authentication.

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/v1/trainees` | Register a trainee |
| `POST` | `/api/v1/trainers` | Register a trainer |
| `GET` | `/api/v1/auth/login` | Log in |
| `PUT` | `/api/v1/auth/login` | Change password |
| `GET`, `PUT`, `DELETE` | `/api/v1/trainees/{username}` | Trainee profile |
| `GET`, `PUT` | `/api/v1/trainers/{username}` | Trainer profile |
| `GET` | `/api/v1/trainees/{username}/unassigned-trainers` | Active trainers not assigned to the trainee |
| `PUT` | `/api/v1/trainees/{username}/trainers` | Update the trainee's trainers |
| `GET` | `/api/v1/trainees/{username}/trainings` | Trainee trainings, with filters |
| `GET` | `/api/v1/trainers/{username}/trainings` | Trainer trainings, with filters |
| `PATCH` | `/api/v1/trainees/{username}/status` | Activate or deactivate a trainee |
| `PATCH` | `/api/v1/trainers/{username}/status` | Activate or deactivate a trainer |
| `POST` | `/api/v1/trainings` | Add a training |
| `GET` | `/api/v1/training-types` | List training types |

Every response has an `X-Transaction-Id` header, which also appears in the logs.

## Actuator and Prometheus
- `GET /actuator/health` — includes the custom `gymDatabase` and `gymUsers` indicators
- `GET /actuator/prometheus` — includes the custom counters:
  - `gym_trainee_registrations_total`
  - `gym_trainer_registrations_total`
  - `gym_trainings_created_total`
  - `gym_auth_failures_total`
- `GET /actuator/info`, `GET /actuator/metrics`

## Tests and coverage

```bash
mvn test          # run the tests
mvn clean verify  # run the tests and check coverage (at least 80% of lines)
```

The coverage report is in `target/site/jacoco/index.html`.
