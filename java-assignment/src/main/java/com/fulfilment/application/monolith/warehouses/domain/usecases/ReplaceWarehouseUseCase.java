package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.WarehouseNotFoundException;
import com.fulfilment.application.monolith.warehouses.domain.WarehouseValidationException;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import com.fulfilment.application.monolith.warehouses.domain.validation.WarehouseValidator;
import jakarta.enterprise.context.ApplicationScoped;
import java.time.LocalDateTime;

@ApplicationScoped
public class ReplaceWarehouseUseCase
        implements ReplaceWarehouseOperation {

  private final WarehouseStore warehouseStore;
  private final WarehouseValidator warehouseValidator;

  public ReplaceWarehouseUseCase(
          WarehouseStore warehouseStore,
          WarehouseValidator warehouseValidator) {
    this.warehouseStore = warehouseStore;
    this.warehouseValidator = warehouseValidator;
  }

  @Override
  public void replace(Warehouse newWarehouse) {

    // Validate the basic request before using the business-unit code.
    if (newWarehouse == null
            || newWarehouse.businessUnitCode == null
            || newWarehouse.businessUnitCode.isBlank()) {
      throw new WarehouseValidationException(
              "Business unit code is required");
    }

    // Find the current active warehouse.
    Warehouse currentWarehouse =
            warehouseStore.findByBusinessUnitCode(
                    newWarehouse.businessUnitCode.trim());

    if (currentWarehouse == null) {
      throw new WarehouseNotFoundException(
              newWarehouse.businessUnitCode);
    }

    // Validate stock, capacity, location and location limits.
    warehouseValidator.validateForReplacement(
            currentWarehouse,
            newWarehouse);

    // Archive the current warehouse.
    currentWarehouse.archivedAt = LocalDateTime.now();
    warehouseStore.remove(currentWarehouse);

    // Create the replacement using the same business-unit code.
    newWarehouse.businessUnitCode =
            currentWarehouse.businessUnitCode;
    newWarehouse.createdAt = LocalDateTime.now();
    newWarehouse.archivedAt = null;

    warehouseStore.create(newWarehouse);
  }
}