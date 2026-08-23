package com.fulfilment.application.monolith.warehouses.domain.validation;

import com.fulfilment.application.monolith.warehouses.domain.WarehouseValidationException;
import com.fulfilment.application.monolith.warehouses.domain.models.Location;
import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.LocationResolver;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Objects;

@ApplicationScoped
public class WarehouseValidator {

    private final WarehouseStore warehouseStore;
    private final LocationResolver locationResolver;

    public WarehouseValidator(
            WarehouseStore warehouseStore,
            LocationResolver locationResolver) {
        this.warehouseStore = warehouseStore;
        this.locationResolver = locationResolver;
    }

    public void validateForCreation(Warehouse warehouse) {
        validateRequiredFields(warehouse);

        if (warehouseStore.findByBusinessUnitCode(
                warehouse.businessUnitCode) != null) {
            throw new WarehouseValidationException(
                    "Business unit code "
                            + warehouse.businessUnitCode
                            + " already exists");
        }

        validateLocationAndCapacity(warehouse, null);
    }

    public void validateForReplacement(
            Warehouse currentWarehouse,
            Warehouse replacement) {

        validateRequiredFields(replacement);

        if (!Objects.equals(currentWarehouse.stock, replacement.stock)) {
            throw new WarehouseValidationException(
                    "Replacement warehouse stock must match "
                            + "the current warehouse stock");
        }

        validateLocationAndCapacity(replacement, currentWarehouse);
    }

    private void validateRequiredFields(Warehouse warehouse) {
        if (warehouse == null) {
            throw new WarehouseValidationException(
                    "Warehouse data is required");
        }

        if (warehouse.businessUnitCode == null
                || warehouse.businessUnitCode.isBlank()) {
            throw new WarehouseValidationException(
                    "Business unit code is required");
        }

        if (warehouse.location == null
                || warehouse.location.isBlank()) {
            throw new WarehouseValidationException(
                    "Location is required");
        }

        if (warehouse.capacity == null || warehouse.capacity < 0) {
            throw new WarehouseValidationException(
                    "Capacity must be zero or greater");
        }

        if (warehouse.stock == null || warehouse.stock < 0) {
            throw new WarehouseValidationException(
                    "Stock must be zero or greater");
        }

        if (warehouse.stock > warehouse.capacity) {
            throw new WarehouseValidationException(
                    "Warehouse capacity cannot be lower than its stock");
        }

        warehouse.businessUnitCode =
                warehouse.businessUnitCode.trim();

        warehouse.location = warehouse.location.trim();
    }

    private void validateLocationAndCapacity(
            Warehouse candidate,
            Warehouse warehouseBeingReplaced) {

        Location location =
                locationResolver.resolveByIdentifier(candidate.location);

        if (location == null) {
            throw new WarehouseValidationException(
                    "Location " + candidate.location + " does not exist");
        }

        var activeWarehousesAtLocation =
                warehouseStore.getAll().stream()
                        .filter(warehouse ->
                                warehouse.location.equalsIgnoreCase(
                                        candidate.location))
                        .filter(warehouse ->
                                warehouseBeingReplaced == null
                                        || !isSameWarehouse(
                                        warehouse,
                                        warehouseBeingReplaced))
                        .toList();

        if (activeWarehousesAtLocation.size()
                >= location.maxNumberOfWarehouses) {
            throw new WarehouseValidationException(
                    "Maximum number of warehouses reached for location "
                            + candidate.location);
        }

        long totalCapacity =
                activeWarehousesAtLocation.stream()
                        .mapToLong(warehouse -> warehouse.capacity)
                        .sum();

        if (totalCapacity + candidate.capacity
                > location.maxCapacity) {
            throw new WarehouseValidationException(
                    "Total warehouse capacity exceeds the maximum "
                            + "for location "
                            + candidate.location);
        }
    }

    private boolean isSameWarehouse(
            Warehouse first,
            Warehouse second) {
        return first.businessUnitCode.equalsIgnoreCase(
                second.businessUnitCode);
    }
}
