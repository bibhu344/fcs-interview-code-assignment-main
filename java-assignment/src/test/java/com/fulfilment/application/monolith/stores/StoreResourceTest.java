package com.fulfilment.application.monolith.stores;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class StoreResourceTest {

    @Test
    void shouldReturnAllStores() {
        given()
                .when()
                .get("/store")
                .then()
                .statusCode(200);
    }

    @Test
    void shouldReturnExistingStore() {
        given()
                .when()
                .get("/store/1")
                .then()
                .statusCode(200)
                .body("id", equalTo(1))
                .body("name", notNullValue());
    }

    @Test
    void shouldReturn404ForUnknownStore() {
        given()
                .when()
                .get("/store/999999")
                .then()
                .statusCode(404)
                .body("code", equalTo(404));
    }

    @Test
    void shouldPerformStoreCrudOperations() {
        Long storeId =
                given()
                        .contentType("application/json")
                        .body(
                                """
                                {
                                  "name": "COVERAGE-STORE",
                                  "quantityProductsInStock": 20
                                }
                                """)
                        .when()
                        .post("/store")
                        .then()
                        .statusCode(201)
                        .body("name", equalTo("COVERAGE-STORE"))
                        .extract()
                        .jsonPath()
                        .getLong("id");

        given()
                .contentType("application/json")
                .body(
                        """
                        {
                          "name": "UPDATED-COVERAGE-STORE",
                          "quantityProductsInStock": 30
                        }
                        """)
                .when()
                .put("/store/" + storeId)
                .then()
                .statusCode(200)
                .body("name", equalTo("UPDATED-COVERAGE-STORE"))
                .body("quantityProductsInStock", equalTo(30));

        given()
                .contentType("application/json")
                .body(
                        """
                        {
                          "name": "PATCHED-COVERAGE-STORE",
                          "quantityProductsInStock": 35
                        }
                        """)
                .when()
                .patch("/store/" + storeId)
                .then()
                .statusCode(200)
                .body("name", equalTo("PATCHED-COVERAGE-STORE"))
                .body("quantityProductsInStock", equalTo(35));

        given()
                .when()
                .delete("/store/" + storeId)
                .then()
                .statusCode(204);

        given()
                .when()
                .get("/store/" + storeId)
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
                          "name": "INVALID-STORE",
                          "quantityProductsInStock": 10
                        }
                        """)
                .when()
                .post("/store")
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
                          "quantityProductsInStock": 10
                        }
                        """)
                .when()
                .put("/store/1")
                .then()
                .statusCode(422)
                .body("code", equalTo(422));
    }
}