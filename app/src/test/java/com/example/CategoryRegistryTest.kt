package com.example

import com.example.ui.utils.CategoryRegistry
import org.junit.Assert.assertEquals
import org.junit.Test

class CategoryRegistryTest {

    @Test
    fun getCategoryItem_resolvesLegacyAliases() {
        assertEquals("Notes", CategoryRegistry.getCategoryItem("note").name)
        assertEquals("Vehicle", CategoryRegistry.getCategoryItem("parking").name)
        assertEquals("Vehicle", CategoryRegistry.getCategoryItem("car").name)
        assertEquals("Documents", CategoryRegistry.getCategoryItem("document").name)
        assertEquals("Places", CategoryRegistry.getCategoryItem("place").name)
        assertEquals("Wishlist", CategoryRegistry.getCategoryItem("shopping").name)
        assertEquals("Wishlist", CategoryRegistry.getCategoryItem("gift idea").name)
        assertEquals("People", CategoryRegistry.getCategoryItem("contacts").name)
        assertEquals("Credentials", CategoryRegistry.getCategoryItem("password").name)
    }

    @Test
    fun getCategoryItem_preservesUnknownCategoryName() {
        assertEquals("CustomCat", CategoryRegistry.getCategoryItem("CustomCat").name)
    }
}
