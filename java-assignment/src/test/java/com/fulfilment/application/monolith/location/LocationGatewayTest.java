package com.fulfilment.application.monolith.location;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

public class LocationGatewayTest {

  @Test
  public void testWhenResolveExistingLocationShouldReturn() {
    var location = new LocationGateway().resolveByIdentifier("ZWOLLE-001");
    assertEquals("ZWOLLE-001", location.identification);
  }

  @Test
  public void testWhenResolveUnknownLocationShouldReturnNull() {
    assertNull(new LocationGateway().resolveByIdentifier("UNKNOWN"));
  }
}
