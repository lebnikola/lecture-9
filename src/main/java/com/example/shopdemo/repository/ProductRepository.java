package com.example.shopdemo.repository;

import com.example.shopdemo.model.Product;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Одна декларация — и CRUD уже есть: MongoRepository даёт
 * findAll, findById, insert, save, deleteById и т.д.
 *
 * Методы запросов генерируются из имени:
 * findByPriceBetween          → { price: { $gt: min, $lt: max } }
 *   (границы строгие — не как SQL BETWEEN; края диапазона не входят)
 * findByTagsAndStockGreaterThan → { tags: tag, stock: { $gt: stock } }
 *   (совпадение по ЭЛЕМЕНТУ массива + условие по полю)
 */
public interface ProductRepository extends MongoRepository<Product, String> {

    List<Product> findByPriceBetween(BigDecimal min, BigDecimal max);  // деньги — не double

    List<Product> findByTagsAndStockGreaterThan(String tag, int stock);
}
