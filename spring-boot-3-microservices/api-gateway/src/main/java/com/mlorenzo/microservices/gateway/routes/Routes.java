package com.mlorenzo.microservices.gateway.routes;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.server.mvc.filter.CircuitBreakerFilterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

import java.net.URI;

import static org.springframework.cloud.gateway.server.mvc.filter.FilterFunctions.setPath;

@Configuration
public class Routes {
    private final String productServiceUrl;
    private final String orderServiceUrl;
    private final String inventoryServiceUrl;

    public Routes(@Value("${product.service.url}") String productServiceUrl,
                  @Value("${order.service.url}") String orderServiceUrl,
                  @Value("${inventory.service.url}") String inventoryServiceUrl) {
        this.productServiceUrl = productServiceUrl;
        this.orderServiceUrl = orderServiceUrl;
        this.inventoryServiceUrl = inventoryServiceUrl;
    }

    @Bean
    public RouterFunction<ServerResponse> productServiceRoute() {
        // "product-service" es el id de la ruta (puede ser cualquiera).
        return GatewayRouterFunctions.route("product-service")
                // Si el path o la ruta es "/api/products" se enruta a la url productServiceUrl (donde está
                // nuestro microservicio "product-service". El path o la ruta se concatena al final de esta url.
                .route(RequestPredicates.path("/api/products"), HandlerFunctions.http(productServiceUrl))
                // Apicamos Circuit Breaker a esta ruta.
                .filter(CircuitBreakerFilterFunctions.circuitBreaker("productServiceCircuitBreaker",
                        URI.create("forward:/fallback")))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> productServiceSwaggerRoute() {
        // "product-service-swagger" es el id de la ruta (puede ser cualquiera).
        return GatewayRouterFunctions.route("product-service-swagger")
                // Si el path o la ruta es "/aggregate/product-service/v3/api-docs" se enruta a la url productServiceUrl (donde está
                // nuestro microservicio "product-service".
                .route(RequestPredicates.path("/aggregate/product-service/v3/api-docs"), HandlerFunctions.http(productServiceUrl))
                // Apicamos Circuit Breaker a esta ruta.
                .filter(CircuitBreakerFilterFunctions.circuitBreaker("productServiceSwaggerCircuitBreaker",
                        URI.create("forward:/fallback")))
                // Sustituye el path o ruta "/aggregate/product-service/v3/api-docs" por el path o ruta "/api-docs" en el enrutamiento.
                .filter(setPath("/api-docs"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> orderServiceRoute() {
        // "order-service" es el id de la ruta (puede ser cualquiera).
        return GatewayRouterFunctions.route("order-service")
                // Si el path o la ruta es "/api/orders" se enruta a la url orderServiceUrl (donde está
                // nuestro microservicio "order-service". El path o la ruta se concatena al final de esta url.
                .route(RequestPredicates.path("/api/orders"), HandlerFunctions.http(orderServiceUrl))
                // Apicamos Circuit Breaker a esta ruta.
                .filter(CircuitBreakerFilterFunctions.circuitBreaker("orderServiceCircuitBreaker",
                        URI.create("forward:/fallback")))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> orderServiceSwaggerRoute() {
        // "order-service-swagger" es el id de la ruta (puede ser cualquiera).
        return GatewayRouterFunctions.route("order-service-swagger")
                // Si el path o la ruta es "/aggregate/order-service/v3/api-docs" se enruta a la url orderServiceUrl (donde está
                // nuestro microservicio "order-service".
                .route(RequestPredicates.path("/aggregate/order-service/v3/api-docs"), HandlerFunctions.http(orderServiceUrl))
                // Apicamos Circuit Breaker a esta ruta.
                .filter(CircuitBreakerFilterFunctions.circuitBreaker("orderServiceSwaggerCircuitBreaker",
                        URI.create("forward:/fallback")))
                // Sustituye el path o ruta "/aggregate/order-service/v3/api-docs" por el path o ruta "/api-docs" en el enrutamiento.
                .filter(setPath("/api-docs"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> inventoryServiceRoute() {
        // "inventory-service" es el id de la ruta (puede ser cualquiera).
        return GatewayRouterFunctions.route("inventory-service")
                // Si el path o la ruta es "/api/inventories" se enruta a la url inventoryServiceUrl (donde está
                // nuestro microservicio "inventory-service". El path o la ruta se concatena al final de esta url.
                .route(RequestPredicates.path("/api/inventories"), HandlerFunctions.http(inventoryServiceUrl))
                // Apicamos Circuit Breaker a esta ruta.
                .filter(CircuitBreakerFilterFunctions.circuitBreaker("inventoryServiceCircuitBreaker",
                        URI.create("forward:/fallback")))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> inventoryServiceSwaggerRoute() {
        // "inventory-service-swagger" es el id de la ruta (puede ser cualquiera).
        return GatewayRouterFunctions.route("inventory-service-swagger")
                // Si el path o la ruta es "/aggregate/inventory-service/v3/api-docs" se enruta a la url inventoryServiceUrl (donde está
                // nuestro microservicio "inventory-service".
                .route(RequestPredicates.path("/aggregate/inventory-service/v3/api-docs"), HandlerFunctions.http(inventoryServiceUrl))
                // Apicamos Circuit Breaker a esta ruta.
                .filter(CircuitBreakerFilterFunctions.circuitBreaker("inventoryServiceSwaggerCircuitBreaker",
                        URI.create("forward:/fallback")))
                // Sustituye el path o ruta "/aggregate/order-service/v3/api-docs" por el path o ruta "/api-docs" en el enrutamiento.
                .filter(setPath("/api-docs"))
                .build();
    }

    // Método de fallback para Circuit Breaker.
    @Bean
    public RouterFunction<ServerResponse> fallbackRoute() {
        return GatewayRouterFunctions.route("fallbackRoute")
                .route(RequestPredicates.GET("/fallback"), request -> ServerResponse
                        .status(HttpStatus.SERVICE_UNAVAILABLE).body("Service unavailable, please try again later"))
                .build();
    }
}
