package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.location.LocationGateway;
import com.fulfilment.application.monolith.warehouses.domain.WarehouseValidationException;
import com.fulfilment.application.monolith.warehouses.domain.validation.WarehouseValidator;
import org.junit.jupiter.api.Test;

public class ReplaceWarehouseUseCaseTest {

  @Test
  void archivesOldWarehouseAndCreatesReplacement() {
    // Given
    var store = new InMemoryWarehouseStore();

    var oldWarehouse =
            InMemoryWarehouseStore.warehouse(
                    "MWH.100",
                    "AMSTERDAM-001",
                    40,
                    10);

    store.warehouses.add(oldWarehouse);

    var replacement =
            InMemoryWarehouseStore.warehouse(
                    "MWH.100",
                    "AMSTERDAM-002",
                    50,
                    10);

    var warehouseValidator =
            new WarehouseValidator(
                    store,
                    new LocationGateway());

    var replaceWarehouseUseCase =
            new ReplaceWarehouseUseCase(
                    store,
                    warehouseValidator);

    // When
    replaceWarehouseUseCase.replace(replacement);

    // Then
    assertNotNull(oldWarehouse.archivedAt);

    assertEquals(
            replacement,
            store.findByBusinessUnitCode("MWH.100"));

    // Old archived warehouse and new active warehouse
    assertEquals(2, store.warehouses.size());
  }

  @Test
  void rejectsReplacementWithDifferentStock() {
    // Given
    var store = new InMemoryWarehouseStore();

    var oldWarehouse =
            InMemoryWarehouseStore.warehouse(
                    "MWH.100",
                    "AMSTERDAM-001",
                    40,
                    10);

    store.warehouses.add(oldWarehouse);

    var replacement =
            InMemoryWarehouseStore.warehouse(
                    "MWH.100",
                    "AMSTERDAM-002",
                    50,
                    9);

    var warehouseValidator =
            new WarehouseValidator(
                    store,
                    new LocationGateway());

    var replaceWarehouseUseCase =
            new ReplaceWarehouseUseCase(
                    store,
                    warehouseValidator);

    // When and then
    assertThrows(
            WarehouseValidationException.class,
            () -> replaceWarehouseUseCase.replace(replacement));

    // Replacement failure must not archive or create anything
    assertEquals(1, store.warehouses.size());
    assertEquals(
            oldWarehouse,
            store.findByBusinessUnitCode("MWH.100"));
  }
}