# Практичне заняття 2.3 — дисципліни в PostgreSQL

Окрема версія проєкту 1.5 для роботи з PostgreSQL, Liquibase, JPA та пагінацією. `DisciplineRepository` лишається портом; реалізація за замовчуванням — `JpaDisciplineRepositoryAdapter`, а in-memory реалізація доступна з профілем `inmemory`. CRUD і фільтр дисциплін зберігають попередні API-маршрути.

## Запуск PostgreSQL та застосунку

Потрібні Docker і Java 21.

```bash
docker compose up -d
./mvnw spring-boot:run
```

У Windows PowerShell:

```powershell
docker compose up -d
.\mvnw.cmd spring-boot:run
```

Liquibase створює схему, додає 20 стартових дисциплін, SQL view і функцію. Hibernate працює з `ddl-auto: validate`.

## Пагінація

`GET /api/disciplines/page` повертає власний `PageDto<DisciplineCardDto>` з метаданими. Spring збирає `page`, `size` і `sort` у `Pageable`. Опційний фільтр `department` використовує derived query з пошуком без урахування регістру.

Докладні приклади всіх CRUD-операцій, двох сторінок, фільтра, view і функції наведені у [requests.md](requests.md).

## Перевірки

Integration-тести використовують PostgreSQL 16 через Testcontainers і очищують таблицю перед кожним тестом. Вони покривають CRUD, пагінацію/сортування на 25 рядках, фільтр, view і збережену функцію. Якщо Docker на машині не встановлений або не запущений, integration-тести автоматично пропускаються; з Docker усі сценарії запускаються. Попередні модульні та MVC-тести залишені.

Останній локальний прогін на Java 21: **20 тестів пройшли; 4 PostgreSQL integration-тести пропущено**, бо Docker daemon у середовищі не доступний. Повторний прогін з Docker виконає і ці 4 тести.

```bash
./mvnw test
```
