package com.example.finalproject.ui.screens.plandetail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.finalproject.R
import com.example.finalproject.ui.components.AppTopBar
import com.example.finalproject.ui.components.TopicRow
import com.example.finalproject.ui.screens.home.daysLeftText
import com.example.finalproject.ui.theme.FinalProjectTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DayFormat = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.US)

@Composable
fun PlanDetailScreen(
    planId: Long,
    onEditPlanClick: (planId: Long) -> Unit,
    onAddQuestionClick: (topicId: Long) -> Unit,
    onEditQuestionClick: (topicId: Long, questionId: Long) -> Unit,
    onStartQuizClick: (topicId: Long) -> Unit,
    onBack: () -> Unit,
    viewModel: PlanDetailViewModel = viewModel(factory = PlanDetailViewModel.factory(planId))
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val plan = uiState

    if (plan == null) {
        LifecycleResumeEffect(Unit) {
            onBack()
            onPauseOrDispose { }
        }
    } else {
        PlanDetailContent(
            uiState = plan,
            onEditPlanClick = { onEditPlanClick(planId) },
            onDeletePlanClick = viewModel::deletePlan,
            onAddQuestionClick = onAddQuestionClick,
            onEditQuestionClick = onEditQuestionClick,
            onStartQuizClick = onStartQuizClick,
            onBack = onBack
        )
    }
}

