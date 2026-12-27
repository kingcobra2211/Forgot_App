package com.example

import com.example.ui.theme.ThemeRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeRegistryTest {

    @Test
    fun registry_hasAtLeast16UniqueThemes_withDarkAndLight() {
        val themes = ThemeRegistry.themes
        assertTrue(themes.size >= 16)
        assertEquals(themes.size, themes.map { it.key }.distinct().size)
        assertEquals(themes.size, themes.map { it.name }.distinct().size)
        assertTrue(themes.any { it.isDark })
        assertTrue(themes.any { !it.isDark })
    }

    @Test
    fun resolve_handlesLegacyAliasesAndFallback() {
        assertEquals("midnight_orchid", ThemeRegistry.resolve("purple").key)
        assertEquals("emerald_luxe", ThemeRegistry.resolve("green").key)
        assertEquals("dark", ThemeRegistry.resolve("unknown_theme").key)
        assertEquals("coffee_cream", ThemeRegistry.resolve("coffee_cream").key)
    }
}
