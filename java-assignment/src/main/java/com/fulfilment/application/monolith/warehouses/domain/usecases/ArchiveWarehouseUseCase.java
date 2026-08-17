package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.ArchiveWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ArchiveWarehouseUseCase implements ArchiveWarehouseOperation {

  private final WarehouseStore warehouseStore;

  public ArchiveWarehouseUseCase(WarehouseStore warehouseStore) {
    this.warehouseStore = warehouseStore;
  }

  @Override
  public void archive(Warehouse warehouse) {
    if (warehouse == null
        || warehouse.businessUnitCode == null
        || warehouseStore.findByBusinessUnitCode(warehouse.businessUnitCode) == null) {
      throw new com.fulfilment.application.monolith.warehouses.domain.WarehouseNotFoundException(
          warehouse == null ? "null" : warehouse.businessUnitCode);
    }
    warehouse.archivedAt = java.time.LocalDateTime.now();
    warehouseStore.remove(warehouse);
  }
}
