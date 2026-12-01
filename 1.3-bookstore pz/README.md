# Bookstore — backend інтернет-книгарні

Власний навчальний проєкт Spring Boot. Самостійна робота 1.1 доповнена до повного CRUD згідно із завданням 1.2.

## Технології

- Java 21
- Spring Boot 3.4.x
- Maven
- Spring Web

## Запуск

У корені проєкту виконайте `mvn spring-boot:run`. Адреса API: `http://localhost:8080`.

## API

| Метод | URL | Результат |
|---|---|---|
| GET | `/api/books` | Усі книги (200) |
| GET | `/api/books/{id}` | Книга за ID (200 / 404) |
| GET | `/api/books?genre=Поезія` | Фільтр за жанром (200) |
| POST | `/api/books` | Створення (201) |
| PUT | `/api/books/{id}` | Оновлення (200 / 404) |
| DELETE | `/api/books/{id}` | Видалення (204 / 404) |

Запити для перевірки: [`requests.md`](requests.md).

## Архітектура

- `domain/Book` — модель предметної області без Spring-анотацій; поле `genre` вже додано в роботі 1.1.
- `repository/BookRepository` та `InMemoryBookRepository` — інтерфейс і реалізація сховища в пам'яті.
- `service/BookService` та `BookServiceImpl` — бізнес-операції.
- `service/mapper/BookMapper` — перетворення між моделлю та DTO.
- `web/dto/BookRequest` — вхідний DTO без `id`; `BookCardDto`, `BookDetailDto` — вихідні DTO.
- `web/BookController` — REST-ендпоінти.
- `config/BookSeeder` — п'ять початкових книг.
- `exception/BookNotFoundException` — 404 для відсутнього запису.

Залежності передаються через конструктори. Дані зберігаються в `ConcurrentHashMap` та скидаються при перезапуску.
