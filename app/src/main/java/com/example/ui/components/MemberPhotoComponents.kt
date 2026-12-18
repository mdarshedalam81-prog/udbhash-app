package com.example.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashActionDanger
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashOnPrimary
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.UdbhashWhiteText
import com.example.ui.theme.tr

private fun decodeMemberDataImage(dataUrl: String): ImageBitmap? {
    if (!dataUrl.startsWith("data:image/", ignoreCase = true)) return null
    val marker = ";base64,"
    val idx = dataUrl.indexOf(marker, ignoreCase = true)
    if (idx < 0) return null
    val encoded = dataUrl.substring(idx + marker.length)
    return runCatching {
        val bytes = Base64.decode(encoded, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    }.getOrNull()
}

@Composable
fun MemberAvatarImage(
    photoSource: String?,
    fallbackIcon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp,
    accentColor: Color = UdbhashAccentInk,
    borderWidth: Dp = 1.5.dp,
    onClick: (() -> Unit)? = null
) {
    val trimmed = photoSource?.trim().orEmpty()
    val embeddedBitmap = remember(trimmed) { decodeMemberDataImage(trimmed) }
    var networkLoadFailed by remember(trimmed) { mutableStateOf(false) }

    val baseModifier = modifier
        .size(size)
        .clip(CircleShape)
        .let { m -> if (onClick != null) m.clickable(onClick = onClick) else m }

    Surface(
        modifier = baseModifier,
        shape = CircleShape,
        color = accentColor.copy(alpha = 0.14f),
        border = BorderStroke(borderWidth, accentColor.copy(alpha = 0.35f))
    ) {
        when {
            embeddedBitmap != null -> {
                Image(
                    bitmap = embeddedBitmap,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            trimmed.startsWith("https://", ignoreCase = true) && !networkLoadFailed -> {
                AsyncImage(
                    model = trimmed,
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    onError = { networkLoadFailed = true },
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(
                        imageVector = fallbackIcon,
                        contentDescription = contentDescription,
                        tint = accentColor,
                        modifier = Modifier.size(size * 0.52f)
                    )
                }
            }
        }
    }
}

/**
 * Compact inline photo Add / Edit / Delete buttons shown right next to a member's name
 * in directory cards while preserving 48.dp minimum touch targets.
 */
@Composable
fun MemberInlinePhotoActionRow(
    hasPhoto: Boolean,
    onAddOrEditPhoto: () -> Unit,
    onDeletePhoto: () -> Unit,
    tagPrefix: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        if (!hasPhoto) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = UdbhashRoyalBlue.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, UdbhashRoyalBlue.copy(alpha = 0.30f)),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .clickable(onClick = onAddOrEditPhoto)
                    .testTag("${tagPrefix}_add_photo_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddAPhoto,
                        contentDescription = tr("গ্যালারি থেকে ছবি যুক্ত করুন", "Add photo from gallery"),
                        tint = UdbhashRoyalBlue,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = tr("ছবি এড", "Add Photo"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                        color = UdbhashRoyalBlue
                    )
                }
            }
        } else {
            IconButton(
                onClick = onAddOrEditPhoto,
                modifier = Modifier.testTag("${tagPrefix}_edit_photo_btn")
            ) {
                Surface(
                    shape = CircleShape,
                    color = UdbhashRoyalBlue.copy(alpha = 0.12f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = tr("গ্যালারি থেকে ছবি পরিবর্তন করুন", "Change photo from gallery"),
                            tint = UdbhashRoyalBlue,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
            IconButton(
                onClick = onDeletePhoto,
                modifier = Modifier.testTag("${tagPrefix}_delete_photo_btn")
            ) {
                Surface(
                    shape = CircleShape,
                    color = UdbhashActionDanger.copy(alpha = 0.12f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = tr("ছবি মুছে ফেলুন", "Delete photo"),
                            tint = UdbhashActionDanger,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Reusable photo picker card for Add/Edit Member forms and dialogs (Teachers, Staff, SMC).
 */
@Composable
fun MemberPhotoPickerFormCard(
    photoSource: String?,
    fallbackIcon: ImageVector,
    labelBn: String,
    labelEn: String,
    onGalleryPhotoPicked: (android.net.Uri) -> Unit,
    onClearPhoto: () -> Unit,
    tagPrefix: String,
    modifier: Modifier = Modifier
) {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            onGalleryPhotoPicked(uri)
        }
    }
    val hasPhoto = !photoSource.isNullOrBlank()

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            MemberAvatarImage(
                photoSource = photoSource,
                fallbackIcon = fallbackIcon,
                contentDescription = tr(labelBn, labelEn),
                size = 64.dp,
                onClick = {
                    picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = tr(labelBn, labelEn),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = UdbhashNavy
                )
                Text(
                    text = tr(
                        "ফোন গ্যালারি থেকে ছবি এড, পরিবর্তন বা ডিলেট করুন",
                        "Add, edit, or delete photo from phone gallery"
                    ),
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.sp,
                    color = UdbhashSlateText
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = UdbhashRoyalBlue,
                            contentColor = UdbhashOnPrimary
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("${tagPrefix}_gallery_btn")
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (hasPhoto) tr("ছবি পরিবর্তন", "Change") else tr("গ্যালারি থেকে ছবি", "Pick Photo"),
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp
                        )
                    }
                    if (hasPhoto) {
                        OutlinedButton(
                            onClick = onClearPhoto,
                            border = BorderStroke(1.dp, UdbhashActionDanger),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = UdbhashActionDanger),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("${tagPrefix}_clear_btn")
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = tr("ডিলেট", "Delete"),
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RemoveMemberPhotoConfirmDialog(
    memberName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = UdbhashPureWhite,
        title = {
            Text(
                text = tr("প্রোফাইল ছবি মুছবেন?", "Delete Profile Photo?"),
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Bold,
                color = UdbhashNavy
            )
        },
        text = {
            Text(
                text = tr(
                    "আপনি কি নিশ্চিতভাবে $memberName-এর ছবিটি মুছে ফেলতে চান?",
                    "Are you sure you want to delete $memberName's photo?"
                ),
                fontFamily = BengaliFontFamily,
                color = UdbhashSlateText
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = UdbhashActionDanger,
                    contentColor = UdbhashWhiteText
                )
            ) {
                Text(tr("মুছে ফেলুন", "Delete"), fontFamily = BengaliFontFamily)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr("বাতিল", "Cancel"), fontFamily = BengaliFontFamily, color = UdbhashSlateText)
            }
        }
    )
}
