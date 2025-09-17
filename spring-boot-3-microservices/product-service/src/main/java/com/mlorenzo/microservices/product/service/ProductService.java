package com.mlorenzo.microservices.product.service;

import com.mlorenzo.microservices.product.dto.ProductRequest;
import com.mlorenzo.microservices.product.dto.ProductResponse;

import java.util.List;

public interface ProductService {
    ProductResponse createProduct(ProductRequest productRequest);
    List<ProductResponse> getAllProducts();
}
