package com.fulfilment.application.monolith.warehouses.domain;

public class WarehouseNotFoundException extends RuntimeException {
  public WarehouseNotFoundException(String businessUnitCode) {
    super("Active warehouse " + businessUnitCode + " does not exist");
  }
}
