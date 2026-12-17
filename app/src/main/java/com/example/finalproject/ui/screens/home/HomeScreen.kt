package com.example.finalproject.ui.screens.home

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.finalproject.R
import com.example.finalproject.ui.components.TopicRow
import com.example.finalproject.ui.theme.FinalProjectTheme

@Composable
fun HomeScreen(
    onNewPlanClick: () -> Unit,
    onPlanClick: (planId: Long) -> Unit,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    uiState?.let { state ->
        HomeContent(
            uiState = state,
            onNewPlanClick = onNewPlanClick,
            onPlanClick = onPlanClick
        )
    }
}

@Composable
private fun HomeContent(
    uiState: HomeUiState,
    onNewPlanClick: () -> Unit,
    onPlanClick: (planId: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                text = { Text(text = "New plan") },
                icon = { Icon(painterResource(R.drawable.ic_plus), contentDescription = "New plan") },
                onClick = onNewPlanClick,
                shape = CircleShape
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, top = 24.dp, end = 16.dp, bottom = 88.dp)
        ) {
            item { Greeting() }

            item {
                StreakCard(
                    streakDays = uiState.streakDays,
                    modifier = Modifier.padding(top = 24.dp)
                )
            }

            item {
                SectionHeader(
                    title = "Today",
                    detail = topicCountText(uiState.todayTopics.size),
                    modifier = Modifier.padding(top = 24.dp, bottom = 4.dp)
                )
            }
            if (uiState.todayTopics.isEmpty()) {
                item {
                    EmptyMessage(
                        text = "Nothing scheduled for today.",
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
            items(uiState.todayTopics, key = { "topic-${it.topicId}" }) { topic ->
                TopicRow(
                    name = topic.name,
                    detail = "${topic.subject} · Day ${topic.dayNumber} of ${topic.totalDays}",
                    onClick = { onPlanClick(topic.planId) },
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item {
                SectionHeader(
                    title = "My study plans",
                    modifier = Modifier.padding(top = 24.dp)
                )
            }
            if (uiState.plans.isEmpty()) {
                item {
                    EmptyMessage(
                        text = "No study plans yet. Create one to get started.",
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }
            items(uiState.plans.chunked(2), key = { "plans-${it.first().planId}" }) { rowPlans ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowPlans.forEach { plan ->
                        PlanTile(
                            plan = plan,
                            onClick = { onPlanClick(plan.planId) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowPlans.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun Greeting(modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = "Hi, Pao", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "Ready to study today?",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun StreakCard(streakDays: Int, modifier: Modifier = Modifier) {
    val hasStreak = streakDays > 0
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(MaterialTheme.colorScheme.surface, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(R.drawable.ic_flame), contentDescription = null)
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (hasStreak) "$streakDays-day streak" else "No streak yet",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = if (hasStreak) "Study today to keep it going" else "Practice a topic to start one",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, modifier: Modifier = Modifier, detail: String? = null) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, style = MaterialTheme.typography.titleLarge)
        if (detail != null) {
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmptyMessage(text: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Text(
            text = text,
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PlanTile(plan: PlanSummary, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(onClick = onClick, modifier = modifier) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                painter = painterResource(subjectIcon(plan.subject)),
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = plan.subject,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = daysLeftText(plan.daysLeft),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinearProgressIndicator(
                    progress = { plan.progressPercent / 100f },
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp),
                    trackColor = MaterialTheme.colorScheme.surface,
                    gapSize = 0.dp,
                    drawStopIndicator = {}
                )
                Text(
                    text = "${plan.progressPercent}%",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

@DrawableRes
private fun subjectIcon(subject: String): Int {
    val name = subject.lowercase()
    return when {
        "biology" in name -> R.drawable.ic_biology
        "algebra" in name || "math" in name -> R.drawable.ic_algebra
        "history" in name -> R.drawable.ic_history
        "chemistry" in name -> R.drawable.ic_chemistry
        else -> R.drawable.ic_book
    }
}

private fun topicCountText(count: Int): String = if (count == 1) "1 topic" else "$count topics"

internal fun daysLeftText(daysLeft: Int): String = when {
    daysLeft < 0 -> "Exam finished"
    daysLeft == 0 -> "Exam today"
    daysLeft == 1 -> "1 day left"
    else -> "$daysLeft days left"
}

@Preview(name = "Home with data", showBackground = true, widthDp = 375, heightDp = 812)
@Composable
private fun HomeContentPreview() {
    FinalProjectTheme {
        HomeContent(
            uiState = HomeUiState(
                streakDays = 5,
                todayTopics = listOf(
                    TodayTopic(1, 1, "Cell Structure", "Biology", dayNumber = 3, totalDays = 8),
                    TodayTopic(2, 2, "Linear Equations", "Algebra", dayNumber = 2, totalDays = 5)
                ),
                plans = listOf(
                    PlanSummary(1, "Biology", daysLeft = 6, progressPercent = 65),
                    PlanSummary(2, "Algebra", daysLeft = 12, progressPercent = 30)
                )
            ),
            onNewPlanClick = {},
            onPlanClick = {}
        )
    }
}

@Preview(name = "Home empty", showBackground = true, widthDp = 375, heightDp = 812)
@Composable
private fun HomeContentEmptyPreview() {
    FinalProjectTheme {
        HomeContent(uiState = HomeUiState(), onNewPlanClick = {}, onPlanClick = {})
    }
}
