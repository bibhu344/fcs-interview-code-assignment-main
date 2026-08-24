package com.fulfilment.application.monolith.fulfilments;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class FulfilmentRepository
        implements PanacheRepository<Fulfilment> {

    public boolean associationExists(
            Long storeId,
            Long productId,
            Long warehouseId) {

        return count(
                "store.id = ?1 and product.id = ?2 and warehouse.id = ?3",
                storeId,
                productId,
                warehouseId)
                > 0;
    }

    public boolean storeAlreadyUsesWarehouse(
            Long storeId,
            Long warehouseId) {

        return count(
                "store.id = ?1 and warehouse.id = ?2",
                storeId,
                warehouseId)
                > 0;
    }

    public boolean warehouseAlreadyStoresProduct(
            Long warehouseId,
            Long productId) {

        return count(
                "warehouse.id = ?1 and product.id = ?2",
                warehouseId,
                productId)
                > 0;
    }

    public long countWarehousesForStoreAndProduct(
            Long storeId,
            Long productId) {

        return getEntityManager()
                .createQuery(
                        """
                        select count(distinct fulfilment.warehouse.id)
                        from Fulfilment fulfilment
                        where fulfilment.store.id = :storeId
                          and fulfilment.product.id = :productId
                        """,
                        Long.class)
                .setParameter("storeId", storeId)
                .setParameter("productId", productId)
                .getSingleResult();
    }

    public long countWarehousesForStore(Long storeId) {
        return getEntityManager()
                .createQuery(
                        """
                        select count(distinct fulfilment.warehouse.id)
                        from Fulfilment fulfilment
                        where fulfilment.store.id = :storeId
                        """,
                        Long.class)
                .setParameter("storeId", storeId)
                .getSingleResult();
    }

    public long countProductsForWarehouse(Long warehouseId) {
        return getEntityManager()
                .createQuery(
                        """
                        select count(distinct fulfilment.product.id)
                        from Fulfilment fulfilment
                        where fulfilment.warehouse.id = :warehouseId
                        """,
                        Long.class)
                .setParameter("warehouseId", warehouseId)
                .getSingleResult();
    }
}