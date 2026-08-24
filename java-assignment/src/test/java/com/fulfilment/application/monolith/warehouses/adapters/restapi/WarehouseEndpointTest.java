package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.Matchers.equalTo;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
class WarehouseEndpointTest {

  private static final String PATH = "/warehouse";

  @Test
  void shouldListWarehouses() {
    given()
            .when()
            .get(PATH)
            .then()
            .statusCode(200)
            .body(
                    containsString("MWH.001"),
                    containsString("MWH.012"),
                    containsString("MWH.023"));
  }

  @Test
  void shouldGetWarehouseByDatabaseId() {
    given()
            .when()
            .get(PATH + "/1")
            .then()
            .statusCode(200)
            .body("businessUnitCode", equalTo("MWH.001"))
            .body("location", equalTo("ZWOLLE-001"));
  }

  @Test
  void shouldGetWarehouseByBusinessUnitCode() {
    given()
            .when()
            .get(PATH + "/MWH.012")
            .then()
            .statusCode(200)
            .body("businessUnitCode", equalTo("MWH.012"))
            .body("location", equalTo("AMSTERDAM-001"));
  }

  @Test
  void shouldCreateReplaceAndArchiveWarehouse() {
    String businessUnitCode = "MWH.900";

    // Create a warehouse at a valid, unused location.
    given()
            .contentType("application/json")
            .body(
                    """
                    {
                      "businessUnitCode": "MWH.900",
                      "location": "HELMOND-001",
                      "capacity": 40,
                      "stock": 10
                    }
                    """)
            .when()
            .post(PATH)
            .then()
            .statusCode(200)
            .body("businessUnitCode", equalTo(businessUnitCode))
            .body("location", equalTo("HELMOND-001"))
            .body("capacity", equalTo(40))
            .body("stock", equalTo(10));

    // Confirm that it was persisted.
    given()
            .when()
            .get(PATH + "/" + businessUnitCode)
            .then()
            .statusCode(200)
            .body("location", equalTo("HELMOND-001"));

    // Replace it. Stock must remain unchanged according to the validator.
    given()
            .contentType("application/json")
            .body(
                    """
                    {
                      "businessUnitCode": "MWH.900",
                      "location": "EINDHOVEN-001",
                      "capacity": 50,
                      "stock": 10
                    }
                    """)
            .when()
            .post(PATH + "/" + businessUnitCode + "/replacement")
            .then()
            .statusCode(200)
            .body("businessUnitCode", equalTo(businessUnitCode))
            .body("location", equalTo("EINDHOVEN-001"))
            .body("capacity", equalTo(50))
            .body("stock", equalTo(10));

    // Confirm that the replacement is now active.
    given()
            .when()
            .get(PATH + "/" + businessUnitCode)
            .then()
            .statusCode(200)
            .body("location", equalTo("EINDHOVEN-001"));

    // Archive the active replacement.
    given()
            .when()
            .delete(PATH + "/" + businessUnitCode)
            .then()
            .statusCode(204);

    // An archived warehouse must no longer be returned.
    given()
            .when()
            .get(PATH + "/" + businessUnitCode)
            .then()
            .statusCode(404);

    given()
            .when()
            .get(PATH)
            .then()
            .statusCode(200)
            .body(not(containsString(businessUnitCode)));
  }

  @Test
  void shouldRejectDuplicateBusinessUnitCode() {
    given()
            .contentType("application/json")
            .body(
                    """
                    {
                      "businessUnitCode": "MWH.001",
                      "location": "HELMOND-001",
                      "capacity": 40,
                      "stock": 10
                    }
                    """)
            .when()
            .post(PATH)
            .then()
            .statusCode(400);
  }

  @Test
  void shouldRejectReplacementWithDifferentPathCode() {
    given()
            .contentType("application/json")
            .body(
                    """
                    {
                      "businessUnitCode": "MWH.999",
                      "location": "AMSTERDAM-002",
                      "capacity": 50,
                      "stock": 5
                    }
                    """)
            .when()
            .post(PATH + "/MWH.012/replacement")
            .then()
            .statusCode(400);
  }

  @Test
  void shouldReturn404ForUnknownWarehouse() {
    given()
            .when()
            .get(PATH + "/MWH.999")
            .then()
            .statusCode(404);
  }

  @Test
  void shouldReturn404WhenArchivingUnknownWarehouse() {
    given()
            .when()
            .delete(PATH + "/MWH.999")
            .then()
            .statusCode(404);
  }

  @Test
  void shouldReturn404WhenReplacingUnknownWarehouse() {
    given()
            .contentType("application/json")
            .body(
                    """
                    {
                      "businessUnitCode": "MWH.999",
                      "location": "AMSTERDAM-002",
                      "capacity": 50,
                      "stock": 5
                    }
                    """)
            .when()
            .post(PATH + "/MWH.999/replacement")
            .then()
            .statusCode(404);
  }
}