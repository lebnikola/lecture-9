package com.example.shopdemo.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.util.List;

/**
 * Документ коллекции products — ровно тот класс, что на слайде 25.
 *
 * @Id String id      — маппится на ObjectId из базы, Spring конвертирует сам;
 * BigDecimal price   — в базе для денег должен быть Decimal128;
 * List&lt;String&gt; tags — BSON-массив строк читается как List без усилий.
 */
@Document("products")
public class Product {

    @Id
    private String id;
    private String name;
    private BigDecimal price;
    private List<String> tags;
    private int stock;

    public Product() {
        // no-arg конструктор обязателен: его использует и MongoDB-маппинг, и Jackson
    }

    public Product(String name, BigDecimal price, List<String> tags, int stock) {
        this.name = name;
        this.price = price;
        this.tags = tags;
        this.stock = stock;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public List<String> getTags() { return tags; }
    public void setTags(List<String> tags) { this.tags = tags; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    @Override
    public String toString() {
        return "Product{id=%s, name='%s', price=%s, tags=%s, stock=%d}"
                .formatted(id, name, price, tags, stock);
    }
}
