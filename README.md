# weather-api

This project was created using the [Ktor Project Generator](https://start.ktor.io).

Here are some useful links to get you started:
 * [Ktor Documentation](https://ktor.io/docs/home.html)
 * [Ktor GitHub page](https://github.com/ktorio/ktor)
 * [Ktor Slack chat](https://app.slack.com/client/T09229ZC6/C0A974TJ9). [Request an invite](https://surveys.jetbrains.com/s3/kotlin-slack-sign-up).


## Features
Here's a list of features included in this project:

| Name | Description |
|------|-------------|

## Building & Running
To build or run the project, use one of the following tasks:


| Task | Description |
|------|-------------|
| `./gradlew test`    | Run the tests     |
| `./gradlew build`   | Build the project |
| `./gradlew run`     | Run the server    |

If the server starts successfully, you'll see the following output:
```
2024-12-04 14:32:45.584 [main] INFO  Application - Application started in 0.303 seconds.
2024-12-04 14:32:45.682 [main] INFO  Application - Responding at http://0.0.0.0:8080
```

## Docker

Build the image:

```bash
docker build -t weather-api:latest .
```

Run the container (API listens on container port `8080`):

```bash
docker run --rm \
  -p 8080:8080 \
  -e APP_PORT=8080 \
  -e DB_JDBC_URL='jdbc:sqlserver://host.docker.internal:1433;databaseName=master;encrypt=true;trustServerCertificate=true' \
  -e DB_USERNAME='<db-user>' \
  -e DB_PASSWORD='<db-pass>' \
  weather-api:latest
```

Environment variables:

- `APP_PORT`: API port inside container (default `8080`)
- `DB_JDBC_URL`: SQL Server JDBC URL
- `DB_USERNAME`: SQL Server username
- `DB_PASSWORD`: SQL Server password

The app reads `DB_JDBC_URL`, `DB_USERNAME`, and `DB_PASSWORD` directly from process environment variables at runtime (with config-file defaults as fallback).

### Helper script

You can also use the included script to build/run the container:

```bash
./scripts/run-weather-api-docker.sh
```

Run without rebuilding image:

```bash
./scripts/run-weather-api-docker.sh --no-build
```

Override DB credentials/URL:

```bash
DB_JDBC_URL='jdbc:sqlserver://host.docker.internal:1433;databaseName=master;encrypt=true;trustServerCertificate=true' \
DB_USERNAME='<db-user>' \
DB_PASSWORD='<db-pass>' \
./scripts/run-weather-api-docker.sh --no-build
```

