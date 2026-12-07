package com.example.shopdemo.config;

import java.math.BigDecimal;
import java.util.List;

import org.bson.types.Decimal128;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;

/**
 * Деньги — Decimal128. Без этого блока Spring Data MongoDB по умолчанию
 * сохраняет BigDecimal в базу СТРОКОЙ (и ищет по строкам) — поля price
 * перестают быть числами: сортировка по цене ломается, сравнения не работают.
 *
 * Регистрируем пару конвертеров BigDecimal ↔ Decimal128 — и на запись,
 * и на чтение, и в параметрах запросов (findByPriceBetween) цена всегда
 * едет по сети как число Decimal128.
 */
@Configuration
class MongoConfig {

    @Bean
    MongoCustomConversions mongoCustomConversions() {
        return new MongoCustomConversions(List.of(
                new BigDecimalToDecimal128Converter(),
                new Decimal128ToBigDecimalConverter()));
    }

    /** Запись: BigDecimal → Decimal128 */
    static class BigDecimalToDecimal128Converter implements Converter<BigDecimal, Decimal128> {
        @Override
        public Decimal128 convert(BigDecimal source) {
            return new Decimal128(source);
        }
    }

    /** Чтение: Decimal128 → BigDecimal */
    static class Decimal128ToBigDecimalConverter implements Converter<Decimal128, BigDecimal> {
        @Override
        public BigDecimal convert(Decimal128 source) {
            return source.bigDecimalValue();
        }
    }
}
