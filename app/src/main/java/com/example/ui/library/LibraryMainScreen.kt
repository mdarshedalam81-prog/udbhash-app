package com.example.ui.library

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.tr

private data class LibraryTabItem(
    val index: Int,
    val labelBn: String,
    val labelEn: String,
    val icon: ImageVector,
    val testTag: String
)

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
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }

    val tabs = listOf(
        LibraryTabItem(0, "ড্যাশবোর্ড", "Dashboard", Icons.Rounded.Dashboard, "nav_tab_dashboard"),
        LibraryTabItem(1, "ক্যাটালগ", "Catalog", Icons.Rounded.Book, "nav_tab_catalog"),
        LibraryTabItem(2, "ইস্যু/রিটার্ন", "Issue/Return", Icons.Rounded.SwapHoriz, "nav_tab_issue_return"),
        LibraryTabItem(3, "বই স্টক", "Inventory", Icons.Rounded.LibraryBooks, "nav_tab_mgmt"),
        LibraryTabItem(4, "সদস্য", "Members", Icons.Rounded.Groups, "nav_tab_members")
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UdbhashCanvas)
    ) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(UdbhashPureWhite)
                .testTag("lib_bottom_nav"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tabs) { tab ->
                val isSelected = selectedTab == tab.index
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedTab = tab.index },
                    leadingIcon = {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = null
                        )
                    },
                    label = {
                        Text(
                            text = tr(tab.labelBn, tab.labelEn),
                            fontFamily = BengaliFontFamily,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = UdbhashRoyalBlue,
                        selectedLabelColor = UdbhashOnPrimary,
                        selectedLeadingIconColor = UdbhashOnPrimary,
                        containerColor = UdbhashPureWhite,
                        labelColor = UdbhashNavy
                    ),
                    border = BorderStroke(1.dp, if (isSelected) UdbhashRoyalBlue else UdbhashCardBorder),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag(tab.testTag)
                )
            }
        }
        HorizontalDivider(color = UdbhashCardBorder)

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
            ) {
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
}
