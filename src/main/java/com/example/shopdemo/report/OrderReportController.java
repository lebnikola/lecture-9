package com.example.shopdemo.report;

import static org.springframework.data.mongodb.core.aggregation.Aggregation.group;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.lookup;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.match;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.newAggregation;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.sort;
import static org.springframework.data.mongodb.core.aggregation.Aggregation.unwind;

import java.util.List;

import org.bson.Document;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Агрегации через MongoTemplate — для сложных случаев, где
 * имя метода репозитория уже не спасает.
 *
 * Конвейер тот же, что в mongosh (demo_mongosh.js, блок 11) —
 * это решение домашнего задания «выручка по городам за доставленные заказы»:
 *
 * db.orders.aggregate([
 *   { $match:  { status: "delivered" } },
 *   { $lookup: { from: "customers", localField: "customerId",
 *                foreignField: "_id", as: "customer" } },
 *   { $unwind: "$customer" },
 *   { $group:  { _id: "$customer.city",
 *                revenue: { $sum: "$total" }, orders: { $sum: 1 } } },
 *   { $sort:   { revenue: -1 } }
 * ])
 */
@RestController
@RequestMapping("/api/reports")
public class OrderReportController {

    private final MongoTemplate mongo;

    public OrderReportController(MongoTemplate mongo) {
        this.mongo = mongo;
    }

    /** Результат возвращаем как Document — структура 1:1 с выводом mongosh. */
    @GetMapping("/revenue-by-city")
    public List<Document> revenueByCity() {
        Aggregation agg = newAggregation(
                match(Criteria.where("status").is("delivered")),
                lookup("customers", "customerId", "_id", "customer"),
                unwind("customer"),
                group("customer.city")
                        .sum("total").as("revenue")
                        .count().as("orders"),
                sort(Sort.Direction.DESC, "revenue"));
        return mongo.aggregate(agg, "orders", Document.class).getMappedResults();
    }
}
