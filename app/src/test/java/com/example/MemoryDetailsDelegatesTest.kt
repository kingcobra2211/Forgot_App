package com.example

import com.example.data.model.GiftDetail
import com.example.data.model.Memory
import com.example.data.model.MemoryWithDetails
import com.example.data.model.MoneyDetail
import com.example.data.model.ParkingDetail
import com.example.data.model.PlaceDetail
import com.example.ui.utils.CategoryRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MemoryDetailsDelegatesTest {

    @Test
    fun credentialsDelegates_readUsernameAndPasswordFromPlaceDetail() {
        val m = MemoryWithDetails(
            memory = Memory(id = 1, title = "Gmail", description = "", category = "Credentials"),
            placeDetail = PlaceDetail(
                memoryId = 1,
                placeName = "Gmail",
                address = "user@example.com",
                gpsLocation = "secret-value",
                contactPerson = "",
                website = ""
            )
        )
        assertEquals("user@example.com", m.username)
        assertEquals("secret-value", m.password)
        assertNull(m.phone)
    }

    @Test
    fun peopleDelegates_readPhoneAndAddressFromPlaceDetail() {
        val m = MemoryWithDetails(
            memory = Memory(id = 2, title = "Alice", description = "", category = "People"),
            placeDetail = PlaceDetail(
                memoryId = 2,
                placeName = "Alice",
                address = "123 Main St",
                gpsLocation = "",
                contactPerson = "+919999999999",
                website = ""
            )
        )
        assertEquals("Alice", m.person)
        assertEquals("+919999999999", m.phone)
        assertEquals("123 Main St", m.address)
        assertNull(m.password)
    }

    @Test
    fun vehicleAndMoneyDelegates_resolveCorrectly() {
        val vehicle = MemoryWithDetails(
            memory = Memory(id = 3, title = "Car", description = "", category = "Vehicle"),
            parkingDetail = ParkingDetail(
                memoryId = 3,
                floorLevel = "B2",
                slotNumber = "42",
                parkingName = "TS09AB1234",
                gpsLocationDescription = "Mall",
                vehicleName = "Honda City"
            )
        )
        assertEquals("Honda City", vehicle.vehicleName)
        assertEquals("B2", vehicle.parkingFloor)
        assertEquals("42", vehicle.parkingSlot)

        val pendingMoney = MemoryWithDetails(
            memory = Memory(id = 4, title = "Loan", description = "", category = "Money"),
            moneyDetail = MoneyDetail(4, "Bob", 500.0, "INR", "Lent", null, "Pending")
        )
        assertFalse(pendingMoney.isPaid)
        val returnedMoney = pendingMoney.copy(
            moneyDetail = pendingMoney.moneyDetail?.copy(status = "Returned")
        )
        assertTrue(returnedMoney.isPaid)

        val gift = MemoryWithDetails(
            memory = Memory(id = 5, title = "Watch", description = "", category = "Gift Idea"),
            giftDetail = GiftDetail(5, "Sam", "Birthday", 2500.0, "Pending")
        )
        assertEquals("Sam", gift.person)
        assertEquals(2500.0, gift.price!!, 0.001)
    }

    @Test
    fun categoryFilterAliasMatching_matchesLegacyAndCanonical() {
        val legacyCategories = listOf("note", "Note", "parking", "document", "place", "shopping", "gift idea")
        val canonicalTargets = listOf("Notes", "Notes", "Vehicle", "Documents", "Places", "Wishlist", "Wishlist")
        legacyCategories.zip(canonicalTargets).forEach { (legacy, expected) ->
            assertEquals(expected, CategoryRegistry.getCategoryItem(legacy).name)
        }
    }
}
