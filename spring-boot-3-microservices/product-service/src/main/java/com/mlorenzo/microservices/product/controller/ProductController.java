package com.mlorenzo.microservices.product.controller;

import com.mlorenzo.microservices.product.dto.ProductRequest;
import com.mlorenzo.microservices.product.dto.ProductResponse;
import com.mlorenzo.microservices.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping(ProductController.API_BASE_URL)
public class ProductController {
    public final static String API_BASE_URL = "/api/products";

    private final ProductService productService;

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    private ProductResponse createProduct(@RequestBody ProductRequest productRequest) {
        return productService.createProduct(productRequest);
    }

    @GetMapping
    private List<ProductResponse> getAllProducts() {
        // Interrumpimos la ejecución durante 5s para probar el timeout de Circuit Breaker.
        /*try {
            Thread.sleep(5000);
        }
        catch (InterruptedException e) {
            throw new RuntimeException(e);
        }*/

        //log.info("xxxxxxxxxxxxxxxxxxxxxx");

        return productService.getAllProducts();
    }
}
