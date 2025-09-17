package com.mlorenzo.microservices.product.service;

import com.mlorenzo.microservices.product.dto.ProductRequest;
import com.mlorenzo.microservices.product.dto.ProductResponse;
import com.mlorenzo.microservices.product.model.Product;
import com.mlorenzo.microservices.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
@Service
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;

    @Override
    public ProductResponse createProduct(ProductRequest productRequest) {
        Product savedProduct = productRepository.save(toProduct(productRequest));

        log.info("Product created successfully: {}", savedProduct.getId());

        return toProductResponse(savedProduct);
    }

    @Override
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll().stream()
                // Versión simplificada de la expresión "product -> toProductResponse(product)"
                .map(this::toProductResponse)
                .collect(Collectors.toList());
    }

    private Product toProduct(ProductRequest productRequest) {
        return Product.builder()
                .name(productRequest.name())
                .description(productRequest.description())
                .price(productRequest.price())
                .skuCode(productRequest.skuCode())
                .build();
    }

    private ProductResponse toProductResponse(Product product) {
        return ProductResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .skuCode(product.getSkuCode())
                .build();
    }
}
