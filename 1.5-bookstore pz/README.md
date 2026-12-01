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

## Самостійна робота 1.4 — тести та обробка помилок

- BookServiceImplTest: отримання книги та виняток для відсутнього ID; репозиторій підмінено Mockito.
- BookControllerTest: список книг (200), структурована помилка 404, невалідні POST і PUT (400).
- BookstoreApplicationTests: завантаження контексту Spring.
- ErrorResponse: status, error, message, details.
- Валідація: назва й автор не порожні, передана ціна додатна.

Запуск тестів (Java 21, встановлений Maven): `mvn test`.
Для створення Maven Wrapper: `mvn wrapper:wrapper`, після чого Windows: `.\mvnw.cmd test`, Linux/macOS: `./mvnw test`.


## Практичне заняття 1.5 — звіт про покриття

Збережено CRUD, валідацію та глобальний обробник 400/404 із 1.4. Docker не потрібен.

| Сценарій | Mockito (сервіс) | MockMvc (контролер) |
|---|---|---|
| Список та фільтр | Так | 200 |
| Отримання за ID | Так | 200 / 404 |
| Створення з призначеним ID | Так | 201 |
| Оновлення зі збереженням ID / відсутній ID | Так | 200 / 404 |
| Видалення / відсутній ID | Так | 204 / 404 |
| Невалідні POST та PUT | Не рівень сервісу | 400 |

Репозиторій і маппер у модульних тестах підмінені Mockito; сервіс у MVC-тестах — @MockBean. Перевіряється JSON структурованих помилок. Окремий тест завантажує контекст Spring.

Не покрито окремими тестами: конкурентні операції in-memory сховища, внутрішню логіку маппера, повний наскрізний HTTP CRUD без mock, усі комбінації некоректних полів та пошкоджений JSON. Це поза основною матрицею ПЗ 1.5; PostgreSQL належить до наступного модуля.

Очікується 21 тест (9 сервісних, 11 MVC, 1 контекстний). Фактичний результат запуску ще не підтверджено. Під Java 21 виконайте `mvn wrapper:wrapper`, потім ` .\mvnw.cmd test` (Windows) або `./mvnw test` (Linux/macOS). Зафіксуйте BUILD SUCCESS після реального запуску.
