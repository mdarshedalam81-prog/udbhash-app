package com.example.ui.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BookCategory
import com.example.model.BookItem
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashDangerRed
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashSuccessGreen
import com.example.ui.theme.tr
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle

@Composable
fun BookCatalogScreen(
    viewModel: LibraryViewModel,
    modifier: Modifier = Modifier
) {
    val books by viewModel.books.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UdbhashCanvas)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = tr("ডিজিটাল বইয়ের ক্যাটালগ", "Digital Book Catalog"),
            fontFamily = BengaliFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            color = UdbhashNavy,
            modifier = Modifier.testTag("book_catalog_title")
        )

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.setSearchQuery(it) },
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .testTag("book_search_input"),
            textStyle = udbhashInputTextStyle(),
            placeholder = {
                Text(
                    text = tr("বইয়ের নাম, লেখক বা আইএসবিএন দিয়ে খুঁজুন...", "Search by title, author, or ISBN..."),
                    fontFamily = BengaliFontFamily,
                    fontSize = 14.sp,
                    color = UdbhashSlateText.copy(alpha = 0.75f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = UdbhashAccentInk
                )
            },
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            colors = udbhashInputColors()
        )

        // Category Filter Pills
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { viewModel.setSelectedCategory(null) },
                    label = {
                        Text(
                            text = tr("সকল ক্যাটাগরি", "All Categories"),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = UdbhashRoyalBlue,
                        selectedLabelColor = UdbhashOnPrimary,
                        containerColor = UdbhashPureWhite,
                        labelColor = UdbhashNavy
                    ),
                    border = BorderStroke(1.dp, if (selectedCategory == null) UdbhashRoyalBlue else UdbhashCardBorder),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("chip_all_cat")
                )
            }
            items(BookCategory.entries) { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { viewModel.setSelectedCategory(cat) },
                    label = {
                        Text(
                            text = tr(cat.titleBn, cat.titleEn),
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = UdbhashRoyalBlue,
                        selectedLabelColor = UdbhashOnPrimary,
                        containerColor = UdbhashPureWhite,
                        labelColor = UdbhashNavy
                    ),
                    border = BorderStroke(1.dp, if (selectedCategory == cat) UdbhashRoyalBlue else UdbhashCardBorder),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("chip_cat_${cat.code}")
                )
            }
        }

        // Books List
        if (books.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tr("কোনো বই পাওয়া যায়নি।", "No books found."),
                    fontFamily = BengaliFontFamily,
                    fontSize = 14.5.sp,
                    color = UdbhashSlateText
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(books) { book ->
                    BookCardItem(book = book)
                }
            }
        }
    }
}

@Composable
fun BookCardItem(book: BookItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("book_item_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = UdbhashPureWhite),
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Book Icon / Cover Placeholder
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = UdbhashAccentInk.copy(alpha = 0.1f),
                modifier = Modifier.size(60.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Book,
                        contentDescription = null,
                        tint = UdbhashAccentInk,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val authorText = tr(book.authorBn, book.authorEn.ifBlank { book.authorBn })
                Text(
                    text = tr(book.titleBn, book.titleEn.ifBlank { book.titleBn }),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    lineHeight = 22.sp,
                    color = UdbhashNavy
                )
                Text(
                    text = tr(
                        "লেখক: $authorText | প্রকাশনা: ${book.publisher}",
                        "Author: $authorText | Publisher: ${book.publisher}"
                    ),
                    fontFamily = BengaliFontFamily,
                    fontSize = 13.sp,
                    color = UdbhashSlateText
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = UdbhashDangerRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${book.shelfNumber} (${book.location})",
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.5.sp,
                        color = UdbhashNavy
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "ISBN: ${book.isbn}",
                        fontFamily = BengaliFontFamily,
                        fontSize = 12.sp,
                        color = UdbhashAccentInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (book.availableCopies > 0) UdbhashSuccessGreen.copy(alpha = 0.15f) else UdbhashDangerRed.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = if (book.availableCopies > 0) {
                                tr("উপলব্ধ: ${book.availableCopies}/${book.totalCopies}", "Available: ${book.availableCopies}/${book.totalCopies}")
                            } else {
                                tr("স্টক শেষ", "Out of stock")
                            },
                            fontFamily = BengaliFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (book.availableCopies > 0) UdbhashSuccessGreen else UdbhashDangerRed,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
