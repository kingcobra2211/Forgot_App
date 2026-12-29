package com.example.ui.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class CategoryItem(
    val name: String,
    val icon: ImageVector,
    val color: Color,
    val descriptionKey: String,
    val subtitle: String = descriptionKey
)

object CategoryRegistry {
    val categories = listOf(
        CategoryItem(
            name = "Notes",
            icon = Icons.AutoMirrored.Filled.StickyNote2,
            color = Color(0xFF00F0FF), // Cyber Blue
            descriptionKey = "Quick capture",
            subtitle = "Quick capture"
        ),
        CategoryItem(
            name = "Credentials",
            icon = Icons.Default.VpnKey,
            color = Color(0xFFFFD600), // Vault Gold
            descriptionKey = "Local credentials",
            subtitle = "Logins & keys"
        ),
        CategoryItem(
            name = "Vehicle",
            icon = Icons.Default.DirectionsCar,
            color = Color(0xFF36FFC4), // Mint Green
            descriptionKey = "Passes & keys",
            subtitle = "Passes & keys"
        ),
        CategoryItem(
            name = "Medicine",
            icon = Icons.Default.Medication,
            color = Color(0xFFFF5353), // Coral Red
            descriptionKey = "Vitals & Rx",
            subtitle = "Vitals & Rx"
        ),
        CategoryItem(
            name = "Money",
            icon = Icons.Default.Payments,
            color = Color(0xFFFF9100), // Amber Orange
            descriptionKey = "Ledger & dues",
            subtitle = "Ledger & cards"
        ),
        CategoryItem(
            name = "Places",
            icon = Icons.Default.LocationOn,
            color = Color(0xFFB388FF), // Violet
            descriptionKey = "Codes & spots",
            subtitle = "Codes & assets"
        ),
        CategoryItem(
            name = "Documents",
            icon = Icons.Default.Badge,
            color = Color(0xFF00E5FF), // Electric Cyan
            descriptionKey = "Saved docs",
            subtitle = "Docs & PDF"
        ),
        CategoryItem(
            name = "People",
            icon = Icons.Default.Person,
            color = Color(0xFFFF4081), // Rose Pink
            descriptionKey = "Key holders",
            subtitle = "Key holders"
        ),
        CategoryItem(
            name = "Wishlist",
            icon = Icons.Default.Favorite,
            color = Color(0xFFFFAB40), // Warm Amber
            descriptionKey = "Vault items",
            subtitle = "Vault items"
        )
    )

    fun getCategoryItem(name: String): CategoryItem {
        val norm = name.lowercase().trim()
        if (norm == "inbox" || norm == "unsorted") {
            return CategoryItem("Inbox", Icons.Default.Inbox, Color(0xFF38BDF8), "Unsorted captures", "Organize later")
        }
        val canonicalName = when (norm) {
            "notes", "note" -> "Notes"
            "credentials", "credential", "password", "passwords" -> "Credentials"
            "vehicle", "parking", "car" -> "Vehicle"
            "medicine", "health", "medicines" -> "Medicine"
            "money", "finance" -> "Money"
            "places", "place", "estate", "location" -> "Places"
            "documents", "document" -> "Documents"
            "people", "person", "contacts", "contact" -> "People"
            "wishlist", "shopping", "gift idea", "gift" -> "Wishlist"
            else -> null
        }
        return categories.firstOrNull { it.name.equals(canonicalName ?: norm, ignoreCase = true) }
            ?: categories.firstOrNull { it.name.equals(name, ignoreCase = true) }
            ?: CategoryItem(name, Icons.AutoMirrored.Filled.StickyNote2, Color(0xFF00F0FF), "Quick capture", "Quick capture")
    }
}
