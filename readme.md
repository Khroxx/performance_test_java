# performance_test_java (Spring Boot)

Simple JWT benchmark backend.

## Endpoints

- `POST /api/login` -> returns `{ "token": "..." }`
- `GET /api/userinfo` -> accepts `SpringToken` header or `Authorization: Bearer <token>`

## Local run with Docker

```bash
docker compose up --build
```

Service runs on `http://localhost:8082`.
