package com.example.ui.ai

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.model.SchoolAiContext
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.UdbhashNavy
import com.example.ui.theme.UdbhashPureWhite
import com.example.ui.theme.UdbhashRoyalBlue
import com.example.ui.theme.tr

@Composable
fun AiHubMainScreen(
    schoolContext: SchoolAiContext = SchoolAiContext(),
    viewModel: AiHubViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    modifier: Modifier = Modifier
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(schoolContext) {
        viewModel.updateSchoolContext(schoolContext)
    }

    Scaffold(
        modifier = modifier,
        bottomBar = {
            NavigationBar(
                containerColor = UdbhashPureWhite,
                modifier = Modifier.testTag("ai_bottom_nav")
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Rounded.SmartToy, contentDescription = null) },
                    label = { Text(tr("এআই চ্যাটবট", "AI Chatbot"), fontFamily = BengaliFontFamily) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = UdbhashNavy,
                        selectedTextColor = UdbhashNavy,
                        indicatorColor = UdbhashRoyalBlue.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.testTag("ai_tab_doubt")
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Rounded.Quiz, contentDescription = null) },
                    label = { Text(tr("এআই কুইজ", "AI Quiz"), fontFamily = BengaliFontFamily) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = UdbhashNavy,
                        selectedTextColor = UdbhashNavy,
                        indicatorColor = UdbhashRoyalBlue.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.testTag("ai_tab_quiz")
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Rounded.Description, contentDescription = null) },
                    label = { Text(tr("সামারি", "Summary"), fontFamily = BengaliFontFamily) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = UdbhashNavy,
                        selectedTextColor = UdbhashNavy,
                        indicatorColor = UdbhashRoyalBlue.copy(alpha = 0.15f)
                    ),
                    modifier = Modifier.testTag("ai_tab_summary")
                )
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (selectedTab) {
                0 -> AiDoubtSolverScreen(viewModel = viewModel)
                1 -> AiQuizScreen(viewModel = viewModel)
                2 -> AiSummarizerScreen(viewModel = viewModel)
            }
        }
    }
}
