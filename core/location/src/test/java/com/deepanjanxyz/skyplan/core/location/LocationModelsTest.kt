package com.deepanjanxyz.skyplan.core.location

import org.junit.Assert.assertEquals
import org.junit.Test

class LocationModelsTest {

  @Test
  fun providerSourceMapsAndroidProvidersCleanly() {
    assertEquals(LocationProviderSource.GPS, LocationProviderSource.fromAndroidProvider("gps"))
    assertEquals(LocationProviderSource.NETWORK, LocationProviderSource.fromAndroidProvider("network"))
    assertEquals(LocationProviderSource.NETWORK, LocationProviderSource.fromAndroidProvider("passive"))
  }
}
