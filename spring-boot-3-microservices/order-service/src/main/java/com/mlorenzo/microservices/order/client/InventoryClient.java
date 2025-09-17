package com.mlorenzo.microservices.order.client;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.service.annotation.GetExchange;

public interface InventoryClient {
    Logger log = LoggerFactory.getLogger(InventoryClient.class);

    // Aplicamos Circuit Breaker a este endpoint usando la configuración de Circuit Breaker con id o nombre "inventory".
    // Esta configuración se encuentra en el archivo de propiedades.
    @CircuitBreaker(name = "inventory", fallbackMethod = "fallbackMethod")
    // Aplicamos la configuración de Reintentos con id o nombre "inventory". Esta configuración se encuentra en el
    // archivo de propiedades.
    @Retry(name = "inventory")
    @GetExchange("/api/inventories")
    boolean isInStock(@RequestParam String skuCode, @RequestParam Integer quantity);

    default boolean fallbackMethod(String skuCode, Integer quantity, Throwable throwable) {
        log.info("Cannot get inventory for skuCode {}, failure reason: {}", skuCode, throwable.getMessage());
        return false;
    }
}
