# performance_test_java (Spring Boot)

Simple JWT benchmark backend.

## Endpoints

- `POST /api/login` -> returns `{ "token": "..." }`
- `GET /api/userinfo` -> accepts `SpringToken` header or `Authorization: Bearer <token>`

## Shared DB dependency

This backend uses the shared PostgreSQL 17 instance from `performance_test_db`.

Start DB first:

```bash
cd ../performance_test_db
cp .env.example .env
docker compose up -d
```

## Local run with Docker

```bash
docker compose up --build
```

Service runs on `http://localhost:8082`.

## Local run without Docker

```bash
mvn spring-boot:run
```

Default DB config expects:

- host: `localhost`
- port: `5432`
- database: `testdb`
- user: `testuser`
- password: `testpassword`
