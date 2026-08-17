package com.fulfilment.application.monolith.stores;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.enterprise.event.TransactionPhase;
import jakarta.inject.Inject;

/** Propagates store changes only after the surrounding database transaction committed. */
@ApplicationScoped
public class StoreLegacySynchronizer {

  @Inject LegacyStoreManagerGateway legacyStoreManagerGateway;

  void synchronize(@Observes(during = TransactionPhase.AFTER_SUCCESS) StoreChangedEvent event) {
    Store store = event.toStore();
    if (event.type() == StoreChangedEvent.Type.CREATED) {
      legacyStoreManagerGateway.createStoreOnLegacySystem(store);
    } else {
      legacyStoreManagerGateway.updateStoreOnLegacySystem(store);
    }
  }
}
