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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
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
import com.example.ui.theme.tr
import com.example.ui.theme.trStatic
import com.example.ui.theme.udbhashInputColors
import com.example.ui.theme.udbhashInputTextStyle

@Composable
fun BookManagementScreen(
    viewModel: LibraryViewModel,
    modifier: Modifier = Modifier
) {
    val books by viewModel.books.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(UdbhashCanvas)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = tr("বই ব্যবস্থাপনা", "Book Inventory"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        lineHeight = 28.sp,
                        color = UdbhashNavy,
                        modifier = Modifier.testTag("book_mgmt_title")
                    )
                    Text(
                        text = tr("লাইব্রেরির বই যোগ, সম্পাদনা ও স্টক পরিচালনা করুন", "Add, edit & manage library book stocks"),
                        fontFamily = BengaliFontFamily,
                        fontSize = 13.sp,
                        color = UdbhashSlateText
                    )
                }
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = UdbhashRoyalBlue,
                        contentColor = UdbhashOnPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_add_new_book")
                ) {
                    Icon(imageVector = Icons.Rounded.Add, contentDescription = null, tint = UdbhashOnPrimary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tr("নতুন বই যুক্ত করুন", "Add New Book"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = UdbhashOnPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (books.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = tr("কোনো বই পাওয়া যায়নি।", "No books found."),
                        fontFamily = BengaliFontFamily,
                        fontSize = 14.5.sp,
                        color = UdbhashSlateText
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(books) { book ->
                        BookManagementCardItem(
                            book = book,
                            onDelete = { viewModel.deleteBook(book.id) }
                        )
                    }
                }
            }
        }

        if (showAddDialog) {
            AddEditBookDialog(
                viewModel = viewModel,
                onDismiss = { showAddDialog = false }
            )
        }
    }
}

@Composable
fun BookManagementCardItem(
    book: BookItem,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("book_mgmt_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = UdbhashPureWhite),
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f).padding(end = 8.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                val authorText = tr(book.authorBn, book.authorEn.ifBlank { book.authorBn })
                Text(
                    text = tr(book.titleBn, book.titleEn.ifBlank { book.titleBn }),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = UdbhashNavy
                )
                Text(
                    text = tr(
                        "লেখক: $authorText | প্রকাশক: ${book.publisher}",
                        "Author: $authorText | Publisher: ${book.publisher}"
                    ),
                    fontFamily = BengaliFontFamily,
                    fontSize = 13.sp,
                    color = UdbhashSlateText
                )
                Text(
                    text = tr(
                        "কপি সংখ্যা: ${book.availableCopies}/${book.totalCopies} | শেলফ: ${book.shelfNumber}",
                        "Copies: ${book.availableCopies}/${book.totalCopies} | Shelf: ${book.shelfNumber}"
                    ),
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = UdbhashNavy
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("btn_delete_book")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = tr("বই মুছুন", "Delete book"),
                    tint = UdbhashDangerRed
                )
            }
        }
    }
}

@Composable
fun AddEditBookDialog(
    viewModel: LibraryViewModel,
    onDismiss: () -> Unit
) {
    var titleBn by remember { mutableStateOf("") }
    var authorBn by remember { mutableStateOf("") }
    var publisher by remember { mutableStateOf("") }
    var isbn by remember { mutableStateOf("") }
    var totalCopiesStr by remember { mutableStateOf("5") }
    var shelfNumber by remember { mutableStateOf("Shelf-A1") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = UdbhashPureWhite,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("add_book_dialog")
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = tr("নতুন বই যুক্ত করুন", "Add New Book"),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = UdbhashNavy
                )

                OutlinedTextField(
                    value = titleBn,
                    onValueChange = { titleBn = it },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    label = { Text(text = tr("বইয়ের নাম", "Book Title"), fontFamily = BengaliFontFamily, fontSize = 13.5.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .testTag("input_book_title")
                )

                OutlinedTextField(
                    value = authorBn,
                    onValueChange = { authorBn = it },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    label = { Text(text = tr("লেখকের নাম", "Author Name"), fontFamily = BengaliFontFamily, fontSize = 13.5.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                        .testTag("input_book_author")
                )

                OutlinedTextField(
                    value = publisher,
                    onValueChange = { publisher = it },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    label = { Text(text = tr("প্রকাশনা", "Publisher"), fontFamily = BengaliFontFamily, fontSize = 13.5.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                )

                OutlinedTextField(
                    value = isbn,
                    onValueChange = { isbn = it },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    label = { Text(text = tr("আইএসবিএন নম্বর", "ISBN Number"), fontFamily = BengaliFontFamily, fontSize = 13.5.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                )

                OutlinedTextField(
                    value = totalCopiesStr,
                    onValueChange = { totalCopiesStr = it },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    label = { Text(text = tr("মোট কপি সংখ্যা", "Total Copies"), fontFamily = BengaliFontFamily, fontSize = 13.5.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                )

                OutlinedTextField(
                    value = shelfNumber,
                    onValueChange = { shelfNumber = it },
                    singleLine = true,
                    textStyle = udbhashInputTextStyle(),
                    colors = udbhashInputColors(),
                    shape = RoundedCornerShape(12.dp),
                    label = { Text(text = tr("শেলফ নম্বর", "Shelf Number"), fontFamily = BengaliFontFamily, fontSize = 13.5.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 56.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, UdbhashCardBorder),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = tr("বাতিল", "Cancel"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp,
                            color = UdbhashNavy
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val copies = totalCopiesStr.toIntOrNull() ?: 5
                            val book = BookItem(
                                titleBn = titleBn.ifBlank { trStatic("নতুন বই", "New Book") },
                                titleEn = titleBn.ifBlank { "New Book" },
                                authorBn = authorBn.ifBlank { trStatic("অজ্ঞাত", "Unknown") },
                                authorEn = authorBn.ifBlank { "Unknown" },
                                publisher = publisher.ifBlank { trStatic("উদ্ভাস", "Udbhash") },
                                isbn = isbn.ifBlank { "978-984-00-0000-0" },
                                category = BookCategory.TEXTBOOK,
                                totalCopies = copies,
                                availableCopies = copies,
                                shelfNumber = shelfNumber
                            )
                            viewModel.saveBook(book) { success ->
                                if (success) onDismiss()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = UdbhashRoyalBlue,
                            contentColor = UdbhashOnPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_save_book")
                    ) {
                        Text(
                            text = tr("সংরক্ষণ করুন", "Save Book"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp,
                            color = UdbhashOnPrimary
                        )
                    }
                }
            }
        }
    }
}
