# shop-demo — Spring Boot + MongoDB (демо к блоку 13 лекции)

Демо-проект к лекции «MongoDB: документная СУБД» — то самое Java-приложение,
которое открывается на **слайде 25** и читает базу `shop`, созданную руками
в mongosh (`demo_mongosh.js`). Один и тот же документ читается и консолью,
и приложением — модель данных одна.

## Структура (соответствие слайду 25 и скрипту)

| Артефакт из лекции | Файл в проекте |
|---|---|
| Зависимости: `starter-web` + `starter-data-mongodb` | `pom.xml` |
| `spring.data.mongodb.uri=mongodb://localhost:27017/shop` | `src/main/resources/application.yml` |
| Модель `Product` (`@Document("products")`, `@Id String id`, `BigDecimal price`) | `src/main/java/com/example/shopdemo/model/Product.java` |
| Репозиторий `findByPriceBetween`, `findByTagsAndStockGreaterThan` | `.../repository/ProductRepository.java` |
| Контроллер: GET список, POST создание, GET поиск | `.../web/ProductController.java` |
| Конвертеры `BigDecimal ↔ Decimal128` (деньги в базе — Decimal128) | `.../config/MongoConfig.java` |
| «Для сложных случаев — MongoTemplate» (домашнее задание) | `.../report/OrderReportController.java` |

## Запуск

Нужны Docker и JDK 21+ (локальный Maven не обязателен — есть wrapper).

```bash
# 1. MongoDB + демо-датасет (создастся автоматически при первом старте)
docker compose up -d

# 2. Приложение (вариант а: через Maven wrapper — скачает Maven сам)
./mvnw spring-boot:run

# Вариант б: собрать jar один раз и запускать без Maven
./mvnw package
java -jar target/shop-demo-0.0.1-SNAPSHOT.jar
```

## Проверка curl'ом — как в лекции

```bash
# Список всех товаров
curl localhost:8080/api/products

# Поиск по цене — команда со слайда 25
curl localhost:8080/api/products?min=1000&max=30000

# Поиск по тегу и остаткам (findByTagsAndStockGreaterThan)
curl "localhost:8080/api/products/search?tag=electronics&minStock=1"

# Создание: _id вернёт MongoDB, клиент его не передаёт
curl -X POST localhost:8080/api/products -H "Content-Type: application/json" \
  -d '{"name":"Веб-камера","price":4990,"tags":["electronics"],"stock":15}'

# Отчёт MongoTemplate — домашнее задание «выручка по городам»
# (сверьте ответ с mongosh: db.orders.aggregate(...) из demo_mongosh.js)
curl localhost:8080/api/reports/revenue-by-city
```

Ожидаемый ответ `revenue-by-city` на исходном датасете:
Москва 15440 (2 заказа), СПб 5570 (1 заказ) — доставленные только.

## Замечания для лектора

- **Деньги:** `BigDecimal` в Java — `Decimal128` в базе. По умолчанию Spring Data
  MongoDB хранит BigDecimal **строкой** — тогда цена перестаёт быть числом:
  ломаются сортировка и сравнения. Пара конвертеров в `config/MongoConfig.java`
  чинит это и на запись, и на чтение, и в параметрах `findByPriceBetween`.
  Хороший повод показать в mongosh: `db.products.find({}, { name: 1, price: 1 })` —
  товары из seed'а видны обычными числами (учебное упрощение, как в demo_mongosh.js),
  а созданный через POST «Веб-камера» — как `NumberDecimal("4990")`. Запросы
  работают с обоими: MongoDB сравнивает числовые типы по значению.
- **Состояние датасета:** `init/init-shop.js` воспроизводит базу *до* правок
  живой демонстрации (мышь 2490, кружка на месте, индексов нет). Если после
  mongosh-сессии база уже была правлена — она и есть «живое» состояние,
  ничего пересоздавать не нужно.
- **Порядок запуска не важен:** `demo_mongosh.js` начинается с
  `db.dropDatabase()` — его можно запустить и поверх засеянной базы,
  он начнёт с чистого листа и создаст каноничное состояние.
- **Пересоздать базу с нуля:** `docker compose down -v && docker compose up -d`.
- `findByPriceBetween` даёт **строгие** границы (`$gt/$lt`) — не как SQL
  `BETWEEN`; в демо-запросе лекции цены на краях диапазона отсутствуют,
  так что разницы не видно. Если нужно включительно — `GreaterThanEqual`
  и `LessThanEqual`.
- `findByTagsAndStockGreaterThan`
  совпадает по **элементу массива** `tags` — тот же приём, что показывали
  в mongosh (`{ tags: "home" }`).
