# CRUD дисциплін

Запустити застосунок командою `.\mvnw.cmd spring-boot:run` (Windows) або `./mvnw spring-boot:run`. API: `http://localhost:8080/api/disciplines`. При запуску додаються п'ять дисциплін.

## Список і фільтр

```bash
curl http://localhost:8080/api/disciplines
curl "http://localhost:8080/api/disciplines?department=Інформаційних%20технологій"
```

## Пагінація, сортування і фільтр

Нумерація сторінок починається з нуля. У базі є 20 стартових дисциплін.

```bash
curl "http://localhost:8080/api/disciplines/page?page=0&size=5&sort=title,asc"
curl "http://localhost:8080/api/disciplines/page?page=1&size=5&sort=title,asc"
curl "http://localhost:8080/api/disciplines/page?page=0&size=10&sort=credits,desc&department=Інформаційних%20технологій"
```

Відповідь сторінки має `content`, `page`, `size`, `totalElements` і `totalPages`.

## Повнотекстовий пошук

`plainto_tsquery` поєднує слова запиту через AND; результати впорядковані за `ts_rank`.

```bash
curl "http://localhost:8080/api/disciplines/search?q=комп%27ютерні%20мережі&page=0&size=10"
curl "http://localhost:8080/api/disciplines/search?q=Spring%20Boot&page=0&size=10"
```

Пошук охоплює назву дисципліни, викладача, кафедру й формат занять.

## SQL view і функція PostgreSQL

```bash
curl http://localhost:8080/api/disciplines/insights/catalog
curl "http://localhost:8080/api/disciplines/insights/count?department=Комп%27ютерних%20наук"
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
