# Execonomy Backend

Execonomy Backend is the Spring Boot API for a personal finance tracker. It provides session-based authentication, bank accounts, categorized transactions, monthly budgets, and account-level spending statistics backed by PostgreSQL.

## Table of contents

- [Technology](#technology)
- [MVP features](#mvp-features)
- [Prerequisites](#prerequisites)
- [Build the project](#build-the-project)
- [Run the application locally](#run-the-application-locally)
- [Run tests](#run-tests)
- [Database and migrations](#database-and-migrations)
- [API documentation](#api-documentation)
- [Configuration](#configuration)
- [Project structure](#project-structure)
- [Useful commands](#useful-commands)

## Technology

The backend uses:

- Java 25
- Spring Boot 4.1
- Maven
- Spring MVC
- Spring Data JPA
- Spring Security
- Jakarta Bean Validation
- PostgreSQL 18
- Flyway
- springdoc OpenAPI
- JUnit and Testcontainers

## MVP features

- User registration and session-based login with CSRF protection
- Multiple currency-specific bank accounts per user
- Account rename and soft archive
- Paginated income and expense transactions with create, update, and delete operations
- Transaction categories for useful spending breakdowns
- Per-account monthly category budgets
- Monthly income, expenses, net cash flow, category spending, and budget progress
- Ownership checks that return `404 Not Found` instead of exposing another user's resources

The API deliberately keeps balances and analytics within one bank account. It does not combine different currencies into a misleading portfolio total.

## Prerequisites

Install the following before working with the project:

- JDK 25
- Docker with Docker Compose support

Set `JAVA_HOME` to the JDK 25 installation and confirm the active Java version:

```bash
java --version
```

Confirm that Docker Desktop is running and that its CLI is available:

```bash
docker version
docker compose version
```

On Windows, a per-user Docker Desktop installation may place the CLI in `%LOCALAPPDATA%\Programs\DockerDesktop\resources\bin`. Add that directory to `PATH` and open a new terminal if Docker Desktop is running but the `docker` command is not recognized.

The repository includes the Maven Wrapper, so a separate Maven installation is not required. On its first run, the wrapper downloads the Maven version specified in `.mvn/wrapper/maven-wrapper.properties`.

If the wrapper cannot start on your platform, install Apache Maven 3.9.16 and replace `./mvnw` or `mvnw.cmd` in the commands below with `mvn`.

## Build the project

The normal build compiles the application, runs all tests, and creates the executable JAR.

On Linux or macOS:

```bash
./mvnw clean verify
```

On Windows:

```powershell
mvnw.cmd clean verify
```

Docker must be running because the integration tests create a temporary PostgreSQL container through Testcontainers. The development database from `compose.yaml` does not need to be running during the build.

The executable JAR is written to:

```text
target/execonomy-0.0.1-SNAPSHOT.jar
```

To package the application without running tests:

Linux or macOS:

```bash
./mvnw clean package -DskipTests
```

Windows:

```powershell
mvnw.cmd clean package -DskipTests
```

Skipping tests is useful when Docker is unavailable, but `clean verify` should be used before merging or releasing changes.

## Run the application locally

Start the PostgreSQL development database:

```bash
docker compose up -d db
```

Start the application with the `dev` Spring profile.

On Linux or macOS:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

On Windows:

```powershell
mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
```

The API starts at [http://localhost:8080](http://localhost:8080).

The `dev` profile connects to PostgreSQL using these settings:

| Setting | Value |
| --- | --- |
| Host | `localhost` |
| Port | `5432` |
| Database | `execonomy` |
| Username | `user` |
| Password | `password` |

These credentials are intended for local development only.

Stop the development database with:

```bash
docker compose down
```

## Run tests

Run the complete test suite:

Linux or macOS:

```bash
./mvnw test
```

Windows:

```powershell
mvnw.cmd test
```

Docker must be running. Testcontainers starts an isolated PostgreSQL database for the tests and Spring Boot supplies its connection details to the application.

## Database and migrations

The local PostgreSQL service is defined in `compose.yaml`. Its data is stored in the named `postgres_data` Docker volume, so normal container restarts preserve the database.

Flyway migrations are located in:

```text
src/main/resources/db/migration/
```

Flyway applies pending migrations when the application starts with the `dev` profile. Hibernate uses `ddl-auto: validate`, so entity mappings are checked against the migrated schema rather than creating or changing tables automatically.

## API documentation

OpenAPI generation and Swagger UI are enabled in the `dev` profile.

After the application starts, the documentation is available at:

- Swagger UI: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- OpenAPI JSON: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

Most endpoints require an authenticated HTTP session. State-changing requests also require the CSRF token issued by `GET /api/auth/csrf`.

The primary finance endpoints are:

| Endpoint | Purpose |
| --- | --- |
| `/api/bank-accounts` | Create and list accounts |
| `/api/bank-accounts/{id}` | Read, rename, or archive an account |
| `/api/transactions/bank-accounts/{id}` | Create or page through account transactions |
| `/api/transactions/{id}` | Update or delete a transaction |
| `/api/bank-accounts/{id}/budgets` | Read or set monthly category budgets |
| `/api/bank-accounts/{id}/statistics` | Read the monthly account dashboard |

## Configuration

Base application configuration is stored in:

```text
src/main/resources/application.yaml
```

Local development configuration is stored in:

```text
src/main/resources/application-dev.yaml
```

Activate the development configuration with the `dev` profile as shown in the run commands above. Production credentials and connection details should be supplied through environment variables or an external Spring configuration source rather than committed to the repository.

## Project structure

```text
src/
|-- main/
|   |-- java/com/enelrith/execonomy/
|   |   |-- common/          Shared entities, errors, and OpenAPI configuration
|   |   |-- finance/         Financial domain code
|   |   |-- security/        Authentication and Spring Security configuration
|   |   `-- user/            User domain code
|   `-- resources/
|       |-- db/migration/    Flyway SQL migrations
|       |-- application.yaml
|       `-- application-dev.yaml
`-- test/
    `-- java/                Unit and integration tests
```

Domain packages contain their controllers, services, repositories, entities, mappers, and DTOs. Shared infrastructure and cross-cutting error handling belong under `common`.

## Useful commands

| Command | Purpose |
| --- | --- |
| `./mvnw clean verify` | Run the full build and all verification steps |
| `./mvnw spring-boot:run -Dspring-boot.run.profiles=dev` | Run the API with local development configuration |
| `./mvnw test` | Run the test suite |
| `./mvnw clean package -DskipTests` | Build the executable JAR without tests |
| `docker compose up -d db` | Start the local PostgreSQL service |
| `docker compose down` | Stop the local PostgreSQL service |
| `docker compose logs -f db` | Follow PostgreSQL logs |
