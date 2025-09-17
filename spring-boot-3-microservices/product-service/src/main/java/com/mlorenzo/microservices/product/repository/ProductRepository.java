package com.mlorenzo.microservices.product.repository;

import com.mlorenzo.microservices.product.model.Product;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProductRepository extends MongoRepository<Product, String> {
}
