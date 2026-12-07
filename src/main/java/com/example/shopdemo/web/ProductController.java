package com.example.shopdemo.web;

import com.example.shopdemo.model.Product;
import com.example.shopdemo.repository.ProductRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

/**
 * Три эндпоинта, как в скрипте лекции: GET список, POST создание, GET поиск.
 *
 * curl localhost:8080/api/products?min=1000&max=30000   — из лекции
 * curl localhost:8080/api/products/search?tag=electronics&minStock=1
 * curl -X POST localhost:8080/api/products -H "Content-Type: application/json" \
 *      -d '{"name":"Веб-камера","price":4990,"tags":["electronics"],"stock":15}'
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository repository;

    public ProductController(ProductRepository repository) {
        this.repository = repository;
    }

    /** Весь список; с min и max — тот же GET превращается в поиск по цене. */
    @GetMapping
    public List<Product> all(@RequestParam(required = false) BigDecimal min,
                             @RequestParam(required = false) BigDecimal max) {
        if (min != null && max != null) {
            return repository.findByPriceBetween(min, max);
        }
        return repository.findAll();
    }

    /** Поиск по тегу и остаткам — второй метод репозитория со слайда 25. */
    @GetMapping("/search")
    public List<Product> byTagAndStock(@RequestParam String tag,
                                       @RequestParam(defaultValue = "0") int minStock) {
        return repository.findByTagsAndStockGreaterThan(tag, minStock);
    }

    /** Создание; _id сгенерирует MongoDB — клиент его не передаёт. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product create(@RequestBody Product product) {
        return repository.save(product);
    }
}
