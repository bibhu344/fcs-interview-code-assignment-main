package com.fulfilment.application.monolith.stores;

/** Immutable message captured while the database transaction is still active. */
public record StoreChangedEvent(Type type, String name, int quantityProductsInStock) {

  public enum Type {
    CREATED,
    UPDATED
  }

  public static StoreChangedEvent created(Store store) {
    return new StoreChangedEvent(Type.CREATED, store.name, store.quantityProductsInStock);
  }

  public static StoreChangedEvent updated(Store store) {
    return new StoreChangedEvent(Type.UPDATED, store.name, store.quantityProductsInStock);
  }

  Store toStore() {
    Store store = new Store(name);
    store.quantityProductsInStock = quantityProductsInStock;
    return store;
  }
}
