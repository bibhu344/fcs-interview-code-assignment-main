package com.fulfilment.application.monolith.warehouses.domain.usecases;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

public class ArchiveWarehouseUseCaseTest {
  @Test
  void archivesInsteadOfDeletingWarehouse() {
    var store = new InMemoryWarehouseStore();
    var warehouse = InMemoryWarehouseStore.warehouse("MWH.100", "AMSTERDAM-001", 20, 5);
    store.warehouses.add(warehouse);

    new ArchiveWarehouseUseCase(store).archive(warehouse);

    assertEquals(0, store.getAll().size());
    assertEquals(1, store.warehouses.size());
    assertNotNull(warehouse.archivedAt);
  }
}
