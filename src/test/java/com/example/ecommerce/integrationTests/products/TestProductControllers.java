package com.example.ecommerce.integrationTests.products;

import static org.hamcrest.Matchers.equalTo;

import com.example.ecommerce.auth.dtos.AuthResponseDTO;
import com.example.ecommerce.config.containers.TestContainerConfig;
import com.example.ecommerce.integrationTests.globalconftest.GlobalConftest;
import com.example.ecommerce.products.DTOs.request.CreateProductDTO;
import com.example.ecommerce.products.DTOs.request.UpdateProductDTO;
import com.example.ecommerce.products.services.ProductService;
import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.Sql.ExecutionPhase;

import java.math.BigDecimal;

@SpringBootTest(webEnvironment = WebEnvironment.DEFINED_PORT)
@Import(TestContainerConfig.class)

@Sql(
    scripts = {"/clean.sql", "/data.sql"},
    executionPhase = ExecutionPhase.BEFORE_TEST_CLASS)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class TestProductControllers {
  @Autowired private ProductService productService;

  @Autowired private GlobalConftest globalConftest;

  private final String basicRoute = "http://localhost:8080/api/v1/products";

  private AuthResponseDTO adminCredentials;
  private AuthResponseDTO userCredentials;
  private AuthResponseDTO managerCredentials;

  @BeforeAll
  public void createUsersAndSetCredentials() {
    globalConftest.createAdmin();
    globalConftest.createManager();
    globalConftest.createUser();
    adminCredentials = globalConftest.obtainAdminCredentials();
    userCredentials = globalConftest.obtainUserCredentials();
    managerCredentials = globalConftest.obtainManagerCredentials();
  }

  private CreateProductDTO buildProductDTOHelper() {
    return CreateProductDTO.builder()
        .name("Zapatos")
        .description("Unos Zapatos")
        .stock(30)
        .price(BigDecimal.valueOf(40.00))
        .categoryId(3L)
        .build();
  }

  @Test
  public void shouldCreateProductSuccessfullyAndGet201() {
    CreateProductDTO dto = buildProductDTOHelper();

    RestAssured.given()
        .contentType("application/json")
        .header("Authorization", "Bearer " + adminCredentials.accessToken())
        .body(dto)
        .log()
        .all()
        .when()
        .post(basicRoute)
        .then()
        .body("price", equalTo(40.0f))
        .body("name", equalTo("Zapatos"))
        .log()
        .all()
        .statusCode(201);
  }

  @Test
  public void shouldReturn400WhenCreatingProductWithoutName() {

    CreateProductDTO dto =
        CreateProductDTO.builder()
            .name("")
            .description("Unos Zapatos")
            .stock(30)
            .price(BigDecimal.valueOf(40.00))
            .categoryId(3L)
            .build();

    RestAssured.given()
        .contentType("application/json")
        .header("Authorization", "Bearer " + adminCredentials.accessToken())
        .body(dto)
        .log()
        .all()
        .when()
        .post(basicRoute)
        .then()
        .log()
        .all()
        .statusCode(400); // Expected 400
  }

  @Test
  public void shouldReturn409WhenCreatingProductWithExistingName() {

    CreateProductDTO dto =
        CreateProductDTO.builder()
            .name("Tenis adidas")
            .description("Unos Zapatos")
            .stock(30)
            .price(BigDecimal.valueOf(40.00))
            .categoryId(3L)
            .build();
    productService.createProduct(dto);

    RestAssured.given()
        .contentType("application/json")
        .header("Authorization", "Bearer " + managerCredentials.accessToken())
        .body(dto)
        .log()
        .all()
        .when()
        .post(basicRoute)
        .then()
        .log()
        .all()
        .statusCode(409); // Expected 409
  }

  @Test
  public void shouldReturn200WhenGettingProductByIdEqual1() {
    RestAssured.given()
        .contentType("application/json")
        .header("Authorization", "Bearer " + userCredentials.accessToken())
        .when()
        .get(basicRoute + "/1")
        .then()
        .body("name", equalTo("Laptop Lenovo ThinkPad")) // Expected Laptop Lenovo ThinkPad
        .log()
        .all()
        .statusCode(200); // Expected 200
  }

  @Test
  public void shouldReturn200WhenUpdatingProductWithIdEqual2() {
    UpdateProductDTO dto = UpdateProductDTO.builder().name("Laptop Toshiba").price(BigDecimal.valueOf(399.99)).build();

    RestAssured.given()
        .contentType("application/json")
        .header("Authorization", "Bearer " + managerCredentials.accessToken())
        .body(dto)
        .log()
        .all()
        .when()
        .patch(basicRoute + "/2")
        .then()
        .body("name", equalTo("Laptop Toshiba")) // Expected "Laptop Toshiba"
        .log()
        .all()
        .statusCode(200); // Expected 200
  }

  @Test
  public void shouldReturn409WhenUpdatingProductNameToExistingOne() {

    UpdateProductDTO dto =
        UpdateProductDTO.builder()
            .name("Auriculares Sony WH-1000XM5")
            .description("Unos auriculares")
            .price(BigDecimal.valueOf(40.0))
            .build();

    RestAssured.given()
        .contentType("application/json")
        .header("Authorization", "Bearer " + managerCredentials.accessToken())
        .body(dto)
        .log()
        .all()
        .when()
        .patch(basicRoute + "/2")
        .then()
        .body("message", equalTo("Product already exists"))
        .log()
        .all()
        .statusCode(409); // Expected 409
  }
}
