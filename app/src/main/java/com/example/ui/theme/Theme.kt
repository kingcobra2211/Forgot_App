package com.example.ui.theme

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

data class AppThemeDefinition(
    val key: String,
    val name: String,
    val description: String,
    val isDark: Boolean,
    val colorScheme: ColorScheme,
    val success: Color,
    val warning: Color,
    val inputBackground: Color,
    val divider: Color
)

object ThemeRegistry {

    val themes: List<AppThemeDefinition> = listOf(
        // 1. Dark Vibe
        AppThemeDefinition(
            key = "dark",
            name = "Dark Vibe",
            description = "Balanced charcoal with periwinkle blue",
            isDark = true,
            colorScheme = darkColorScheme(
                primary = Color(0xFF9EB9FF),
                onPrimary = Color(0xFF0A2457),
                primaryContainer = Color(0xFF213C6E),
                onPrimaryContainer = Color(0xFFD9E2FF),
                secondary = Color(0xFF6DD5FA),
                onSecondary = Color(0xFF003444),
                tertiary = Color(0xFFF3A683),
                onTertiary = Color(0xFF47200D),
                background = Color(0xFF111317),
                onBackground = Color(0xFFE6E8EE),
                surface = Color(0xFF1B1E24),
                onSurface = Color(0xFFE6E8EE),
                surfaceVariant = Color(0xFF262A33),
                onSurfaceVariant = Color(0xFFA7AEBC),
                outline = Color(0xFF4B5263),
                error = Color(0xFFFF6B6B),
                onError = Color(0xFF410002)
            ),
            success = Color(0xFF3FD3A0),
            warning = Color(0xFFFFC857),
            inputBackground = Color(0xFF222630),
            divider = Color(0xFF2E3340)
        ),

        // 2. Light Vibe
        AppThemeDefinition(
            key = "light",
            name = "Light Vibe",
            description = "Clean alabaster with royal indigo",
            isDark = false,
            colorScheme = lightColorScheme(
                primary = Color(0xFF3B4FBE),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFDCE2FF),
                onPrimaryContainer = Color(0xFF0B1C5F),
                secondary = Color(0xFF0F8B8D),
                onSecondary = Color(0xFFFFFFFF),
                tertiary = Color(0xFFD97706),
                onTertiary = Color(0xFFFFFFFF),
                background = Color(0xFFF4F6FA),
                onBackground = Color(0xFF181B22),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF181B22),
                surfaceVariant = Color(0xFFE9EDF5),
                onSurfaceVariant = Color(0xFF4F5869),
                outline = Color(0xFFC3CBDA),
                error = Color(0xFFC62828),
                onError = Color(0xFFFFFFFF)
            ),
            success = Color(0xFF167A56),
            warning = Color(0xFFB45309),
            inputBackground = Color(0xFFEEF2F8),
            divider = Color(0xFFDCE2EC)
        ),

        // 3. AMOLED Black
        AppThemeDefinition(
            key = "amoled",
            name = "AMOLED Black",
            description = "Pure black with crisp cyan & silver",
            isDark = true,
            colorScheme = darkColorScheme(
                primary = Color(0xFFFFFFFF),
                onPrimary = Color(0xFF000000),
                primaryContainer = Color(0xFF242424),
                onPrimaryContainer = Color(0xFFFFFFFF),
                secondary = Color(0xFF00E5FF),
                onSecondary = Color(0xFF00363D),
                tertiary = Color(0xFFA78BFA),
                onTertiary = Color(0xFF24105A),
                background = Color(0xFF000000),
                onBackground = Color(0xFFF5F5F5),
                surface = Color(0xFF0D0D0D),
                onSurface = Color(0xFFF5F5F5),
                surfaceVariant = Color(0xFF1A1A1A),
                onSurfaceVariant = Color(0xFFA3A3A3),
                outline = Color(0xFF3A3A3A),
                error = Color(0xFFFF5C5C),
                onError = Color(0xFF3D0000)
            ),
            success = Color(0xFF2EE59D),
            warning = Color(0xFFFFCA28),
            inputBackground = Color(0xFF141414),
            divider = Color(0xFF242424)
        ),

        // 4. Cyber Blue
        AppThemeDefinition(
            key = "blue",
            name = "Cyber Blue",
            description = "Deep navy with electric cyan & coral",
            isDark = true,
            colorScheme = darkColorScheme(
                primary = Color(0xFF00E5FF),
                onPrimary = Color(0xFF003138),
                primaryContainer = Color(0xFF004A56),
                onPrimaryContainer = Color(0xFFB3F6FF),
                secondary = Color(0xFF60A5FA),
                onSecondary = Color(0xFF062A59),
                tertiary = Color(0xFFFF8A65),
                onTertiary = Color(0xFF471A0A),
                background = Color(0xFF091426),
                onBackground = Color(0xFFE1EAF7),
                surface = Color(0xFF112138),
                onSurface = Color(0xFFE1EAF7),
                surfaceVariant = Color(0xFF1A2F4D),
                onSurfaceVariant = Color(0xFF93A8C7),
                outline = Color(0xFF365075),
                error = Color(0xFFFF6B6B),
                onError = Color(0xFF3D0002)
            ),
            success = Color(0xFF34D399),
            warning = Color(0xFFFBBF24),
            inputBackground = Color(0xFF162943),
            divider = Color(0xFF223959)
        ),

        // 5. Ocean Breeze
        AppThemeDefinition(
            key = "ocean_breeze",
            name = "Ocean Breeze",
            description = "Deep slate navy with aqua & seafoam",
            isDark = true,
            colorScheme = darkColorScheme(
                primary = Color(0xFF38BDF8),
                onPrimary = Color(0xFF042B40),
                primaryContainer = Color(0xFF0E4764),
                onPrimaryContainer = Color(0xFFC7EEFF),
                secondary = Color(0xFF2DD4BF),
                onSecondary = Color(0xFF043832),
                tertiary = Color(0xFF99F6E4),
                onTertiary = Color(0xFF05332E),
                background = Color(0xFF0B1622),
                onBackground = Color(0xFFE6F1F8),
                surface = Color(0xFF132231),
                onSurface = Color(0xFFE6F1F8),
                surfaceVariant = Color(0xFF1C3042),
                onSurfaceVariant = Color(0xFF91ABC0),
                outline = Color(0xFF38536B),
                error = Color(0xFFFB7185),
                onError = Color(0xFF470816)
            ),
            success = Color(0xFF2DD4BF),
            warning = Color(0xFFFCD34D),
            inputBackground = Color(0xFF182A3B),
            divider = Color(0xFF263C52)
        ),

        // 6. Midnight Orchid (also handles legacy "purple")
        AppThemeDefinition(
            key = "midnight_orchid",
            name = "Midnight Orchid",
            description = "Charcoal graphite with orchid & blush",
            isDark = true,
            colorScheme = darkColorScheme(
                primary = Color(0xFFC084FC),
                onPrimary = Color(0xFF2E0B52),
                primaryContainer = Color(0xFF4A1D7A),
                onPrimaryContainer = Color(0xFFEDD9FF),
                secondary = Color(0xFFF472B6),
                onSecondary = Color(0xFF4B082B),
                tertiary = Color(0xFF818CF8),
                onTertiary = Color(0xFF161D59),
                background = Color(0xFF14111A),
                onBackground = Color(0xFFEEEAF5),
                surface = Color(0xFF1E1A26),
                onSurface = Color(0xFFEEEAF5),
                surfaceVariant = Color(0xFF2A2435),
                onSurfaceVariant = Color(0xFFABA1BC),
                outline = Color(0xFF4A405C),
                error = Color(0xFFFF6B81),
                onError = Color(0xFF420612)
            ),
            success = Color(0xFF4ADE80),
            warning = Color(0xFFFBBF24),
            inputBackground = Color(0xFF241F2E),
            divider = Color(0xFF342D42)
        ),

        // 7. Emerald Luxe (also handles legacy "green")
        AppThemeDefinition(
            key = "emerald_luxe",
            name = "Emerald Luxe",
            description = "Graphite with emerald & muted gold",
            isDark = true,
            colorScheme = darkColorScheme(
                primary = Color(0xFF34D399),
                onPrimary = Color(0xFF043222),
                primaryContainer = Color(0xFF0E4D38),
                onPrimaryContainer = Color(0xFFC4FBE5),
                secondary = Color(0xFFD4AF37),
                onSecondary = Color(0xFF362A00),
                tertiary = Color(0xFF6EE7B7),
                onTertiary = Color(0xFF032D1E),
                background = Color(0xFF101514),
                onBackground = Color(0xFFEAF2EE),
                surface = Color(0xFF18201E),
                onSurface = Color(0xFFEAF2EE),
                surfaceVariant = Color(0xFF222D2A),
                onSurfaceVariant = Color(0xFF9AB0A7),
                outline = Color(0xFF3D524B),
                error = Color(0xFFF87171),
                onError = Color(0xFF420808)
            ),
            success = Color(0xFF34D399),
            warning = Color(0xFFD4AF37),
            inputBackground = Color(0xFF1D2724),
            divider = Color(0xFF2A3834)
        ),

        // 8. Sunset Ember
        AppThemeDefinition(
            key = "sunset_ember",
            name = "Sunset Ember",
            description = "Warm espresso with coral & amber",
            isDark = true,
            colorScheme = darkColorScheme(
                primary = Color(0xFFFB7185),
                onPrimary = Color(0xFF450715),
                primaryContainer = Color(0xFF6D192B),
                onPrimaryContainer = Color(0xFFFFDCE2),
                secondary = Color(0xFFF59E0B),
                onSecondary = Color(0xFF3B2300),
                tertiary = Color(0xFFFDAA72),
                onTertiary = Color(0xFF451D04),
                background = Color(0xFF191213),
                onBackground = Color(0xFFF5EAEB),
                surface = Color(0xFF241B1C),
                onSurface = Color(0xFFF5EAEB),
                surfaceVariant = Color(0xFF322628),
                onSurfaceVariant = Color(0xFFBCA5A8),
                outline = Color(0xFF5C4649),
                error = Color(0xFFFF6B6B),
                onError = Color(0xFF410002)
            ),
            success = Color(0xFF4ADE80),
            warning = Color(0xFFF59E0B),
            inputBackground = Color(0xFF2B2022),
            divider = Color(0xFF3D2E30)
        ),

        // 9. Arctic Silver (Light)
        AppThemeDefinition(
            key = "arctic_silver",
            name = "Arctic Silver",
            description = "Frost white with steel blue & slate",
            isDark = false,
            colorScheme = lightColorScheme(
                primary = Color(0xFF2563EB),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFDBEAFE),
                onPrimaryContainer = Color(0xFF122C63),
                secondary = Color(0xFF475569),
                onSecondary = Color(0xFFFFFFFF),
                tertiary = Color(0xFF0EA5E9),
                onTertiary = Color(0xFFFFFFFF),
                background = Color(0xFFF1F5F9),
                onBackground = Color(0xFF0F172A),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF0F172A),
                surfaceVariant = Color(0xFFE2E8F0),
                onSurfaceVariant = Color(0xFF475569),
                outline = Color(0xFFCBD5E1),
                error = Color(0xFFDC2626),
                onError = Color(0xFFFFFFFF)
            ),
            success = Color(0xFF059669),
            warning = Color(0xFFD97706),
            inputBackground = Color(0xFFE8EEF5),
            divider = Color(0xFFD6DEE8)
        ),

        // 10. Sage Garden (Light)
        AppThemeDefinition(
            key = "sage_garden",
            name = "Sage Garden",
            description = "Soft cream with sage & terracotta",
            isDark = false,
            colorScheme = lightColorScheme(
                primary = Color(0xFF3F6B54),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFD4E7DC),
                onPrimaryContainer = Color(0xFF132E20),
                secondary = Color(0xFFC26D4A),
                onSecondary = Color(0xFFFFFFFF),
                tertiary = Color(0xFF7C9473),
                onTertiary = Color(0xFFFFFFFF),
                background = Color(0xFFF5F6F1),
                onBackground = Color(0xFF1D241F),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF1D241F),
                surfaceVariant = Color(0xFFE6EAE0),
                onSurfaceVariant = Color(0xFF525E55),
                outline = Color(0xFFC2CBBD),
                error = Color(0xFFB33A3A),
                onError = Color(0xFFFFFFFF)
            ),
            success = Color(0xFF2E6F4E),
            warning = Color(0xFFB46224),
            inputBackground = Color(0xFFECEFE6),
            divider = Color(0xFFD8DDD0)
        ),

        // 11. Royal Gold
        AppThemeDefinition(
            key = "royal_gold",
            name = "Royal Gold",
            description = "Obsidian navy with antique gold & ivory",
            isDark = true,
            colorScheme = darkColorScheme(
                primary = Color(0xFFE5C158),
                onPrimary = Color(0xFF332700),
                primaryContainer = Color(0xFF544109),
                onPrimaryContainer = Color(0xFFFFEBB0),
                secondary = Color(0xFF93A8C7),
                onSecondary = Color(0xFF0E203B),
                tertiary = Color(0xFFF5E6C8),
                onTertiary = Color(0xFF332B1D),
                background = Color(0xFF0E121B),
                onBackground = Color(0xFFF2EFE8),
                surface = Color(0xFF161C29),
                onSurface = Color(0xFFF2EFE8),
                surfaceVariant = Color(0xFF222A3C),
                onSurfaceVariant = Color(0xFFA9B1C2),
                outline = Color(0xFF475066),
                error = Color(0xFFF06A6A),
                onError = Color(0xFF3F0707)
            ),
            success = Color(0xFF4ECBA0),
            warning = Color(0xFFE5C158),
            inputBackground = Color(0xFF1C2434),
            divider = Color(0xFF2C364B)
        ),

        // 12. Rosewood
        AppThemeDefinition(
            key = "rosewood",
            name = "Rosewood",
            description = "Deep mahogany with dusty rose & gold",
            isDark = true,
            colorScheme = darkColorScheme(
                primary = Color(0xFFE88FA1),
                onPrimary = Color(0xFF47121F),
                primaryContainer = Color(0xFF6B2838),
                onPrimaryContainer = Color(0xFFFFDAE2),
                secondary = Color(0xFFD9B38C),
                onSecondary = Color(0xFF3A240E),
                tertiary = Color(0xFFB59EC9),
                onTertiary = Color(0xFF2C1D3A),
                background = Color(0xFF1A1214),
                onBackground = Color(0xFFF4EAEB),
                surface = Color(0xFF251B1E),
                onSurface = Color(0xFFF4EAEB),
                surfaceVariant = Color(0xFF33262A),
                onSurfaceVariant = Color(0xFFBEA6AC),
                outline = Color(0xFF5D464C),
                error = Color(0xFFFF7575),
                onError = Color(0xFF420505)
            ),
            success = Color(0xFF63D19B),
            warning = Color(0xFFE0B268),
            inputBackground = Color(0xFF2C2024),
            divider = Color(0xFF3E2E33)
        ),

        // 13. Lavender Mist (Light)
        AppThemeDefinition(
            key = "lavender_mist",
            name = "Lavender Mist",
            description = "Soft pearl with wisteria & dusty rose",
            isDark = false,
            colorScheme = lightColorScheme(
                primary = Color(0xFF6D4AFF),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFE5DEFF),
                onPrimaryContainer = Color(0xFF210E69),
                secondary = Color(0xFFC0568A),
                onSecondary = Color(0xFFFFFFFF),
                tertiary = Color(0xFF4F7CAC),
                onTertiary = Color(0xFFFFFFFF),
                background = Color(0xFFF6F4FB),
                onBackground = Color(0xFF1E1A2A),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF1E1A2A),
                surfaceVariant = Color(0xFFECE7F7),
                onSurfaceVariant = Color(0xFF5E5673),
                outline = Color(0xFFCCC3DF),
                error = Color(0xFFC6284F),
                onError = Color(0xFFFFFFFF)
            ),
            success = Color(0xFF1F7A5D),
            warning = Color(0xFFB45309),
            inputBackground = Color(0xFFF0ECF9),
            divider = Color(0xFFDDD6ED)
        ),

        // 14. Graphite Pro
        AppThemeDefinition(
            key = "graphite_pro",
            name = "Graphite Pro",
            description = "Matte slate with steel blue & amber",
            isDark = true,
            colorScheme = darkColorScheme(
                primary = Color(0xFF7CA4D9),
                onPrimary = Color(0xFF0E2542),
                primaryContainer = Color(0xFF243B59),
                onPrimaryContainer = Color(0xFFD6E4F7),
                secondary = Color(0xFFE2A856),
                onSecondary = Color(0xFF3A2504),
                tertiary = Color(0xFF8EA1B3),
                onTertiary = Color(0xFF1A2530),
                background = Color(0xFF17191C),
                onBackground = Color(0xFFE7EAEE),
                surface = Color(0xFF212429),
                onSurface = Color(0xFFE7EAEE),
                surfaceVariant = Color(0xFF2C3037),
                onSurfaceVariant = Color(0xFFA2AAB5),
                outline = Color(0xFF4A505B),
                error = Color(0xFFE86C6C),
                onError = Color(0xFF3E0606)
            ),
            success = Color(0xFF4FC193),
            warning = Color(0xFFE2A856),
            inputBackground = Color(0xFF272B31),
            divider = Color(0xFF363B43)
        ),

        // 15. Coffee Cream (Light)
        AppThemeDefinition(
            key = "coffee_cream",
            name = "Coffee Cream",
            description = "Warm oat with espresso & caramel",
            isDark = false,
            colorScheme = lightColorScheme(
                primary = Color(0xFF6F4E37),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFEDDFD3),
                onPrimaryContainer = Color(0xFF2E1B0E),
                secondary = Color(0xFFB7793E),
                onSecondary = Color(0xFFFFFFFF),
                tertiary = Color(0xFF5D7A6E),
                onTertiary = Color(0xFFFFFFFF),
                background = Color(0xFFF8F4EE),
                onBackground = Color(0xFF241B15),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF241B15),
                surfaceVariant = Color(0xFFEDE5DA),
                onSurfaceVariant = Color(0xFF665548),
                outline = Color(0xFFD0C2B2),
                error = Color(0xFFB33229),
                onError = Color(0xFFFFFFFF)
            ),
            success = Color(0xFF337052),
            warning = Color(0xFFB46019),
            inputBackground = Color(0xFFF1EAE0),
            divider = Color(0xFFDFD4C5)
        ),

        // 16. Aurora Night
        AppThemeDefinition(
            key = "aurora_night",
            name = "Aurora Night",
            description = "Polar night with teal & soft violet",
            isDark = true,
            colorScheme = darkColorScheme(
                primary = Color(0xFF4FE3C1),
                onPrimary = Color(0xFF00382C),
                primaryContainer = Color(0xFF0C5242),
                onPrimaryContainer = Color(0xFFC2FCEB),
                secondary = Color(0xFFA78BFA),
                onSecondary = Color(0xFF251060),
                tertiary = Color(0xFF60A5FA),
                onTertiary = Color(0xFF092A56),
                background = Color(0xFF0B101E),
                onBackground = Color(0xFFE7EEF7),
                surface = Color(0xFF131A2D),
                onSurface = Color(0xFFE7EEF7),
                surfaceVariant = Color(0xFF1D2740),
                onSurfaceVariant = Color(0xFF96A4C2),
                outline = Color(0xFF37476B),
                error = Color(0xFFFF6E87),
                onError = Color(0xFF420615)
            ),
            success = Color(0xFF4FE3C1),
            warning = Color(0xFFFCD34D),
            inputBackground = Color(0xFF182138),
            divider = Color(0xFF253252)
        )
    )

    fun resolve(themeKey: String): AppThemeDefinition {
        val norm = themeKey.trim().lowercase()
        val canonical = when (norm) {
            "purple" -> "midnight_orchid"
            "green" -> "emerald_luxe"
            else -> norm
        }
        return themes.firstOrNull { it.key == canonical } ?: themes.first()
    }
}

val LocalAppTheme = compositionLocalOf<AppThemeDefinition> {
    ThemeRegistry.themes.first()
}

@Composable
fun ForgotTheme(
    themeKey: String = "dark",
    content: @Composable () -> Unit
) {
    val definition = ThemeRegistry.resolve(themeKey)

    CompositionLocalProvider(LocalAppTheme provides definition) {
        MaterialTheme(
            colorScheme = definition.colorScheme,
            typography = Typography
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = definition.colorScheme.background,
                contentColor = definition.colorScheme.onBackground
            ) {
                content()
            }
        }
    }
}
