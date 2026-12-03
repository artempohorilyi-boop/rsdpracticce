# Практичне заняття 2.5 — пошук дисциплін

Окрема версія проєкту 2.3 у PostgreSQL. Для дисциплін збережені CRUD, фільтр за кафедрою, пагінація й сортування. Додано PostgreSQL full-text search, який шукає цілі слова й повертає результати за релевантністю.

## Повнотекстовий пошук

Новий Liquibase changeSet додає `tsvector`-колонку, заповнює її для наявних рядків, створює GIN-індекс і тригер, що оновлює вектор під час insert/update. Вектор формується з назви, викладача, кафедри й формату; колонка лишається на рівні БД і не мапиться в Entity.

`GET /api/disciplines/search?q=...` застосовує PostgreSQL `plainto_tsquery('simple', ...)`, оператор `@@` і `ts_rank`. Кілька слів у запиті звужують результати через AND. Ендпоінт повертає `PageDto` з метаданими.

У цьому проєкті `Discipline` не має зв’язків JPA, тому N+1 для переліку дисциплін не виникає. Усі потрібні для картки поля належать самій сутності.

## Запуск

Потрібні Java 21 і Docker.

```powershell
docker compose up -d
.\mvnw.cmd spring-boot:run
```

Приклади CRUD, двох сторінок, сортування, фільтра, пошуку за одним і кількома словами, SQL view та функції є у [requests.md](requests.md).

## Тести

`DisciplineJpaRepositoryDataJpaTest` — зріз `@DataJpaTest` із `@AutoConfigureTestDatabase(replace = NONE)` та PostgreSQL 16 Testcontainers. Тести очищають таблицю й самі створюють дані для пошуку за цілими словами, ранжування, багатослівного запиту, фільтра й пагінації. Транзакція кожного тесту відкочується.

```powershell
.\mvnw.cmd test
```

Якщо Docker відсутній, Testcontainers-тести автоматично пропускаються; для повної перевірки запустіть Docker перед тестами. На Rancher Desktop, якщо Ryuk не може під'єднатися до Docker socket, задайте `TESTCONTAINERS_RYUK_DISABLED=true` для Maven-процесу.

Останній локальний прогін на Java 21: **21 тест пройшов; 3 JPA integration-тести пропущено**, бо Docker daemon у середовищі недоступний.
