package com.fulfilment.application.monolith.fulfilments;

import com.fulfilment.application.monolith.products.Product;
import com.fulfilment.application.monolith.products.ProductRepository;
import com.fulfilment.application.monolith.stores.Store;
import com.fulfilment.application.monolith.warehouses.adapters.database.DbWarehouse;
import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
public class FulfilmentService {

    private final FulfilmentRepository fulfilmentRepository;
    private final FulfilmentValidator fulfilmentValidator;
    private final ProductRepository productRepository;
    private final WarehouseRepository warehouseRepository;

    public FulfilmentService(
            FulfilmentRepository fulfilmentRepository,
            FulfilmentValidator fulfilmentValidator,
            ProductRepository productRepository,
            WarehouseRepository warehouseRepository) {

        this.fulfilmentRepository = fulfilmentRepository;
        this.fulfilmentValidator = fulfilmentValidator;
        this.productRepository = productRepository;
        this.warehouseRepository = warehouseRepository;
    }

    @Transactional
    public Fulfilment associate(
            Long storeId,
            Long productId,
            String warehouseIdentifier) {

        Store store = Store.findById(storeId);

        if (store == null) {
            throw new FulfilmentNotFoundException(
                    "Store " + storeId + " does not exist");
        }

        Product product =
                productRepository.findById(productId);

        if (product == null) {
            throw new FulfilmentNotFoundException(
                    "Product " + productId + " does not exist");
        }

        DbWarehouse warehouse =
                warehouseRepository.findActiveEntityByIdentifier(
                        warehouseIdentifier);

        if (warehouse == null) {
            throw new FulfilmentNotFoundException(
                    "Active warehouse "
                            + warehouseIdentifier
                            + " does not exist");
        }

        fulfilmentValidator.validateAssociation(
                store, product, warehouse);

        Fulfilment fulfilment =
                new Fulfilment(store, product, warehouse);

        fulfilmentRepository.persist(fulfilment);

        return fulfilment;
    }

    public List<Fulfilment> findAll() {
        return fulfilmentRepository.listAll();
    }
}