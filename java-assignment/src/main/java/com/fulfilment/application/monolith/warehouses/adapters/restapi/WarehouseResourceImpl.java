package com.fulfilment.application.monolith.warehouses.adapters.restapi;

import com.fulfilment.application.monolith.warehouses.adapters.database.WarehouseRepository;
import com.warehouse.api.WarehouseResource;
import com.warehouse.api.beans.Warehouse;
import com.fulfilment.application.monolith.warehouses.domain.WarehouseNotFoundException;
import com.fulfilment.application.monolith.warehouses.domain.WarehouseValidationException;
import com.fulfilment.application.monolith.warehouses.domain.ports.ArchiveWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.CreateWarehouseOperation;
import com.fulfilment.application.monolith.warehouses.domain.ports.ReplaceWarehouseOperation;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.constraints.NotNull;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import org.jboss.resteasy.reactive.server.ServerResponseFilter;

import java.util.List;

@RequestScoped
public class WarehouseResourceImpl implements WarehouseResource {

  @Inject private WarehouseRepository warehouseRepository;
  @Inject CreateWarehouseOperation createWarehouseOperation;
  @Inject ArchiveWarehouseOperation archiveWarehouseOperation;
  @Inject ReplaceWarehouseOperation replaceWarehouseOperation;

  @Override
  public List<Warehouse> listAllWarehousesUnits() {
    return warehouseRepository.getAll().stream().map(this::toWarehouseResponse).toList();
  }

  @Override
  @Transactional
  public Warehouse createANewWarehouseUnit(@NotNull Warehouse data) {
    var domainWarehouse = toDomain(data);
    try {
      createWarehouseOperation.create(domainWarehouse);
      return toWarehouseResponse(domainWarehouse);
    } catch (WarehouseValidationException exception) {
      throw new BadRequestException(exception.getMessage());
    }
  }
  @ServerResponseFilter
  public void setCreateResponseStatus(
          ContainerRequestContext request,
          ContainerResponseContext response) {

    String path = request.getUriInfo().getPath();

    if ("POST".equals(request.getMethod())
            && ("warehouse".equals(path) || "warehouse/".equals(path))
            && response.getStatus() == 200) {

      response.setStatus(201);
    }
  }

  @Override
  public Warehouse getAWarehouseUnitByID(String id) {
    var warehouse = warehouseRepository.findByIdentifier(id);
    if (warehouse == null) {
      throw new NotFoundException("Active warehouse " + id + " does not exist");
    }
    return toWarehouseResponse(warehouse);
  }

  @Override
  @Transactional
  public void archiveAWarehouseUnitByID(String id) {
    var warehouse = warehouseRepository.findByIdentifier(id);
    if (warehouse == null) {
      throw new NotFoundException("Active warehouse " + id + " does not exist");
    }
    archiveWarehouseOperation.archive(warehouse);
  }

  @Override
  @Transactional
  public Warehouse replaceTheCurrentActiveWarehouse(
      String businessUnitCode, @NotNull Warehouse data) {
    if (data.getBusinessUnitCode() != null
        && !businessUnitCode.equals(data.getBusinessUnitCode())) {
      throw new BadRequestException(
          "Path and request business unit codes must match");
    }
    data.setBusinessUnitCode(businessUnitCode);
    var domainWarehouse = toDomain(data);
    try {
      replaceWarehouseOperation.replace(domainWarehouse);
      return toWarehouseResponse(domainWarehouse);
    } catch (WarehouseNotFoundException exception) {
      throw new NotFoundException(exception.getMessage());
    } catch (WarehouseValidationException exception) {
      throw new BadRequestException(exception.getMessage());
    }
  }

  private Warehouse toWarehouseResponse(
      com.fulfilment.application.monolith.warehouses.domain.models.Warehouse warehouse) {
    var response = new Warehouse();
    response.setBusinessUnitCode(warehouse.businessUnitCode);
    response.setLocation(warehouse.location);
    response.setCapacity(warehouse.capacity);
    response.setStock(warehouse.stock);

    return response;
  }

  private com.fulfilment.application.monolith.warehouses.domain.models.Warehouse toDomain(
      Warehouse request) {
    var warehouse =
        new com.fulfilment.application.monolith.warehouses.domain.models.Warehouse();
    warehouse.businessUnitCode = request.getBusinessUnitCode();
    warehouse.location = request.getLocation();
    warehouse.capacity = request.getCapacity();
    warehouse.stock = request.getStock();
    return warehouse;
  }
}
