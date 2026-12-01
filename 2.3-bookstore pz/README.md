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

## Робота 2.2 — Liquibase, пагінація та сортування

Java 21, Maven, Docker Desktop (Linux containers). Hibernate тепер використовує `validate`, а не `update`. PostgreSQL отримує схему та дані через Liquibase; Java-сидер працює лише в профілі `inmemory`.

### Чиста навчальна база

**Увага:** `docker compose down -v` видаляє дані відповідного Compose-проєкту. Перед виконанням збережіть потрібні дані. Для окремої бази 2.2 зупиніть попередній контейнер 2.1 (порт 5432) і використовуйте окреме ім'я Compose-проєкту `bookstore22`:

```powershell
docker compose -p bookstore22 up -d
docker compose -p bookstore22 ps
mvn spring-boot:run
```

Для повторного експерименту на чистій базі 2.2 (лише якщо дані не потрібні):

```powershell
docker compose -p bookstore22 down -v
docker compose -p bookstore22 up -d
```

Застосунок створить таблицю books через 001-create-books, 20 записів через 002-seed-books і ще 3 через 003-add-books. Лічильник id після останньої міграції починається з 24. Не застосовуйте ці початкові міграції безпосередньо до старої схеми Hibernate.

```powershell
docker compose -p bookstore22 exec postgres psql -U bookstore_user -d bookstore -c "SELECT id, author, filename FROM databasechangelog ORDER BY orderexecuted;"
docker compose -p bookstore22 exec postgres psql -U bookstore_user -d bookstore -c "SELECT COUNT(*) FROM books;"
```

### Експеримент із checksum

На чистій базі для демонстрації кроку 7 спочатку тимчасово приберіть include 003-add-books з master до першого запуску. Запустіть застосунок (20 книг), зупиніть, поверніть include і запустіть знову (23 книги). Старі changeset не виконуються повторно. Не створюйте нових книг між цими двома запусками, щоб не зайняти id 21–23.

Після застосування міграцій тимчасово змініть значення title в 002-seed-books.yaml та перезапустіть: очікується ValidationFailedException через невідповідність checksum у DATABASECHANGELOG. Поверніть оригінальний файл і повторіть запуск. Не очищайте контрольні суми для обходу помилки: застосовані changeset не редагують, а додають нові. DATABASECHANGELOGLOCK координує одночасні запуски міграцій. Експеримент потрібно виконати локально.

### Пагінація

`GET /api/books/page?page=0&size=2&sort=price,desc` повертає content, page, size, totalElements, totalPages. Нумерація з нуля. Старий GET /api/books та фільтр genre залишаються без змін.

### Тести

`mvn clean test` (Docker Engine має працювати). Додані перевірки метаданих сторінки через MockMvc та міграцій/сортування через PostgreSQL Testcontainers. Попередні тести збережено. Якщо потрібен wrapper: `mvn wrapper:wrapper`, потім `.\mvnw.cmd test`.

## ПЗ 2.3
Збережено міграції 001–003 без змін. Нові changeSet 004/005 створюють VIEW books_affordable (ціна до 200 включно) і SQL-функцію count_books_by_author (точний автор без урахування регістру). API: GET /api/books/affordable, GET /api/books/count-by-author?author=..., GET /api/books/page?genre=...&page=0&size=5&sort=price,desc. In-memory реалізація підтримує аналогічну поведінку.
Тести 1.5 перенесено; інтеграційні тести використовують singleton PostgreSQLContainer, DynamicPropertySource, TRUNCATE перед кожним тестом, власні дані. Перевіряють CRUD, міграції, дві сторінки 25 записів, фільтр, VIEW та функцію. Seed не використовується як тестова фікстура. Не перевірено конкурентні зміни, навантаження та всі можливі поля сортування.
Запуск Windows: Docker Desktop, docker compose -p bookstore23 up -d, mvn clean test, mvn spring-boot:run. Якщо порт 5432 зайнятий попереднім Compose-проєктом, зупиніть його без видалення тому. Для wrapper: mvn wrapper:wrapper, .\mvnw.cmd test. Фактичний прогін Maven/Docker у середовищі підготовки не виконано.
