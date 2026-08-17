package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fulfilment.application.monolith.location.LocationGateway;
import com.fulfilment.application.monolith.warehouses.domain.WarehouseValidationException;
import org.junit.jupiter.api.Test;

public class ReplaceWarehouseUseCaseTest {
  @Test
  void archivesOldWarehouseAndCreatesReplacement() {
    var store = new InMemoryWarehouseStore();
    var oldWarehouse = InMemoryWarehouseStore.warehouse("MWH.100", "AMSTERDAM-001", 40, 10);
    store.warehouses.add(oldWarehouse);
    var replacement = InMemoryWarehouseStore.warehouse("MWH.100", "AMSTERDAM-002", 50, 10);

    new ReplaceWarehouseUseCase(store, new LocationGateway()).replace(replacement);

    assertNotNull(oldWarehouse.archivedAt);
    assertEquals(replacement, store.findByBusinessUnitCode("MWH.100"));
    assertEquals(2, store.warehouses.size());
  }

  @Test
  void rejectsReplacementWithDifferentStock() {
    var store = new InMemoryWarehouseStore();
    store.warehouses.add(InMemoryWarehouseStore.warehouse("MWH.100", "AMSTERDAM-001", 40, 10));
    var replacement = InMemoryWarehouseStore.warehouse("MWH.100", "AMSTERDAM-002", 50, 9);

    assertThrows(
        WarehouseValidationException.class,
        () -> new ReplaceWarehouseUseCase(store, new LocationGateway()).replace(replacement));
  }
}
