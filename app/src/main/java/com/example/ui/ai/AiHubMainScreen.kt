package com.example.ui.ai

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SchoolAiContext
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashAccentInk
import com.example.ui.theme.UdbhashCanvas
import com.example.ui.theme.UdbhashCardBorder
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashSlateText
import com.example.ui.theme.tr

@Composable
fun AiHubMainScreen(
    schoolContext: SchoolAiContext = SchoolAiContext(),
    viewModel: AiHubViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    BackHandler(enabled = selectedTab != 0) {
        selectedTab = 0
    }

    LaunchedEffect(schoolContext) {
        viewModel.updateSchoolContext(schoolContext)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(UdbhashCanvas)
    ) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = UdbhashPureWhite,
            contentColor = UdbhashAccentInk,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ai_bottom_nav")
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                selectedContentColor = UdbhashAccentInk,
                unselectedContentColor = UdbhashSlateText,
                icon = { Icon(Icons.Rounded.SmartToy, contentDescription = null) },
                text = {
                    Text(
                        text = tr("এআই চ্যাটবট", "AI Chatbot"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier.testTag("ai_tab_doubt")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                selectedContentColor = UdbhashAccentInk,
                unselectedContentColor = UdbhashSlateText,
                icon = { Icon(Icons.Rounded.Quiz, contentDescription = null) },
                text = {
                    Text(
                        text = tr("এআই কুইজ", "AI Quiz"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier.testTag("ai_tab_quiz")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                selectedContentColor = UdbhashAccentInk,
                unselectedContentColor = UdbhashSlateText,
                icon = { Icon(Icons.Rounded.Description, contentDescription = null) },
                text = {
                    Text(
                        text = tr("সামারি", "Summary"),
                        fontFamily = BengaliFontFamily,
                        fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier.testTag("ai_tab_summary")
            )
        }
        HorizontalDivider(color = UdbhashCardBorder)

        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(modifier = Modifier.fillMaxSize().widthIn(max = 760.dp)) {
                when (selectedTab) {
                    0 -> AiDoubtSolverScreen(viewModel = viewModel)
                    1 -> AiQuizScreen(viewModel = viewModel)
                    2 -> AiSummarizerScreen(viewModel = viewModel)
                }
            }
        }
    }
}
