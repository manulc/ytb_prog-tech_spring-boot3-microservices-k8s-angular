package com.mlorenzo.microservices.order;

import com.mlorenzo.microservices.order.controller.OrderController;
import com.mlorenzo.microservices.order.stubs.InventoryClientStub;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import io.restassured.RestAssured;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.cloud.contract.wiremock.AutoConfigureWireMock;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.testcontainers.containers.MySQLContainer;

import static org.assertj.core.api.Assertions.*;

// Configura e inicia WireMock en el contexto de Spring.
// Si indicamos el puerto 0, Spring Boot asignará un puerto aleatorio disponible al servidor WireMock.
@AutoConfigureWireMock(port = 0)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OrderServiceApplicationTests {

	@ServiceConnection
	static MySQLContainer<?> mySQLContainer = new MySQLContainer<>("mysql:8.0.3")
			.withUrlParam("useSSL", "false");

	@LocalServerPort
	Integer port;

	@BeforeAll
	static void setUpAll() {
		mySQLContainer.start();
	}

	@BeforeEach
	void setUp() {
		RestAssured.baseURI = "http://localhost";
		RestAssured.port = port;
	}

	@Test
	void shouldCreateOrderTest() {
		String requestBody = """
         		{
				     "skuCode": "iphone_15",
				     "price": 1000,
				     "quantity": 1
				 }
				""";

		// Simulamos la llamada al microservicio inventory-service.
		InventoryClientStub.stubInventoryCall("iphone_15", 1);

		String responseBody = RestAssured.given()
				.contentType(MediaType.APPLICATION_JSON.toString())
				.body(requestBody)
				.when()
				.post(OrderController.API_BASE_URL)
				.then()
				.statusCode(HttpStatus.CREATED.value())
				.extract()
				.body().asString();

		assertThat(responseBody).isNotEmpty();
	}

}
