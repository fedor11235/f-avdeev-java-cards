# Java Bank Cards

Spring Boot сервис для управления банковскими картами, ролями и переводами между своими картами.

## Что реализовано

- JWT-аутентификация
- роли `ADMIN` и `USER`
- просмотр собственных карт с пагинацией и поиском
- блокировка карты пользователем
- переводы между своими картами
- баланс карты
- админское создание, блокировка, активация и удаление карт
- админское управление пользователями
- Liquibase-миграции
- PostgreSQL
- Swagger/OpenAPI

## Дефолтные пользователи

- `admin@demo.local` / `Admin123!`
- `user@demo.local` / `User12345`

## Запуск

```bash
docker compose up --build
```

## Swagger

- `http://localhost:8080/swagger-ui.html`

## Полезные ручки

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/cards`
- `POST /api/cards/{cardId}/block-request`
- `GET /api/cards/{cardId}/balance`
- `POST /api/transfers`
- `GET /api/admin/cards`
- `POST /api/admin/cards`
- `PATCH /api/admin/cards/{cardId}/block`
- `PATCH /api/admin/cards/{cardId}/activate`
- `DELETE /api/admin/cards/{cardId}`
- `GET /api/admin/users`
- `PATCH /api/admin/users/{userId}/role`
- `PATCH /api/admin/users/{userId}/disable`
