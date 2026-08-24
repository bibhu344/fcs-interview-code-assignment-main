package com.fulfilment.application.monolith.products;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class ProductEndpointTest {

  @Test
  void shouldReturnAllProducts() {
    given()
            .when()
            .get("/product")
            .then()
            .statusCode(200);
  }

  @Test
  void shouldReturnExistingProduct() {
    given()
            .when()
            .get("/product/1")
            .then()
            .statusCode(200)
            .body("id", equalTo(1))
            .body("name", notNullValue());
  }

  @Test
  void shouldReturn404ForUnknownProduct() {
    given()
            .when()
            .get("/product/999999")
            .then()
            .statusCode(404)
            .body("code", equalTo(404));
  }

  @Test
  void shouldPerformProductCrudOperations() {
    Long productId =
            given()
                    .contentType("application/json")
                    .body(
                            """
                            {
                              "name": "COVERAGE-PRODUCT",
                              "description": "Product created during test",
                              "price": 100.00,
                              "stock": 20
                            }
                            """)
                    .when()
                    .post("/product")
                    .then()
                    .statusCode(201)
                    .body("name", equalTo("COVERAGE-PRODUCT"))
                    .extract()
                    .jsonPath()
                    .getLong("id");

    given()
            .contentType("application/json")
            .body(
                    """
                    {
                      "name": "UPDATED-COVERAGE-PRODUCT",
                      "description": "Updated during test",
                      "price": 150.00,
                      "stock": 30
                    }
                    """)
            .when()
            .put("/product/" + productId)
            .then()
            .statusCode(200)
            .body("name", equalTo("UPDATED-COVERAGE-PRODUCT"))
            .body("stock", equalTo(30));

    given()
            .when()
            .delete("/product/" + productId)
            .then()
            .statusCode(204);

    given()
            .when()
            .get("/product/" + productId)
            .then()
            .statusCode(404);
  }

  @Test
  void shouldRejectCreateWhenIdIsProvided() {
    given()
            .contentType("application/json")
            .body(
                    """
                    {
                      "id": 100,
                      "name": "INVALID-PRODUCT",
                      "price": 100.00,
                      "stock": 10
                    }
                    """)
            .when()
            .post("/product")
            .then()
            .statusCode(422)
            .body("code", equalTo(422));
  }

  @Test
  void shouldRejectUpdateWithoutName() {
    given()
            .contentType("application/json")
            .body(
                    """
                    {
                      "description": "Missing product name",
                      "price": 100.00,
                      "stock": 10
                    }
                    """)
            .when()
            .put("/product/1")
            .then()
            .statusCode(422)
            .body("code", equalTo(422));
  }

  @Test
  void shouldRejectUpdateForUnknownProduct() {
    given()
            .contentType("application/json")
            .body(
                    """
                    {
                      "name": "UNKNOWN-PRODUCT",
                      "description": "Product does not exist",
                      "price": 100.00,
                      "stock": 10
                    }
                    """)
            .when()
            .put("/product/999999")
            .then()
            .statusCode(404)
            .body("code", equalTo(404));
  }

  @Test
  void shouldRejectDeleteForUnknownProduct() {
    given()
            .when()
            .delete("/product/999999")
            .then()
            .statusCode(404)
            .body("code", equalTo(404));
  }
}