package com.example

import com.example.data.model.CarType
import com.example.data.model.GarageCatalog
import com.example.ui.util.formatEgyptianWhatsAppNumber
import org.junit.Assert.assertEquals
import org.junit.Test

class VicGarageCatalogTest {

    @Test
    fun `catalog contains 8 wash services and 2 additional services`() {
        assertEquals(8, GarageCatalog.washServices.size)
        assertEquals(2, GarageCatalog.otherServices.size)
    }

    @Test
    fun `pricing adjusts for 7 seater on exterior and full wash`() {
        val exterior = GarageCatalog.findById("wash_exterior")
        assertEquals(100, exterior.priceFor(CarType.NORMAL))
        assertEquals(125, exterior.priceFor(CarType.SEVEN_SEATER))

        val fullWash = GarageCatalog.findById("wash_full")
        assertEquals(200, fullWash.priceFor(CarType.NORMAL))
        assertEquals(250, fullWash.priceFor(CarType.SEVEN_SEATER))

        val trunk = GarageCatalog.findById("wash_trunk")
        assertEquals(50, trunk.priceFor(CarType.NORMAL))
        assertEquals(50, trunk.priceFor(CarType.SEVEN_SEATER))

        val diag = GarageCatalog.findById("diag_computer")
        assertEquals(0, diag.priceFor(CarType.NORMAL))
        assertEquals("اسألنا", diag.catalogPriceText)
    }

    @Test
    fun `whatsapp formatting normalizes Egyptian phone numbers`() {
        assertEquals("201012130914", formatEgyptianWhatsAppNumber("01012130914"))
        assertEquals("201012130914", formatEgyptianWhatsAppNumber("201012130914"))
        assertEquals("201012130914", formatEgyptianWhatsAppNumber("1012130914"))
    }
}
