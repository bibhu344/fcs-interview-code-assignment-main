package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ReplaceWarehouseUseCase implements ReplaceWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final LocationResolver locationResolver;

  public ReplaceWarehouseUseCase(WarehouseStore warehouseStore, LocationResolver locationResolver) {
    this.warehouseStore = warehouseStore;
    this.locationResolver = locationResolver;
  }

  @Override
  public void replace(Warehouse newWarehouse) {
    if (newWarehouse == null || newWarehouse.businessUnitCode == null) {
      throw new com.fulfilment.application.monolith.warehouses.domain.WarehouseValidationException(
          "Business unit code is required");
    }
    Warehouse current = warehouseStore.findByBusinessUnitCode(newWarehouse.businessUnitCode);
    if (current == null) {
      throw new com.fulfilment.application.monolith.warehouses.domain.WarehouseNotFoundException(
          newWarehouse.businessUnitCode);
    }
    if (!java.util.Objects.equals(current.stock, newWarehouse.stock)) {
      throw new com.fulfilment.application.monolith.warehouses.domain.WarehouseValidationException(
          "Replacement warehouse stock must match the current warehouse stock");
    }

    WarehouseRules.validate(
        newWarehouse, warehouseStore, locationResolver, current, true);
    current.archivedAt = java.time.LocalDateTime.now();
    warehouseStore.remove(current);

    newWarehouse.createdAt = java.time.LocalDateTime.now();
    newWarehouse.archivedAt = null;
    warehouseStore.create(newWarehouse);
  }
}
