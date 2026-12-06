package com.example

import com.example.data.BotanicalCatalog
import com.example.data.RealStrainCatalog
import org.junit.Assert.*
import org.junit.Test

/**
 * Local unit tests verifying strain catalog data integrity and daily quotes.
 */
class ExampleUnitTest {
  @Test
  fun catalog_has_real_strains_and_quotes() {
    assertTrue(RealStrainCatalog.strains.size >= 25)
    val blueDream = RealStrainCatalog.findByName("blue dream")
    assertNotNull(blueDream)
    assertTrue(blueDream!!.thcMax >= blueDream.thcMin)
    assertTrue(blueDream.effects.isNotEmpty())
    assertTrue(blueDream.terpenes.isNotEmpty())
    assertTrue(BotanicalCatalog.positiveMessages.isNotEmpty())
  }
}
