package com.fulfilment.application.monolith.warehouses.domain.usecases;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import java.util.ArrayList;
import java.util.List;

class InMemoryWarehouseStore implements WarehouseStore {
  final List<Warehouse> warehouses = new ArrayList<>();

  @Override
  public List<Warehouse> getAll() {
    return warehouses.stream().filter(w -> w.archivedAt == null).toList();
  }

  @Override
  public void create(Warehouse warehouse) {
    warehouses.add(warehouse);
  }

  @Override
  public void update(Warehouse warehouse) {}

  @Override
  public void remove(Warehouse warehouse) {
    warehouse.archivedAt = java.time.LocalDateTime.now();
  }

  @Override
  public Warehouse findByBusinessUnitCode(String code) {
    return getAll().stream()
        .filter(w -> w.businessUnitCode.equalsIgnoreCase(code))
        .findFirst()
        .orElse(null);
  }

  static Warehouse warehouse(String code, String location, int capacity, int stock) {
    Warehouse warehouse = new Warehouse();
    warehouse.businessUnitCode = code;
    warehouse.location = location;
    warehouse.capacity = capacity;
    warehouse.stock = stock;
    return warehouse;
  }
}
