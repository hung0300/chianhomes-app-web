package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Approval
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.HistoricalFigure
import com.example.data.HistoryChapter
import com.example.data.VietnamHistoryData
import com.example.ui.viewmodel.ChianUiState

private enum class HistorySubTab(
    val icon: ImageVector,
    val labelVi: String,
    val labelEn: String,
    val tag: String,
) {
    TIMELINE(Icons.Filled.AccountBalance, "20 Hồi sử", "Timeline", "history_tab_timeline"),
    FIGURES(Icons.Filled.Groups, "Danh nhân", "Figures", "history_tab_figures"),
    PASSPORT(Icons.Filled.Approval, "Di sản & Hộ chiếu", "Passport", "history_tab_passport"),
    MAP(Icons.Filled.Map, "Bản đồ", "Map", "history_tab_map"),
    QUIZ(Icons.Filled.Quiz, "Trắc nghiệm", "Quiz", "history_tab_quiz"),
}

@Composable
fun HistoryScreen(
    uiState: ChianUiState,
    isDarkMode: Boolean,
    onToggleLanguage: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleHeritageStamp: (String) -> Unit,
) {
    val isEn = uiState.l10n.isEn
    var activeTab by rememberSaveable { mutableStateOf(HistorySubTab.TIMELINE) }
    var selectedChapter by remember { mutableStateOf<HistoryChapter?>(null) }
    var selectedFigure by remember { mutableStateOf<HistoricalFigure?>(null) }

    val chapters = VietnamHistoryData.chapters
    val stampedCount = VietnamHistoryData.sitesAndArtifacts.count { it.id in uiState.heritageStamps }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            AnimatedHeritageHero(
                language = uiState.language,
                isDarkMode = isDarkMode,
                chapterCount = chapters.size,
                figureCount = VietnamHistoryData.figures.size,
                siteCount = VietnamHistoryData.sitesAndArtifacts.size,
                stampedCount = stampedCount,
                onToggleLanguage = onToggleLanguage,
                onToggleTheme = onToggleTheme,
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HistorySubTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Surface(
                        onClick = { activeTab = tab },
                        shape = MaterialTheme.shapes.medium,
                        color = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag(tab.tag),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = null,
                                tint = if (selected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = if (isEn) tab.labelEn else tab.labelVi,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        item {
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "history_tab_switch",
            ) { tab ->
                when (tab) {
                    HistorySubTab.TIMELINE -> TimelineSection(
                        chapters = chapters,
                        isEn = isEn,
                        onSelectChapter = { selectedChapter = it },
                    )
                    HistorySubTab.FIGURES -> FiguresSection(
                        figures = VietnamHistoryData.figures,
                        isEn = isEn,
                        onSelectFigure = { selectedFigure = it },
                    )
                    HistorySubTab.PASSPORT -> HeritagePassportSection(
                        sites = VietnamHistoryData.sitesAndArtifacts,
                        stamps = uiState.heritageStamps,
                        isEn = isEn,
                        onToggleStamp = onToggleHeritageStamp,
                    )
                    HistorySubTab.MAP -> HeritageMapSection(
                        sites = VietnamHistoryData.sitesAndArtifacts,
                        stamps = uiState.heritageStamps,
                        isEn = isEn,
                        onToggleStamp = onToggleHeritageStamp,
                    )
                    HistorySubTab.QUIZ -> QuizSection(
                        questions = VietnamHistoryData.quizQuestions,
                        isEn = isEn,
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    selectedChapter?.let { chapter ->
        val idx = chapters.indexOfFirst { it.id == chapter.id }
        ChapterDetailSheet(
            chapter = chapter,
            isEn = isEn,
            hasPrev = idx > 0,
            hasNext = idx in 0 until chapters.lastIndex,
            onPrevChapter = {
                if (idx > 0) selectedChapter = chapters[idx - 1]
            },
            onNextChapter = {
                if (idx in 0 until chapters.lastIndex) selectedChapter = chapters[idx + 1]
            },
            onDismiss = { selectedChapter = null },
        )
    }

    selectedFigure?.let { figure ->
        FigureDetailSheet(
            figure = figure,
            isEn = isEn,
            onDismiss = { selectedFigure = null },
        )
    }
}
