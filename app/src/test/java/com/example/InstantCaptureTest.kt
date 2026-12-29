package com.example

import com.example.ui.utils.CategoryRegistry
import com.example.ui.viewmodel.MemoryViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InstantCaptureTest {

    @Test
    fun categoryRegistry_resolvesInboxAndUnsorted_withoutPollutingNineCategories() {
        assertEquals(9, CategoryRegistry.categories.size)
        assertFalse(CategoryRegistry.categories.any { it.name.equals("Inbox", ignoreCase = true) })
        assertEquals("Inbox", CategoryRegistry.getCategoryItem("Inbox").name)
        assertEquals("Inbox", CategoryRegistry.getCategoryItem("unsorted").name)
    }

    @Test
    fun generateQuickTextTitle_extractsFirstLineAndTruncates() {
        assertEquals("Buy milk tomorrow", MemoryViewModel.generateQuickTextTitle("  Buy milk tomorrow\nExtra note"))
        val long = "A".repeat(60)
        val generated = MemoryViewModel.generateQuickTextTitle(long, maxLen = 20)
        assertTrue(generated.length <= 20)
        assertTrue(generated.endsWith("…"))
    }

    @Test
    fun defaultInstantTitle_usesExpectedPrefix() {
        assertTrue(MemoryViewModel.defaultInstantTitle("Photo").startsWith("Photo - "))
        assertTrue(MemoryViewModel.defaultInstantTitle("Voice Note").startsWith("Voice Note - "))
    }
}
