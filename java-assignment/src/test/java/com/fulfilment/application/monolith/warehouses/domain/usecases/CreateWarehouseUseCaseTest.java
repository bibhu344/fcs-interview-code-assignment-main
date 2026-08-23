package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.location.LocationGateway;
import com.fulfilment.application.monolith.warehouses.domain.WarehouseValidationException;
import com.fulfilment.application.monolith.warehouses.domain.validation.WarehouseValidator;
import org.junit.jupiter.api.Test;

public class CreateWarehouseUseCaseTest {

  @Test
  void createsAValidWarehouse() {
    // Given
    var store = new InMemoryWarehouseStore();

    var candidate =
            InMemoryWarehouseStore.warehouse(
                    "MWH.100",
                    "AMSTERDAM-001",
                    60,
                    20);

    var warehouseValidator =
            new WarehouseValidator(
                    store,
                    new LocationGateway());

    var createWarehouseUseCase =
            new CreateWarehouseUseCase(
                    store,
                    warehouseValidator);

    // When
    createWarehouseUseCase.create(candidate);

    // Then
    assertEquals(1, store.getAll().size());
    assertNotNull(candidate.createdAt);
  }

  @Test
  void rejectsDuplicateBusinessUnitCode() {
    // Given
    var store = new InMemoryWarehouseStore();

    store.warehouses.add(
            InMemoryWarehouseStore.warehouse(
                    "MWH.100",
                    "AMSTERDAM-001",
                    20,
                    5));

    var candidate =
            InMemoryWarehouseStore.warehouse(
                    "MWH.100",
                    "AMSTERDAM-002",
                    20,
                    5);

    var warehouseValidator =
            new WarehouseValidator(
                    store,
                    new LocationGateway());

    var createWarehouseUseCase =
            new CreateWarehouseUseCase(
                    store,
                    warehouseValidator);

    // When and then
    assertThrows(
            WarehouseValidationException.class,
            () -> createWarehouseUseCase.create(candidate));

    assertEquals(1, store.warehouses.size());
  }

  @Test
  void rejectsStockGreaterThanCapacity() {
    // Given
    var store = new InMemoryWarehouseStore();

    var candidate =
            InMemoryWarehouseStore.warehouse(
                    "MWH.101",
                    "AMSTERDAM-001",
                    10,
                    11);

    var warehouseValidator =
            new WarehouseValidator(
                    store,
                    new LocationGateway());

    var createWarehouseUseCase =
            new CreateWarehouseUseCase(
                    store,
                    warehouseValidator);

    // When and then
    assertThrows(
            WarehouseValidationException.class,
            () -> createWarehouseUseCase.create(candidate));

    assertEquals(0, store.warehouses.size());
  }
}