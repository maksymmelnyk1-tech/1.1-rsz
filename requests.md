# Перевірка Bookstore API

Перед виконанням запитів запустіть застосунок:

```bash
mvn spring-boot:run
```

## 1. Перелік книг

```bash
curl http://localhost:8080/api/books
```

Очікуваний результат: масив `BookCardDto` зі статусом `200 OK`.

## 2. Одна книга за ID

```bash
curl http://localhost:8080/api/books/1
```

Очікуваний результат: `BookDetailDto` з повною інформацією про книгу та статусом `200 OK`.

## 3. Книга з неіснуючим ID

```bash
curl -i http://localhost:8080/api/books/999
```

Очікуваний результат: статус `404 Not Found`.

`curl` у цій роботі використовується лише для читання даних. Початкові записи додаються у `BookSeeder`.
