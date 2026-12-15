package com.example.myapplication.main.age_group.from_5_to_7.singular_plural

import com.example.myapplication.main.age_group.from_6_to_8.grammar_basic.common_ui.lesson.PracticeButtonUpright
import androidx.compose.foundation.layout.Arrangement
import com.example.myapplication.main.common.isPortraitNow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.main.age_group.from_6_to_8.grammar_basic.common_ui.lesson.GrammarExamplesSection
import com.example.myapplication.main.age_group.from_6_to_8.grammar_basic.common_ui.lesson.GrammarExplanationSection
import com.example.myapplication.main.age_group.from_6_to_8.grammar_basic.common_ui.lesson.GrammarLessonHeader
import com.example.myapplication.main.base.nav.RouteNavigation
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.nounLessonImagesDimension
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.LessonNotebookBackdrop


@Composable
fun SingularPluralPage(
    navController: NavController,
    viewModel: SingularPluralWordViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Box(modifier = Modifier.fillMaxSize()) {

        // A page of a school notebook
        LessonNotebookBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {

            // Header
            GrammarLessonHeader(
                title = stringResource(R.string.singular_plural),
                onBackClick = {
                    navController.popBackStack()
                },
                onPracticeClick = {
                    navController.navigate(RouteNavigation.SingularPluralActivities.route)
                },
                themed = true
            )

            val listState = rememberLazyListState()
            val portrait = isPortraitNow()
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(Dimens16),
                contentPadding = PaddingValues(start = Dimens16, end = Dimens16, bottom = Dimens16, top = Dimens8)
            ) {

                // Explanation 0
                item {
                    GrammarExplanationSection(explanationText = uiState.explanationText0, themed = true, tone = 0)
                }

                // Explanation 1
                item { PracticeButtonUpright(themed = true, onClick = { navController.navigate(RouteNavigation.SingularPluralActivities.route) }) }

                item {
                    if (portrait) {
                        // Upright: everything in one column, full width
                        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Dimens16)) {
                            GrammarExplanationSection(explanationText = uiState.explanationText1, themed = true, tone = 1)
                            GrammarExplanationSection(explanationText = uiState.explanationText2, themed = true, tone = 2)
                            GrammarExamplesSection(
                                examples = uiState.examples,
                                cardColor = Color(0xFFFF9D00),
                                size = nounLessonImagesDimension * 1.2f,
                                padding = Dimens8,
                                isSmallText = true,
                                themed = true,
                                onExampleClick = {
                                    viewModel.onExampleTapped(it)
                                }
                            )
                        }
                    } else
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Dimens16),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(0.4f), verticalArrangement = Arrangement.spacedBy(Dimens16)) {
                            GrammarExplanationSection(explanationText = uiState.explanationText1, themed = true, tone = 1)
                            GrammarExplanationSection(explanationText = uiState.explanationText2, themed = true, tone = 2)
                        }

                        GrammarExamplesSection(
                            examples = uiState.examples,
                            cardColor = Color(0xFFFF9D00),
                            size = nounLessonImagesDimension * 1.2f,
                            padding = Dimens8,
                            isSmallText = true,
                            themed = true,
                            onExampleClick = {
                                viewModel.onExampleTapped(it)
                            },
                            modifier = Modifier.weight(0.6f)
                        )
                    }
                }
                item{
                    if (portrait) {
                        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Dimens16)) {
                            GrammarExplanationSection(explanationText = uiState.explanationText3, themed = true, tone = 3)
                            GrammarExplanationSection(explanationText = uiState.explanationText4, themed = true, tone = 4)
                        }
                    } else
                    Row(modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Dimens16)) {
                        GrammarExplanationSection(modifier = Modifier.weight(0.5f),explanationText = uiState.explanationText3, themed = true, tone = 3)
                        GrammarExplanationSection(modifier = Modifier.weight(0.5f),explanationText = uiState.explanationText4, themed = true, tone = 4)
                    }

                }
            }
        }
    }
}