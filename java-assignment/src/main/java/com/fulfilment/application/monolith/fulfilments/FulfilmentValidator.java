package com.fulfilment.application.monolith.fulfilments;

import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class FulfilmentValidator {

    private static final long MAX_WAREHOUSES_PER_PRODUCT_AND_STORE = 2;
    private static final long MAX_WAREHOUSES_PER_STORE = 3;
    private static final long MAX_PRODUCTS_PER_WAREHOUSE = 5;

    private final FulfilmentRepository fulfilmentRepository;

    public FulfilmentValidator(
            FulfilmentRepository fulfilmentRepository) {
        this.fulfilmentRepository = fulfilmentRepository;
    }

    public void validateAssociation(
            Store store,
            Product product,
            DbWarehouse warehouse) {

        validateRequiredEntities(store, product, warehouse);

        Long storeId = store.id;
        Long productId = product.id;
        Long warehouseId = warehouse.id;

        if (fulfilmentRepository.associationExists(
                storeId, productId, warehouseId)) {

            throw new FulfilmentValidationException(
                    "This fulfilment association already exists");
        }

        validateWarehousesForProduct(
                storeId, productId);

        validateWarehousesForStore(
                storeId, warehouseId);

        validateProductsForWarehouse(
                warehouseId, productId);
    }

    private void validateRequiredEntities(
            Store store,
            Product product,
            DbWarehouse warehouse) {

        if (store == null) {
            throw new FulfilmentValidationException(
                    "Store is required");
        }

        if (product == null) {
            throw new FulfilmentValidationException(
                    "Product is required");
        }

        if (warehouse == null) {
            throw new FulfilmentValidationException(
                    "Warehouse is required");
        }

        if (store.id == null
                || product.id == null
                || warehouse.id == null) {

            throw new FulfilmentValidationException(
                    "Store, product and warehouse must already exist");
        }

        if (warehouse.archivedAt != null) {
            throw new FulfilmentValidationException(
                    "Archived warehouses cannot fulfil products");
        }
    }

    private void validateWarehousesForProduct(
            Long storeId,
            Long productId) {

        long warehouseCount =
                fulfilmentRepository
                        .countWarehousesForStoreAndProduct(
                                storeId, productId);

        if (warehouseCount
                >= MAX_WAREHOUSES_PER_PRODUCT_AND_STORE) {

            throw new FulfilmentValidationException(
                    "A product can be fulfilled by a maximum of "
                            + MAX_WAREHOUSES_PER_PRODUCT_AND_STORE
                            + " warehouses per store");
        }
    }

    private void validateWarehousesForStore(
            Long storeId,
            Long warehouseId) {

        boolean warehouseAlreadyUsed =
                fulfilmentRepository.storeAlreadyUsesWarehouse(
                        storeId, warehouseId);

        if (warehouseAlreadyUsed) {
            return;
        }

        long warehouseCount =
                fulfilmentRepository
                        .countWarehousesForStore(storeId);

        if (warehouseCount >= MAX_WAREHOUSES_PER_STORE) {
            throw new FulfilmentValidationException(
                    "A store can be fulfilled by a maximum of "
                            + MAX_WAREHOUSES_PER_STORE
                            + " warehouses");
        }
    }

    private void validateProductsForWarehouse(
            Long warehouseId,
            Long productId) {

        boolean productAlreadyStored =
                fulfilmentRepository
                        .warehouseAlreadyStoresProduct(
                                warehouseId, productId);

        if (productAlreadyStored) {
            return;
        }

        long productCount =
                fulfilmentRepository
                        .countProductsForWarehouse(warehouseId);

        if (productCount >= MAX_PRODUCTS_PER_WAREHOUSE) {
            throw new FulfilmentValidationException(
                    "A warehouse can store a maximum of "
                            + MAX_PRODUCTS_PER_WAREHOUSE
                            + " product types");
        }
    }
}