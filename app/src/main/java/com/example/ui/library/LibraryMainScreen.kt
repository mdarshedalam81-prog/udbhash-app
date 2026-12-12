package com.example.ui.library

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.tr

@Composable
fun LibraryMainScreen(
    schoolCode: String = "UDB-001",
    viewModel: LibraryViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        key = "library_${schoolCode.ifBlank { "UDB-001" }}",
        factory = LibraryViewModel.Factory.forContext(
            context = androidx.compose.ui.platform.LocalContext.current,
            schoolCode = schoolCode
        )
    ),
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        modifier = modifier,
        containerColor = UdbhashCanvas,
        bottomBar = {
            NavigationBar(
                containerColor = UdbhashPureWhite,
                modifier = Modifier.testTag("lib_bottom_nav")
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.Dashboard, contentDescription = null) },
                    label = { Text(tr("ড্যাশবোর্ড", "Dashboard"), fontFamily = BengaliFontFamily) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = UdbhashRoyalBlue,
                        selectedTextColor = UdbhashRoyalBlue,
                        indicatorColor = UdbhashRoyalBlue.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.testTag("nav_tab_dashboard")
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Rounded.Book, contentDescription = null) },
                    label = { Text(tr("ক্যাটালগ", "Catalog"), fontFamily = BengaliFontFamily) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = UdbhashNavy,
                        selectedTextColor = UdbhashNavy,
                        indicatorColor = UdbhashRoyalBlue.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.testTag("nav_tab_catalog")
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Rounded.SwapHoriz, contentDescription = null) },
                    label = { Text(tr("ইস্যু/রিটার্ন", "Issue/Return"), fontFamily = BengaliFontFamily) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = UdbhashNavy,
                        selectedTextColor = UdbhashNavy,
                        indicatorColor = UdbhashRoyalBlue.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.testTag("nav_tab_issue_return")
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Rounded.LibraryBooks, contentDescription = null) },
                    label = { Text(tr("বই স্টক", "Inventory"), fontFamily = BengaliFontFamily) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = UdbhashNavy,
                        selectedTextColor = UdbhashNavy,
                        indicatorColor = UdbhashRoyalBlue.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.testTag("nav_tab_mgmt")
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Rounded.Groups, contentDescription = null) },
                    label = { Text(tr("সদস্য", "Members"), fontFamily = BengaliFontFamily) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = UdbhashNavy,
                        selectedTextColor = UdbhashNavy,
                        indicatorColor = UdbhashRoyalBlue.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.testTag("nav_tab_members")
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (selectedTab) {
                0 -> LibraryDashboardScreen(viewModel = viewModel)
                1 -> BookCatalogScreen(viewModel = viewModel)
                2 -> BookIssueReturnScreen(viewModel = viewModel)
                3 -> BookManagementScreen(viewModel = viewModel)
                4 -> LibraryMembersScreen(viewModel = viewModel)
            }
        }
    }
}
