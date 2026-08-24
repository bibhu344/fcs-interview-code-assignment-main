package com.fulfilment.application.monolith.warehouses.adapters.database;

import com.fulfilment.application.monolith.warehouses.domain.models.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.ports.WarehouseStore;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class WarehouseRepository
        implements WarehouseStore, PanacheRepository<DbWarehouse> {

  @Override
  public List<Warehouse> getAll() {
    return find("archivedAt is null")
            .list()
            .stream()
            .map(DbWarehouse::toWarehouse)
            .toList();
  }

  @Override
  @Transactional
  public void create(Warehouse warehouse) {
    DbWarehouse entity = new DbWarehouse();

    if (warehouse.createdAt == null) {
      warehouse.createdAt = LocalDateTime.now();
    }

    copy(warehouse, entity);
    persist(entity);
  }

  @Override
  @Transactional
  public void update(Warehouse warehouse) {
    DbWarehouse entity =
            find(
                    "businessUnitCode = ?1 and archivedAt is null",
                    warehouse.businessUnitCode)
                    .firstResult();

    if (entity == null) {
      throw new IllegalStateException(
              "Active warehouse "
                      + warehouse.businessUnitCode
                      + " does not exist");
    }

    copy(warehouse, entity);
  }

  @Override
  @Transactional
  public void remove(Warehouse warehouse) {
    DbWarehouse entity =
            find(
                    "businessUnitCode = ?1 and archivedAt is null",
                    warehouse.businessUnitCode)
                    .firstResult();

    if (entity != null) {
      entity.archivedAt =
              warehouse.archivedAt == null
                      ? LocalDateTime.now()
                      : warehouse.archivedAt;
    }
  }

  @Override
  public Warehouse findByBusinessUnitCode(String buCode) {
    DbWarehouse entity =
            find(
                    "businessUnitCode = ?1 and archivedAt is null",
                    buCode)
                    .firstResult();

    return entity == null
            ? null
            : entity.toWarehouse();
  }

  public Warehouse findByIdentifier(String identifier) {
    DbWarehouse entity =
            findActiveEntityByIdentifier(identifier);

    return entity == null
            ? null
            : entity.toWarehouse();
  }

  public DbWarehouse findActiveEntityByIdentifier(
          String identifier) {

    if (identifier == null || identifier.isBlank()) {
      return null;
    }

    DbWarehouse byBusinessUnitCode =
            find(
                    "businessUnitCode = ?1 and archivedAt is null",
                    identifier)
                    .firstResult();

    if (byBusinessUnitCode != null) {
      return byBusinessUnitCode;
    }

    try {
      Long databaseId = Long.valueOf(identifier);

      DbWarehouse byId = findById(databaseId);

      if (byId == null || byId.archivedAt != null) {
        return null;
      }

      return byId;

    } catch (NumberFormatException exception) {
      return null;
    }
  }

  private void copy(
          Warehouse source,
          DbWarehouse target) {

    target.businessUnitCode = source.businessUnitCode;
    target.location = source.location;
    target.capacity = source.capacity;
    target.stock = source.stock;
    target.createdAt = source.createdAt;
    target.archivedAt = source.archivedAt;
  }
}