package com.fulfilment.application.monolith.fulfilments.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class FulfilmentResourceTest {

    private static final String FULFILMENT_PATH =
            "/fulfilments";

    @Test
    void shouldCreateAndListFulfilmentAssociations() {
        given()
                .contentType("application/json")
                .body(association(3, 1, "MWH.023"))
                .when()
                .post(FULFILMENT_PATH)
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("storeId", equalTo(3))
                .body("productId", equalTo(1))
                .body(
                        "warehouseBusinessUnitCode",
                        equalTo("MWH.023"));

        given()
                .when()
                .get(FULFILMENT_PATH)
                .then()
                .statusCode(200)
                .body(
                        "warehouseBusinessUnitCode",
                        hasItem("MWH.023"));

        // The exact same association cannot be created twice.
        given()
                .contentType("application/json")
                .body(association(3, 1, "MWH.023"))
                .when()
                .post(FULFILMENT_PATH)
                .then()
                .statusCode(400);
    }

    @Test
    void shouldRejectMoreThanTwoWarehousesPerProductAndStore() {
        given()
                .contentType("application/json")
                .body(association(1, 1, "MWH.001"))
                .when()
                .post(FULFILMENT_PATH)
                .then()
                .statusCode(201);

        given()
                .contentType("application/json")
                .body(association(1, 1, "MWH.012"))
                .when()
                .post(FULFILMENT_PATH)
                .then()
                .statusCode(201);

        // Third warehouse for the same store and product.
        given()
                .contentType("application/json")
                .body(association(1, 1, "MWH.023"))
                .when()
                .post(FULFILMENT_PATH)
                .then()
                .statusCode(400);
    }

    @Test
    void shouldRejectMoreThanThreeWarehousesPerStore() {
        Long extraProductId =
                createProduct("STORE-LIMIT-PRODUCT");

        createBonusWarehouse();

        given()
                .contentType("application/json")
                .body(association(2, 1, "MWH.001"))
                .when()
                .post(FULFILMENT_PATH)
                .then()
                .statusCode(201);

        given()
                .contentType("application/json")
                .body(association(2, 2, "MWH.012"))
                .when()
                .post(FULFILMENT_PATH)
                .then()
                .statusCode(201);

        given()
                .contentType("application/json")
                .body(association(2, 3, "MWH.023"))
                .when()
                .post(FULFILMENT_PATH)
                .then()
                .statusCode(201);

        // The store already uses three different warehouses.
        given()
                .contentType("application/json")
                .body(
                        association(
                                2,
                                extraProductId,
                                "MWH.BONUS"))
                .when()
                .post(FULFILMENT_PATH)
                .then()
                .statusCode(400);
    }

    @Test
    void shouldRejectMoreThanFiveProductTypesPerWarehouse() {
        // This method is safe if the warehouse was created
        // by the previous test because duplicate creation returns 400.
        ensureBonusWarehouseExists();

        Long productFour =
                createProduct("WAREHOUSE-PRODUCT-4");

        Long productFive =
                createProduct("WAREHOUSE-PRODUCT-5");

        Long productSix =
                createProduct("WAREHOUSE-PRODUCT-6");

        createAssociation(3, 1, "MWH.BONUS");
        createAssociation(3, 2, "MWH.BONUS");
        createAssociation(3, 3, "MWH.BONUS");
        createAssociation(3, productFour, "MWH.BONUS");
        createAssociation(3, productFive, "MWH.BONUS");

        // Sixth product type for the same warehouse.
        given()
                .contentType("application/json")
                .body(
                        association(
                                3,
                                productSix,
                                "MWH.BONUS"))
                .when()
                .post(FULFILMENT_PATH)
                .then()
                .statusCode(400);
    }

    @Test
    void shouldReturn404WhenEntitiesDoNotExist() {
        given()
                .contentType("application/json")
                .body(association(999999, 1, "MWH.001"))
                .when()
                .post(FULFILMENT_PATH)
                .then()
                .statusCode(404);

        given()
                .contentType("application/json")
                .body(association(1, 999999, "MWH.001"))
                .when()
                .post(FULFILMENT_PATH)
                .then()
                .statusCode(404);

        given()
                .contentType("application/json")
                .body(association(1, 1, "MWH.UNKNOWN"))
                .when()
                .post(FULFILMENT_PATH)
                .then()
                .statusCode(404);
    }

    @Test
    void shouldRejectInvalidRequest() {
        given()
                .contentType("application/json")
                .body(
                        """
                        {
                          "productId": 1,
                          "warehouseIdentifier": "MWH.001"
                        }
                        """)
                .when()
                .post(FULFILMENT_PATH)
                .then()
                .statusCode(400);

        given()
                .contentType("application/json")
                .body(
                        """
                        {
                          "storeId": 1,
                          "warehouseIdentifier": "MWH.001"
                        }
                        """)
                .when()
                .post(FULFILMENT_PATH)
                .then()
                .statusCode(400);

        given()
                .contentType("application/json")
                .body(
                        """
                        {
                          "storeId": 1,
                          "productId": 1,
                          "warehouseIdentifier": " "
                        }
                        """)
                .when()
                .post(FULFILMENT_PATH)
                .then()
                .statusCode(400);
    }

    private void createAssociation(
            long storeId,
            long productId,
            String warehouseIdentifier) {

        given()
                .contentType("application/json")
                .body(
                        association(
                                storeId,
                                productId,
                                warehouseIdentifier))
                .when()
                .post(FULFILMENT_PATH)
                .then()
                .statusCode(201);
    }

    private Long createProduct(String name) {
        return given()
                .contentType("application/json")
                .body(
                        """
                        {
                          "name": "%s",
                          "description": "Bonus test product",
                          "price": 10.00,
                          "stock": 10
                        }
                        """
                                .formatted(name))
                .when()
                .post("/product")
                .then()
                .statusCode(201)
                .extract()
                .jsonPath()
                .getLong("id");
    }

    private void createBonusWarehouse() {
        given()
                .contentType("application/json")
                .body(
                        """
                        {
                          "businessUnitCode": "MWH.BONUS",
                          "location": "VETSBY-001",
                          "capacity": 80,
                          "stock": 10
                        }
                        """)
                .when()
                .post("/warehouse")
                .then()
                .statusCode(200);
    }

    private void ensureBonusWarehouseExists() {
        int status =
                given()
                        .when()
                        .get("/warehouse/MWH.BONUS")
                        .statusCode();

        if (status == 404) {
            createBonusWarehouse();
        }
    }

    private String association(
            long storeId,
            long productId,
            String warehouseIdentifier) {

        return """
        {
          "storeId": %d,
          "productId": %d,
          "warehouseIdentifier": "%s"
        }
        """
                .formatted(
                        storeId,
                        productId,
                        warehouseIdentifier);
    }
}