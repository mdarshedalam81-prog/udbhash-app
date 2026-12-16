package com.example.ui.library

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LibraryMember
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.tr

@Composable
fun LibraryMembersScreen(
    viewModel: LibraryViewModel,
    modifier: Modifier = Modifier
) {
    val members by viewModel.members.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UdbhashCanvas)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = tr("লাইব্রেরি সদস্য তালিকা", "Library Members"),
            fontFamily = BengaliFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            color = UdbhashNavy,
            modifier = Modifier.testTag("lib_members_title")
        )

        if (members.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = tr("কোনো সদস্য পাওয়া যায়নি।", "No members found."),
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
                items(members) { member ->
                    MemberCardItem(member = member)
                }
            }
        }
    }
}

@Composable
fun MemberCardItem(member: LibraryMember) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("member_item_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = UdbhashPureWhite),
        border = BorderStroke(1.dp, UdbhashCardBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            val roleLabel = when (member.role.uppercase()) {
                "STUDENT" -> tr("শিক্ষার্থী", "Student")
                "TEACHER" -> tr("শিক্ষক", "Teacher")
                "STAFF" -> tr("স্টাফ", "Staff")
                else -> member.role
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tr(member.nameBn, member.nameEn.ifBlank { member.nameBn }),
                    fontFamily = BengaliFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = UdbhashNavy,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )
                Text(
                    text = "[$roleLabel]",
                    fontFamily = BengaliFontFamily,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = UdbhashAccentInk
                )
            }
            Text(
                text = tr(
                    "আইডি: ${member.memberId} | মোবাইল: ${member.mobile}",
                    "ID: ${member.memberId} | Mobile: ${member.mobile}"
                ),
                fontFamily = BengaliFontFamily,
                fontSize = 13.sp,
                color = UdbhashSlateText
            )
            Text(
                text = tr(
                    "বর্তমানে ইস্যুকৃত বই: ${member.currentlyIssuedCount} / সর্বোচ্চ: ${member.maxAllowedBooks}",
                    "Currently issued: ${member.currentlyIssuedCount} / Max allowed: ${member.maxAllowedBooks}"
                ),
                fontFamily = BengaliFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = UdbhashNavy
            )
        }
    }
}
