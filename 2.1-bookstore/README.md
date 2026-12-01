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

- `domain/Book` — JPA-сутність; поле `genre` вже додано в роботі 1.1.
- `repository/BookRepository` та `InMemoryBookRepository` — інтерфейс і резервна реалізація сховища в пам'яті.
- `service/BookService` та `BookServiceImpl` — бізнес-операції.
- `service/mapper/BookMapper` — перетворення між моделлю та DTO.
- `web/dto/BookRequest` — вхідний DTO без `id`; `BookCardDto`, `BookDetailDto` — вихідні DTO.
- `web/BookController` — REST-ендпоінти.
- `config/BookSeeder` — п'ять початкових книг.
- `exception/BookNotFoundException` — 404 для відсутнього запису.

Залежності передаються через конструктори. За замовчуванням дані зберігаються в PostgreSQL.

## Самостійна робота 1.4 — тести та обробка помилок

- BookServiceImplTest: отримання книги та виняток для відсутнього ID; репозиторій підмінено Mockito.
- BookControllerTest: список книг (200), структурована помилка 404, невалідні POST і PUT (400).
- BookstoreApplicationTests: завантаження контексту Spring.
- ErrorResponse: status, error, message, details.
- Валідація: назва й автор не порожні, передана ціна додатна.

Запуск тестів (Java 21, встановлений Maven): `mvn test`.
Для створення Maven Wrapper: `mvn wrapper:wrapper`, після чого Windows: `.\mvnw.cmd test`, Linux/macOS: `./mvnw test`.

## Самостійна робота 2.1 — PostgreSQL

Запустіть Docker Desktop, потім у корені проєкту:

```powershell
docker compose up -d
docker compose ps
mvn spring-boot:run
```

Java 21 і Maven потрібні локально. Для Maven Wrapper виконайте `mvn wrapper:wrapper`, потім ` .\mvnw.cmd test` (Windows).

База: bookstore, користувач bookstore_user, пароль bookstore_pass (лише локальне навчання).
JPA-адаптер реалізує той самий BookRepository; сервіс і контролер не змінені.
Профіль inmemory вимикає JPA та використовує попереднє сховище.
Book не має лінивих колекцій, тому додаткові транзакції сервісу не потрібні.
Сидер додає стартові книги лише коли таблиця порожня.

### Перевірка персистентності
Створіть книгу через POST із requests.md, запам’ятайте ID, зупиніть застосунок Ctrl+C, запустіть знову та перевірте GET за ID.

```powershell
docker compose exec postgres psql -U bookstore_user -d bookstore -c "SELECT * FROM books;"
```

Збережіть скриншот результату. Не виконуйте `docker compose down -v`, якщо потрібно зберегти дані.

### Тести
`mvn test` запускає попередні тести та інтеграційний тест CRUD/фільтрації з окремим PostgreSQL 16 Alpine через Testcontainers і @ServiceConnection. Docker має працювати.
Для Rancher Desktop за потреби встановіть `$env:TESTCONTAINERS_RYUK_DISABLED="true"` перед тестами; аварійно залишені контейнери доведеться прибирати вручну.
