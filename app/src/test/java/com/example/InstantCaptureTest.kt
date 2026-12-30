package com.example

import com.example.data.model.Memory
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
    fun defaultInstantTitle_usesExpectedPrefixAndIncludesTime() {
        val photo = MemoryViewModel.defaultInstantTitle("Photo Capture")
        val voice = MemoryViewModel.defaultInstantTitle("Voice Note")
        assertTrue(photo.startsWith("Photo Capture - "))
        assertTrue(voice.startsWith("Voice Note - "))
        assertTrue(photo.contains(":"))
        assertTrue(voice.contains(":"))
    }

    @Test
    fun resolveInstantTitle_prefersCustomTitleOrFallsBack() {
        assertEquals("My Bike RC", MemoryViewModel.resolveInstantTitle("  My Bike RC  ", "Photo Capture"))
        val fallback = MemoryViewModel.resolveInstantTitle("   ", "Photo Capture")
        assertTrue(fallback.startsWith("Photo Capture - "))
    }

    @Test
    fun isInstantCapture_separatesInboxFromRegularCategories() {
        val instant = Memory(title = "T", description = "", category = "Inbox")
        val regular = Memory(title = "T", description = "", category = "Vehicle")
        assertTrue(MemoryViewModel.isInstantCapture(instant))
        assertFalse(MemoryViewModel.isInstantCapture(regular))
    }

    @Test
    fun detectInstantCaptureType_identifiesAllFourTypes() {
        assertEquals("Voice", MemoryViewModel.detectInstantCaptureType(Memory(title = "V", description = "", category = "Inbox", voicePath = "/a/voice_1.m4a")))
        assertEquals("Gallery", MemoryViewModel.detectInstantCaptureType(Memory(title = "G", description = "", category = "Inbox", photoPath = "/a/gallery_1.jpg")))
        assertEquals("Photo", MemoryViewModel.detectInstantCaptureType(Memory(title = "P", description = "", category = "Inbox", photoPath = "/a/photo_1.jpg")))
        assertEquals("Quick Text", MemoryViewModel.detectInstantCaptureType(Memory(title = "Q", description = "hi", category = "Inbox")))
    }
}
