# CRUD дисциплін

Запустити застосунок командою `.\mvnw.cmd spring-boot:run` (Windows) або `./mvnw spring-boot:run`. API: `http://localhost:8080/api/disciplines`. При запуску додаються п'ять дисциплін.

## Список і фільтр

```bash
curl http://localhost:8080/api/disciplines
curl "http://localhost:8080/api/disciplines?department=Інформаційних%20технологій"
```

## Одна дисципліна та 404

```bash
curl -i http://localhost:8080/api/disciplines/1
curl -i http://localhost:8080/api/disciplines/999
```

## Створити (201 Created)

```bash
curl -i -X POST http://localhost:8080/api/disciplines \
  -H "Content-Type: application/json" \
  -d '{"title":"Основи кібербезпеки","lecturer":"Оксана Ткач","semester":6,"credits":4,"department":"Інформаційних технологій","format":"лекції та лабораторні"}'
```

## Оновити (200 OK; для відсутнього id — 404)

```bash
curl -i -X PUT http://localhost:8080/api/disciplines/1 \
  -H "Content-Type: application/json" \
  -d '{"title":"Алгоритми та структури даних (оновлено)","lecturer":"Олена Коваль","semester":2,"credits":5,"department":"Комп'ютерних наук","format":"лекції та лабораторні"}'
```

## Видалити (204 No Content; для відсутнього id — 404)

```bash
curl -i -X DELETE http://localhost:8080/api/disciplines/2
```

## Перевірити валідацію

```bash
curl -i -X POST http://localhost:8080/api/disciplines \
  -H "Content-Type: application/json" \
  -d '{"title":" ","lecturer":"","semester":0,"credits":-1,"department":"","format":""}'
```

Назва, викладач, кафедра й формат мають бути непорожніми; семестр і кількість кредитів — додатними.
