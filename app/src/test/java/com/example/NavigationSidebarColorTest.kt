package com.example

import androidx.compose.ui.graphics.Color
import com.example.model.UserRole
import com.example.ui.navigation.SidebarAccentPalette
import com.example.ui.navigation.UdbhashNavigationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationSidebarColorTest {

    private val allowedVibrantColors = setOf(
        SidebarAccentPalette.RoyalBlue,
        SidebarAccentPalette.Indigo,
        SidebarAccentPalette.Teal,
        SidebarAccentPalette.Emerald,
        SidebarAccentPalette.Purple,
        SidebarAccentPalette.Orange,
        SidebarAccentPalette.Rose,
        SidebarAccentPalette.SkyBlue,
        SidebarAccentPalette.Amber
    )

    @Test
    fun allDrawerItemsAcrossAllRolesHaveVibrantDistinctAdjacentColors() {
        UserRole.entries.forEach { role ->
            val roleItems = UdbhashNavigationRegistry.getRoleSpecificDrawerItems(role)
            assertTrue("Expected drawer items for role $role", roleItems.isNotEmpty())

            roleItems.forEach { item ->
                assertTrue(
                    "Item ${item.route} in role $role should use vibrant sidebar accent palette",
                    item.accentColor in allowedVibrantColors
                )
                assertNotEquals(Color.Unspecified, item.accentColor)
                assertTrue(item.route.isNotBlank())
                assertTrue(item.testTag.startsWith("nav_item_"))
            }

            for (i in 0 until roleItems.lastIndex) {
                assertNotEquals(
                    "Adjacent items ${roleItems[i].route} and ${roleItems[i + 1].route} for $role should not share the same color",
                    roleItems[i].accentColor,
                    roleItems[i + 1].accentColor
                )
            }
        }
    }

    @Test
    fun commonDrawerItemsAndLogoutHaveVibrantColorsAndUniqueRoutes() {
        val commonItems = UdbhashNavigationRegistry.getCommonDrawerItems()
        assertEquals(6, commonItems.size)

        commonItems.forEach { item ->
            assertTrue(item.accentColor in allowedVibrantColors)
            assertTrue(item.testTag.startsWith("nav_item_"))
        }

        for (i in 0 until commonItems.lastIndex) {
            assertNotEquals(commonItems[i].accentColor, commonItems[i + 1].accentColor)
        }

        assertEquals(SidebarAccentPalette.Rose, UdbhashNavigationRegistry.LOGOUT.accentColor)

        UserRole.entries.forEach { role ->
            val combined = UdbhashNavigationRegistry.getRoleSpecificDrawerItems(role) + commonItems
            val distinctRoutes = combined.map { it.route }.toSet()
            assertEquals("Duplicate route found for $role", combined.size, distinctRoutes.size)
            assertFalse(distinctRoutes.contains(""))
        }
    }
}
