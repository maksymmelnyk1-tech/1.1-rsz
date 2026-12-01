# Перевірка Bookstore API — самостійна робота 1.2

Перед перевіркою запустіть застосунок командою `mvn spring-boot:run`.

## 1. Отримати всі книги — GET (200)

```bash
curl -i http://localhost:8080/api/books
```

## 2. Отримати книгу за ID — GET (200)

```bash
curl -i http://localhost:8080/api/books/1
```

## 3. Фільтр за жанром — GET (200)

```bash
curl -i "http://localhost:8080/api/books?genre=Поезія"
```

## 4. Створити книгу — POST (201)

```bash
curl -i -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{"title":"Нова книга","author":"Автор","price":199.00,"year":2024,"genre":"Проза","coverUrl":"/covers/x.jpg","description":"Опис"}'
```

## 5. Оновити книгу — PUT (200 або 404)

```bash
curl -i -X PUT http://localhost:8080/api/books/1 \
  -H "Content-Type: application/json" \
  -d '{"title":"Оновлена","author":"Автор","price":250.00,"year":2024,"genre":"Проза","coverUrl":"/covers/x.jpg","description":"Опис"}'
```

## 6. Видалити книгу — DELETE (204 або 404)

```bash
curl -i -X DELETE http://localhost:8080/api/books/2
```

## Перевірка 404 для неіснуючого ID

```bash
curl -i http://localhost:8080/api/books/999
curl -i -X PUT http://localhost:8080/api/books/999 \
  -H "Content-Type: application/json" \
  -d '{"title":"Оновлена","author":"Автор","price":250.00,"year":2024,"genre":"Проза","coverUrl":"/covers/x.jpg","description":"Опис"}'
curl -i -X DELETE http://localhost:8080/api/books/999
```

Усі дані зберігаються лише в оперативній пам'яті та скидаються після перезапуску.

## 1.4 — перевірка валідації (400)

```bash
curl -i -X POST http://localhost:8080/api/books -H "Content-Type: application/json" -d '{"title":"","author":"Автор","price":-10}'
```

GET /api/books/999 повертає 404 зі структурованим тілом status, error, message, details.

## 2.2 — пагінація та сортування

```bash
curl "http://localhost:8080/api/books/page?size=2&sort=price,desc"
curl "http://localhost:8080/api/books/page?page=1&size=5&sort=title,asc"
```

У Windows PowerShell використовуйте `curl.exe` замість `curl`.

## ПЗ 2.3 (PowerShell)
```powershell
curl.exe "http://localhost:8080/api/books/page?page=0&size=5&sort=price,desc"
curl.exe "http://localhost:8080/api/books/page?page=1&size=5&sort=price,desc"
curl.exe --get "http://localhost:8080/api/books/page" --data-urlencode "genre=Поезія" --data "size=2&sort=price,desc"
curl.exe "http://localhost:8080/api/books/affordable"
curl.exe --get "http://localhost:8080/api/books/count-by-author" --data-urlencode "author=Тарас Шевченко"
```
