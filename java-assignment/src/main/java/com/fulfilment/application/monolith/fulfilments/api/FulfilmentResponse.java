package com.fulfilment.application.monolith.fulfilments.api;

import com.fulfilment.application.monolith.fulfilments.Fulfilment;

public class FulfilmentResponse {

    public Long id;
    public Long storeId;
    public String storeName;
    public Long productId;
    public String productName;
    public Long warehouseId;
    public String warehouseBusinessUnitCode;

    public FulfilmentResponse() {}

    public static FulfilmentResponse from(
            Fulfilment fulfilment) {

        FulfilmentResponse response =
                new FulfilmentResponse();

        response.id = fulfilment.id;

        response.storeId = fulfilment.store.id;
        response.storeName = fulfilment.store.name;

        response.productId = fulfilment.product.id;
        response.productName = fulfilment.product.name;

        response.warehouseId = fulfilment.warehouse.id;
        response.warehouseBusinessUnitCode =
                fulfilment.warehouse.businessUnitCode;

        return response;
    }
}