@Composable
private fun PlanDetailContent(
    uiState: PlanDetailUiState,
    onEditPlanClick: () -> Unit,
    onDeletePlanClick: () -> Unit,
    onAddQuestionClick: (topicId: Long) -> Unit,
    onEditQuestionClick: (topicId: Long, questionId: Long) -> Unit,
    onStartQuizClick: (topicId: Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedTopicId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            AppTopBar(
                title = uiState.subject,
                onBack = onBack,
                actions = { EditPlanButton(onClick = onEditPlanClick) }
            )
        },
        bottomBar = { DeletePlanButton(onClick = { showDeleteDialog = true }) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp)
        ) {
            if (uiState.examDate != null) {
                item {
                    SummaryCard(
                        examDate = uiState.examDate,
                        daysLeft = uiState.daysLeft,
                        doneTopics = uiState.doneTopics,
                        totalTopics = uiState.totalTopics,
                        progressPercent = uiState.progressPercent
                    )
                }
            }

            item {
                Text(
                    text = "Study plan",
                    modifier = Modifier.padding(top = 18.dp),
                    style = MaterialTheme.typography.titleLarge
                )
            }

            uiState.days.forEach { day ->
                item(key = "day-${day.date}") {
                    Text(
                        text = dayText(day),
                        modifier = Modifier.padding(top = 12.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(day.topics, key = { "topic-${it.topicId}" }) { topic ->
                    StudyTopicRow(
                        topic = topic,
                        isExpanded = topic.topicId == expandedTopicId,
                        onClick = {
                            expandedTopicId =
                                if (expandedTopicId == topic.topicId) null else topic.topicId
                        },
                        onAddQuestionClick = { onAddQuestionClick(topic.topicId) },
                        onEditQuestionClick = { questionId ->
                            onEditQuestionClick(topic.topicId, questionId)
                        },
                        onStartQuizClick = { onStartQuizClick(topic.topicId) },
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        DeletePlanDialog(
            subject = uiState.subject,
            onConfirm = {
                showDeleteDialog = false
                onDeletePlanClick()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

@Composable
private fun EditPlanButton(onClick: () -> Unit) {
    FilledIconButton(
        onClick = onClick,
        modifier = Modifier.padding(end = 8.dp),
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Icon(painterResource(R.drawable.ic_edit), contentDescription = "Edit plan")
    }
}

@Composable
private fun SummaryCard(
    examDate: Long,
    daysLeft: Int,
    doneTopics: Int,
    totalTopics: Int,
    progressPercent: Int
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Exam on ${dateText(examDate)}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = daysLeftText(daysLeft),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(text = "$progressPercent%", style = MaterialTheme.typography.titleLarge)
            }
            LinearProgressIndicator(
                progress = { progressPercent / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                trackColor = MaterialTheme.colorScheme.surface,
                gapSize = 0.dp,
                drawStopIndicator = {}
            )
            Text(
                text = "$doneTopics of $totalTopics topics done",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StudyTopicRow(
    topic: StudyTopic,
    isExpanded: Boolean,
    onClick: () -> Unit,
    onAddQuestionClick: () -> Unit,
    onEditQuestionClick: (questionId: Long) -> Unit,
    onStartQuizClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopicRow(
        name = topic.name,
        detail = topicDetailText(topic),
        onClick = onClick,
        modifier = modifier,
        onPlayClick = onStartQuizClick,
        playEnabled = topic.questions.isNotEmpty(),
        expandedContent = {
            if (isExpanded) {
                QuestionList(
                    questions = topic.questions,
                    onAddQuestionClick = onAddQuestionClick,
                    onEditQuestionClick = onEditQuestionClick
                )
            }
        }
    )
}

@Composable
private fun QuestionList(
    questions: List<TopicQuestion>,
    onAddQuestionClick: () -> Unit,
    onEditQuestionClick: (questionId: Long) -> Unit
) {
    Column(
        modifier = Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        questions.forEach { question ->
            Surface(
                onClick = { onEditQuestionClick(question.questionId) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = question.text,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        TextButton(onClick = onAddQuestionClick, modifier = Modifier.fillMaxWidth()) {
            Icon(painterResource(R.drawable.ic_plus), contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Add question")
        }
    }
}

@Composable
private fun DeletePlanButton(onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .navigationBarsPadding()
            .padding(16.dp)
            .fillMaxWidth()
            .height(48.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Icon(painterResource(R.drawable.ic_trash), contentDescription = null)
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = "Delete plan")
    }
}

@Composable
private fun DeletePlanDialog(subject: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(text = "Delete plan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = "Keep plan") }
        },
        title = { Text(text = "Delete $subject?") },
        text = { Text(text = "Its topics, notes and questions will be deleted too. You can't undo this.") },
        containerColor = MaterialTheme.colorScheme.surface
    )
}

private fun dateText(date: Long): String = LocalDate.ofEpochDay(date).format(DayFormat)

private fun dayText(day: StudyDay): String =
    if (day.isToday) "Today · ${dateText(day.date)}" else dateText(day.date)

private fun topicDetailText(topic: StudyTopic): String {
    val questions = when (val count = topic.questions.size) {
        0 -> "No questions yet"
        1 -> "1 question"
        else -> "$count questions"
    }
    return if (topic.hasNotes) "$questions · Notes added" else questions
}

@Preview(name = "Plan detail", showBackground = true, widthDp = 375, heightDp = 812)
@Composable
private fun PlanDetailContentPreview() {
    val monday = LocalDate.of(2026, 11, 23).toEpochDay()
    FinalProjectTheme {
        PlanDetailContent(
            uiState = PlanDetailUiState(
                subject = "Biology",
                examDate = monday + 6,
                daysLeft = 6,
                doneTopics = 5,
                totalTopics = 8,
                days = listOf(
                    StudyDay(
                        date = monday,
                        isToday = true,
                        topics = listOf(
                            StudyTopic(
                                topicId = 1,
                                name = "Cell Structure",
                                hasNotes = true,
                                questions = listOf(
                                    TopicQuestion(1, "Which organelle produces most of the cell's energy (ATP)?"),
                                    TopicQuestion(2, "What is the function of ribosomes?")
                                )
                            )
                        )
                    ),
                    StudyDay(
                        date = monday + 1,
                        isToday = false,
                        topics = listOf(
                            StudyTopic(
                                topicId = 2,
                                name = "Genetics",
                                hasNotes = true,
                                questions = listOf(TopicQuestion(3, "What is a gene?"))
                            )
                        )
                    ),
                    StudyDay(
                        date = monday + 2,
                        isToday = false,
                        topics = listOf(
                            StudyTopic(
                                topicId = 3,
                                name = "Evolution",
                                hasNotes = false,
                                questions = emptyList()
                            )
                        )
                    )
                )
            ),
            onEditPlanClick = {},
            onDeletePlanClick = {},
            onAddQuestionClick = {},
            onEditQuestionClick = { _, _ -> },
            onStartQuizClick = {},
            onBack = {}
        )
    }
}
