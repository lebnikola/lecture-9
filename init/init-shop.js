// Начальное состояние демо-датасета «интернет-магазин» — те же вставки,
// что в demo_mongosh.js (блоки 8–10), до правок живой демонстрации:
// цены «до» update-ов, кружка на месте, индексов ещё нет (их создают в блоке 12).
//
// Выполняется контейнером mongo автоматически при ПЕРВОМ запуске
// (пустой data-каталог). Чтобы пересоздать: docker compose down -v && docker compose up -d

db = db.getSiblingDB("shop");

db.products.drop();
db.customers.drop();
db.orders.drop();

// ── products: 5 товаров (как на слайде 21) ───────────────────
db.products.insertMany([
  { name: "Механическая клавиатура", price: 7990,  tags: ["electronics", "peripherals"], stock: 12 },
  { name: "Беспроводная мышь",       price: 2490,  tags: ["electronics"],              stock: 45 },
  { name: "Кружка «Java»",           price: 590,   tags: ["home"],                     stock: 120 },
  { name: "Монитор 27",              price: 24990, tags: ["electronics"],              stock: 7 },
  { name: "Кофе зерновой 1 кг",      price: 1490,  tags: ["home", "food"],             stock: 33 }
]);

// Для реальных денег: price: NumberDecimal("1490") → Decimal128.
// Java-сторона (BigDecimal) прочитает и обычные числа — см. README.

// ── customers: 3 клиента ─────────────────────────────────────
db.customers.insertMany([
  { name: "Анна Смирнова",  email: "anna@example.com",  city: "Москва", since: ISODate("2023-03-14") },
  { name: "Игорь Петров",   email: "igor@example.com",  city: "СПб",    since: ISODate("2023-11-02") },
  { name: "Мария Козлова",  email: "maria@example.com", city: "Казань", since: ISODate("2024-01-20") }
]);

// ── orders: 5 заказов, items — встроенный массив ─────────────
const ids = db.customers.find({}, { _id: 1 }).toArray();
const [anna, igor, maria] = ids.map(d => d._id);

db.orders.insertMany([
  { customerId: anna,  status: "delivered", placedAt: ISODate("2024-05-03"),
    items: [ { product: "Механическая клавиатура", qty: 1, price: 7990 },
             { product: "Кофе зерновой 1 кг",      qty: 2, price: 1490 } ],
    total: 10970 },
  { customerId: igor,  status: "delivered", placedAt: ISODate("2024-05-10"),
    items: [ { product: "Беспроводная мышь", qty: 2, price: 2490 },
             { product: "Кружка «Java»",     qty: 1, price: 590 } ],
    total: 5570 },
  { customerId: maria, status: "shipped",   placedAt: ISODate("2024-05-20"),
    items: [ { product: "Монитор 27", qty: 1, price: 24990 } ],
    total: 24990 },
  { customerId: anna,  status: "delivered", placedAt: ISODate("2024-06-01"),
    items: [ { product: "Кофе зерновой 1 кг", qty: 3, price: 1490 } ],
    total: 4470 },
  { customerId: igor,  status: "new",       placedAt: ISODate("2024-06-05"),
    items: [ { product: "Механическая клавиатура", qty: 1, price: 7990 },
             { product: "Беспроводная мышь",       qty: 1, price: 2490 } ],
    total: 10480 }
]);

print("Датасет «shop» создан: " + db.products.countDocuments() + " товаров, " +
      db.customers.countDocuments() + " клиентов, " + db.orders.countDocuments() + " заказов");
