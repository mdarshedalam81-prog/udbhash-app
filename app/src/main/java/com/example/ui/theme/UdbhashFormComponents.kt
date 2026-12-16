package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun udbhashInputTextStyle(): TextStyle = TextStyle(
    fontFamily = BengaliFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 15.5.sp,
    lineHeight = 22.sp,
    color = UdbhashNavy
)

@Composable
fun udbhashInputColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedTextColor = UdbhashNavy,
    unfocusedTextColor = UdbhashNavy,
    disabledTextColor = UdbhashSlateText,
    focusedBorderColor = UdbhashRoyalBlue,
    unfocusedBorderColor = UdbhashInputBorder,
    disabledBorderColor = UdbhashCardBorder,
    errorBorderColor = UdbhashDangerRed,
    focusedContainerColor = UdbhashPureWhite,
    unfocusedContainerColor = UdbhashPureWhite,
    disabledContainerColor = UdbhashSoftSurface,
    errorContainerColor = UdbhashPureWhite,
    focusedLabelColor = UdbhashRoyalBlue,
    unfocusedLabelColor = UdbhashSlateText,
    cursorColor = UdbhashRoyalBlue,
    focusedLeadingIconColor = UdbhashRoyalBlue,
    unfocusedLeadingIconColor = UdbhashSlateText
)

@Composable
fun UdbhashSubScreenTopBar(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    backButtonTestTag: String? = null
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = UdbhashPureWhite,
        shadowElevation = 1.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 60.dp)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = if (backButtonTestTag != null) Modifier.testTag(backButtonTestTag) else Modifier
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = tr("ফিরে যান", "Back"),
                        tint = UdbhashNavy
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        lineHeight = 26.sp,
                        color = UdbhashNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            fontFamily = BengaliFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = UdbhashSlateText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = UdbhashCardBorder)
        }
    }
}

@Composable
fun UdbhashFormSectionCard(
    title: String,
    icon: ImageVector? = null,
    accentColor: Color = UdbhashRoyalBlue,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = UdbhashPureWhite,
        border = BorderStroke(1.dp, UdbhashCardBorder),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (icon != null) {
                    Surface(
                        modifier = Modifier.size(36.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = accentColor.copy(alpha = 0.12f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Text(
                    text = title,
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.5.sp,
                    lineHeight = 24.sp,
                    color = UdbhashNavy
                )
            }
            HorizontalDivider(thickness = 1.dp, color = UdbhashCardBorder.copy(alpha = 0.7f))
            content()
        }
    }
}

@Composable
fun UdbhashFormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    required: Boolean = false,
    leadingIcon: ImageVector? = null,
    errorText: String? = null,
    helperText: String? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 4,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    fieldTestTag: String? = null
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = buildAnnotatedString {
                append(label)
                if (required) {
                    append(" ")
                    withStyle(SpanStyle(color = UdbhashDangerRed, fontWeight = FontWeight.Bold)) {
                        append("*")
                    }
                }
            },
            fontFamily = BengaliFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.5.sp,
            lineHeight = 20.sp,
            color = UdbhashNavy
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            isError = !errorText.isNullOrBlank(),
            textStyle = udbhashInputTextStyle(),
            placeholder = if (placeholder.isNotBlank()) {
                {
                    Text(
                        text = placeholder,
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.5.sp,
                        color = UdbhashSlateText.copy(alpha = 0.75f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else null,
            leadingIcon = leadingIcon?.let { icon ->
                {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (!errorText.isNullOrBlank()) UdbhashDangerRed else UdbhashAccentInk,
                        modifier = Modifier.size(20.dp)
                    )
                }
            },
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            shape = RoundedCornerShape(12.dp),
            colors = udbhashInputColors(),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .then(if (fieldTestTag != null) Modifier.testTag(fieldTestTag) else Modifier)
        )

        if (!errorText.isNullOrBlank()) {
            Text(
                text = errorText,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp,
                lineHeight = 17.sp,
                color = UdbhashDangerRed,
                modifier = Modifier.padding(start = 4.dp)
            )
        } else if (!helperText.isNullOrBlank()) {
            Text(
                text = helperText,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 12.5.sp,
                lineHeight = 17.sp,
                color = UdbhashSlateText,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}

data class UdbhashDropdownOption<T>(
    val value: T,
    val label: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> UdbhashDropdownField(
    label: String,
    selectedLabel: String,
    options: List<UdbhashDropdownOption<T>>,
    onOptionSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    required: Boolean = false,
    leadingIcon: ImageVector? = null,
    placeholder: String = "",
    errorText: String? = null,
    fieldTestTag: String? = null
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = buildAnnotatedString {
                append(label)
                if (required) {
                    append(" ")
                    withStyle(SpanStyle(color = UdbhashDangerRed, fontWeight = FontWeight.Bold)) {
                        append("*")
                    }
                }
            },
            fontFamily = BengaliFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.5.sp,
            lineHeight = 20.sp,
            color = UdbhashNavy
        )

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = selectedLabel,
                onValueChange = {},
                readOnly = true,
                singleLine = true,
                isError = !errorText.isNullOrBlank(),
                textStyle = udbhashInputTextStyle(),
                placeholder = if (placeholder.isNotBlank()) {
                    {
                        Text(
                            text = placeholder,
                            fontFamily = BengaliFontFamily,
                            fontSize = 14.5.sp,
                            color = UdbhashSlateText.copy(alpha = 0.75f)
                        )
                    }
                } else null,
                leadingIcon = leadingIcon?.let { icon ->
                    {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = UdbhashAccentInk,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                trailingIcon = {
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                        contentDescription = tr("বিকল্প দেখুন", "Show options"),
                        tint = UdbhashSlateText
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = udbhashInputColors(),
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 56.dp)
                    .then(if (fieldTestTag != null) Modifier.testTag(fieldTestTag) else Modifier)
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = UdbhashPureWhite
            ) {
                options.forEach { option ->
                    val isCurrent = option.label == selectedLabel
                    DropdownMenuItem(
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = option.label,
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 15.sp,
                                    color = if (isCurrent) UdbhashRoyalBlue else UdbhashNavy
                                )
                                if (isCurrent) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = UdbhashRoyalBlue,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        onClick = {
                            onOptionSelected(option.value)
                            expanded = false
                        },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    )
                }
            }
        }

        if (!errorText.isNullOrBlank()) {
            Text(
                text = errorText,
                fontFamily = BengaliFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp,
                color = UdbhashDangerRed,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}
