package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.location.LocationGateway;
import com.fulfilment.application.monolith.warehouses.domain.WarehouseValidationException;
import org.junit.jupiter.api.Test;

public class CreateWarehouseUseCaseTest {

  @Test
  void createsAValidWarehouse() {
    var store = new InMemoryWarehouseStore();
    var candidate = InMemoryWarehouseStore.warehouse("MWH.100", "AMSTERDAM-001", 60, 20);

    new CreateWarehouseUseCase(store, new LocationGateway()).create(candidate);

    assertEquals(1, store.getAll().size());
    assertNotNull(candidate.createdAt);
  }

  @Test
  void rejectsDuplicateBusinessUnitCode() {
    var store = new InMemoryWarehouseStore();
    store.warehouses.add(InMemoryWarehouseStore.warehouse("MWH.100", "AMSTERDAM-001", 20, 5));
    var candidate = InMemoryWarehouseStore.warehouse("MWH.100", "AMSTERDAM-002", 20, 5);

    assertThrows(
        WarehouseValidationException.class,
        () -> new CreateWarehouseUseCase(store, new LocationGateway()).create(candidate));
  }

  @Test
  void rejectsStockGreaterThanCapacity() {
    var store = new InMemoryWarehouseStore();
    var candidate = InMemoryWarehouseStore.warehouse("MWH.101", "AMSTERDAM-001", 10, 11);
    assertThrows(
        WarehouseValidationException.class,
        () -> new CreateWarehouseUseCase(store, new LocationGateway()).create(candidate));
  }
}
