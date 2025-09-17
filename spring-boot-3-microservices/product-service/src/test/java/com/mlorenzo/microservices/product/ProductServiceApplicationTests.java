package com.mlorenzo.microservices.product;

import com.mlorenzo.microservices.product.controller.ProductController;
import io.restassured.RestAssured;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.testcontainers.containers.MongoDBContainer;

@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ProductServiceApplicationTests {

	@Autowired
	MongoDBContainer mongoDBContainer;

	@LocalServerPort
	Integer port;

	@BeforeAll
	void setUpAll() {
		RestAssured.baseURI = "http://localhost";
		RestAssured.port = port;

		mongoDBContainer.start();
	}

	@Test
	void shouldCreateProductTest() {
		String requestBody = """
        		{
				    "name": "iPhone 15",
				    "description": "iPhone 15 is a smartphone of Apple",
				    "price": 1000
				}
				""";

		RestAssured.given()
				.contentType("application/json")
				.body(requestBody)
				.when()
				.post(ProductController.API_BASE_URL)
				.then()
				.statusCode(HttpStatus.CREATED.value())
				.body("id", Matchers.notNullValue())
				.body("name", Matchers.equalTo("iPhone 15"))
				.body("description", Matchers.equalTo("iPhone 15 is a smartphone of Apple"))
				.body("price", Matchers.equalTo(1000));
	}

}
