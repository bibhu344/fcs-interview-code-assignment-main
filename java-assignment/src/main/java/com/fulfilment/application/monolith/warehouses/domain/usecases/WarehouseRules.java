package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.WarehouseValidationException;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;

final class WarehouseRules {

  private WarehouseRules() {}

  static void validate(
      Warehouse candidate,
      WarehouseStore warehouseStore,
      LocationResolver locationResolver,
      Warehouse warehouseBeingReplaced,
      boolean businessUnitCodeMayExist) {
    if (candidate == null) {
      throw new WarehouseValidationException("Warehouse data is required");
    }
    if (candidate.businessUnitCode == null || candidate.businessUnitCode.isBlank()) {
      throw new WarehouseValidationException("Business unit code is required");
    }
    candidate.businessUnitCode = candidate.businessUnitCode.trim();
    if (!businessUnitCodeMayExist
        && warehouseStore.findByBusinessUnitCode(candidate.businessUnitCode) != null) {
      throw new WarehouseValidationException(
          "Business unit code " + candidate.businessUnitCode + " already exists");
    }
    if (candidate.location == null || candidate.location.isBlank()) {
      throw new WarehouseValidationException("Location is required");
    }
    candidate.location = candidate.location.trim();
    Location location = locationResolver.resolveByIdentifier(candidate.location);
    if (location == null) {
      throw new WarehouseValidationException(
          "Location " + candidate.location + " does not exist");
    }
    if (candidate.capacity == null || candidate.capacity < 0) {
      throw new WarehouseValidationException("Capacity must be zero or greater");
    }
    if (candidate.stock == null || candidate.stock < 0) {
      throw new WarehouseValidationException("Stock must be zero or greater");
    }
    if (candidate.stock > candidate.capacity) {
      throw new WarehouseValidationException("Warehouse capacity cannot be lower than its stock");
    }

    var activeAtLocation =
        warehouseStore.getAll().stream()
            .filter(warehouse -> warehouse.location.equalsIgnoreCase(candidate.location))
            .filter(warehouse -> warehouse != warehouseBeingReplaced)
            .filter(
                warehouse ->
                    warehouseBeingReplaced == null
                        || !sameWarehouse(warehouse, warehouseBeingReplaced))
            .toList();

    if (activeAtLocation.size() >= location.maxNumberOfWarehouses) {
      throw new WarehouseValidationException(
          "Maximum number of warehouses reached for location " + candidate.location);
    }
    long totalCapacity =
        activeAtLocation.stream().mapToLong(warehouse -> warehouse.capacity).sum();
    if (totalCapacity + candidate.capacity > location.maxCapacity) {
      throw new WarehouseValidationException(
          "Total warehouse capacity exceeds the maximum for location " + candidate.location);
    }
  }

  private static boolean sameWarehouse(Warehouse left, Warehouse right) {
    return left.businessUnitCode.equalsIgnoreCase(right.businessUnitCode)
        && left.archivedAt == null;
  }
}
