# Интернет-магазин

Сайт магазина: каталог с поиском, корзина, оформление заказа и админка с отчётами.
Веб-версия консольного курсового проекта «OOP and Databases».

**Стек:** Java 17, Spring Boot 4.1, Spring JDBC (`JdbcTemplate`), `@Transactional`, Thymeleaf, Spring Security, Flyway, PostgreSQL, Docker, Render.

## Запуск на своём компьютере

1. Запустить PostgreSQL. Нужна база `shop_db`. Если осталась от консольной версии, подойдёт она: данные не изменятся. Если базы нет: `CREATE DATABASE shop_db;` — таблицы и тестовые данные появятся сами.
2. Открыть папку проекта в IntelliJ IDEA и дождаться загрузки зависимостей Maven.
3. Заполнить `local.properties` в корне проекта (после клонирования с GitHub его надо создать):
   ```properties
   spring.datasource.password=пароль_postgres
   app.admin.password=любой_пароль_для_админки
   ```
4. Запустить `ShopApplication` и открыть http://localhost:8080. Админка: http://localhost:8080/admin, логин `admin`.

`local.properties` указан в `.gitignore`, поэтому пароли не попадают в GitHub.

Тесты (база не нужна): правый клик по `src/test/java` → *Run All Tests*.

## GitHub Actions

При каждом push файл `.github/workflows/build.yml` собирает проект, запускает его с временной базой PostgreSQL и проверяет страницы, вход в админку и оформление заказа. Результат — во вкладке **Actions**.

## Деплой на Render

1. Опубликовать папку проекта на GitHub. `render.yaml` и `Dockerfile` должны лежать в корне репозитория.
2. Render → **New → Blueprint** → выбрать репозиторий → применить. База и сайт создаются по `render.yaml`.
3. Пароль админки Render придумает сам: сервис `online-shop` → **Environment** → `ADMIN_PASSWORD`.

Бесплатный тариф: сайт засыпает после 15 минут без посетителей и просыпается около минуты. База работает 30 дней, потом её нужно перевести на платный тариф, иначе через 14 дней она удаляется вместе с данными. Бесплатная база может быть только одна.

## Устройство

```
online-shop-web/
├── pom.xml                      зависимости
├── Dockerfile, render.yaml      деплой
├── local.properties             локальные пароли (не в Git)
├── docs/                        ER и диаграмма классов
└── src/main/
    ├── java/shop/
    │   ├── ShopApplication.java запуск
    │   ├── config/              доступ к админке, адрес базы на Render
    │   ├── web/                 контроллеры, корзина, формы
    │   ├── service/             правила и границы транзакций
    │   ├── dao/                 весь SQL
    │   └── model/               Customer, Product, Order...
    └── resources/
        ├── application.properties
        ├── db/migration/        V1 — таблицы, V2 — тестовые данные
        ├── templates/           HTML
        └── static/css/
```

Запрос проходит слои **Controller → Service → DAO → PostgreSQL**.

![ER](docs/er.png)

![Классы](docs/classes.png)

## Что изменилось по сравнению с консольной версией

| Было | Стало |
|---|---|
| `Main` создаёт все объекты через `new` | Spring находит `@Service`, `@Repository`, `@Controller` и передаёт их в конструкторы |
| `Database` + `DriverManager`, новое соединение на каждый запрос | Пул соединений HikariCP, настройки в `application.properties` |
| `PreparedStatement`, `ResultSet`, `try/catch` в каждом методе | `JdbcTemplate`, SQL прежний |
| `setAutoCommit(false)`, `commit()`, `rollback()` в `OrderDao` | `@Transactional` на методах сервисов |
| Свой `DataAccessException` с кодами ошибок | `DuplicateKeyException` и `DataIntegrityViolationException` из Spring |
| `schema.sql` запускают вручную, старые таблицы удаляются | Flyway выполняет миграции один раз, данные при перезапуске сохраняются |
| `ConsoleMenu`, `ConsoleInput` | `ShopController`, `AdminController` и HTML-шаблоны |

## Вопросы к защите

- **Где транзакция?** `OrderService.checkout`: новый покупатель, заказ, списание со склада и позиции. Если товара не хватает, метод бросает исключение, и Spring откатывает всё, включая нового покупателя.
- **Как показать откат?** Положить товар в корзину, поставить количество больше остатка, оформить заказ. Появится ошибка, а в админке не будет ни заказа, ни покупателя, и остаток не изменится.
- **Когда Spring делает rollback?** По умолчанию — при `RuntimeException` и `Error`. При проверяемых исключениях (`IOException`) — нет, для них нужен `rollbackFor`.
- **Как работает `@Transactional`?** Spring создаёт вокруг сервиса прокси: он открывает транзакцию до метода и делает commit или rollback после. Поэтому вызов через `this` прокси не проходит.
- **Почему `@Transactional` на сервисе, а не на DAO?** Одно действие состоит из нескольких запросов к разным DAO, и они должны выполниться вместе.
- **Два человека покупают последний товар?** `UPDATE ... SET stock = stock - ? WHERE id = ? AND stock >= ?` проверяет и списывает одной командой. Второй запрос изменит 0 строк, и его заказ откатится.
- **Зачем `SELECT ... FOR UPDATE`?** Чтобы две одновременные отмены одного заказа не вернули товар на склад дважды.
- **Почему не JPA/Hibernate?** Курс про базы данных: SQL с `JOIN`, `HAVING` и `VIEW` остаётся на виду.
- **SQL-инъекции?** Значения передаются только через `?`.
- **Почему `BigDecimal`?** `double` округляет: 0.1 + 0.2 ≠ 0.3.
- **CSRF?** Spring Security требует секретный токен в каждой форме `POST`. Thymeleaf добавляет его сам через `th:action`.
