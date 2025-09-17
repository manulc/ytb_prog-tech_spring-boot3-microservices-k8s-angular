package com.mlorenzo.microservices.inventory;

import com.mlorenzo.microservices.inventory.controller.InventoryController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import io.restassured.RestAssured;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpStatus;
import org.testcontainers.containers.MySQLContainer;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class InventoryServiceApplicationTests {

	@ServiceConnection
	static MySQLContainer<?> mySQLContainer = new MySQLContainer<>("mysql:8.0.3")
			.withUrlParam("useSSL", "false");

	@LocalServerPort
	Integer port;

	static {
		mySQLContainer.start();
	}

	@BeforeEach
	void setUp() {
		RestAssured.baseURI = "http://localhost";
		RestAssured.port = port;
	}

	@Test
	void shouldReadInventoryTest() {
		Boolean positiveResponse = RestAssured.given()
				.get(InventoryController.API_BASE_URL + "?skuCode=iphone_15&quantity=10")
				.then()
				.statusCode(HttpStatus.OK.value())
				.extract()
				.response().as(Boolean.class);

		assertTrue(positiveResponse);

		Boolean negativeResponse = RestAssured.given()
				.get(InventoryController.API_BASE_URL + "?skuCode=iphone_15&quantity=1000")
				.then()
				.statusCode(HttpStatus.OK.value())
				.extract()
				.response().as(Boolean.class);

		assertFalse(negativeResponse);
	}

}
