package com.example.finalproject.ui.screens.planform

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.finalproject.R
import com.example.finalproject.ui.components.AppTopBar
import com.example.finalproject.ui.theme.FinalProjectTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private const val MILLIS_PER_DAY = 86_400_000L
private val TopicShape = RoundedCornerShape(10.dp)
private val ExamDateFormat = DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.US)

@Composable
fun PlanFormScreen(
    planId: Long?,
    onSaved: () -> Unit,
    onBack: () -> Unit,
    viewModel: PlanFormViewModel = viewModel(factory = PlanFormViewModel.factory(planId))
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) onSaved()
    }

    PlanFormContent(
        uiState = uiState,
        onSubjectChange = viewModel::onSubjectChange,
        onExamDateChange = viewModel::onExamDateChange,
        onNewTopicChange = viewModel::onNewTopicChange,
        onAddTopic = viewModel::onAddTopic,
        onRemoveTopic = viewModel::onRemoveTopic,
        onSaveClick = viewModel::save,
        onBack = onBack
    )
}

@Composable
private fun PlanFormContent(
    uiState: PlanFormUiState,
    onSubjectChange: (String) -> Unit,
    onExamDateChange: (Long) -> Unit,
    onNewTopicChange: (String) -> Unit,
    onAddTopic: () -> Unit,
    onRemoveTopic: (index: Int) -> Unit,
    onSaveClick: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            AppTopBar(title = if (uiState.isEditing) "Edit plan" else "New plan", onBack = onBack)
        },
        bottomBar = {
            Button(
                onClick = onSaveClick,
                modifier = Modifier
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(16.dp)
                    .fillMaxWidth()
                    .height(52.dp),
                enabled = uiState.canSave
            ) {
                Text(text = if (uiState.isEditing) "Save changes" else "Create plan")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            SubjectField(
                subject = uiState.subject,
                error = uiState.subjectError,
                onSubjectChange = onSubjectChange
            )

            ExamDateField(
                examDate = uiState.examDate,
                error = uiState.examDateError,
                onClick = { showDatePicker = true }
            )

            TopicsField(
                topics = uiState.topics,
                newTopic = uiState.newTopic,
                error = uiState.topicsError,
                onNewTopicChange = onNewTopicChange,
                onAddTopic = onAddTopic,
                onRemoveTopic = onRemoveTopic
            )

            if (uiState.daysUntilExam != null) {
                SchedulePreview(
                    daysUntilExam = uiState.daysUntilExam,
                    topicCount = uiState.topics.size
                )
            }
        }
    }

    if (showDatePicker) {
        ExamDatePicker(
            examDate = uiState.examDate,
            onDateSelected = { examDate ->
                onExamDateChange(examDate)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }
}

@Composable
private fun SubjectField(subject: String, error: String?, onSubjectChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FieldLabel(text = "Subject")
        FormTextField(
            value = subject,
            onValueChange = onSubjectChange,
            placeholder = "e.g. Biology",
            isError = error != null
        )
        if (error != null) FieldError(text = error)
    }
}

@Composable
private fun ExamDateField(examDate: Long?, error: String?, onClick: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FieldLabel(text = "Exam date")
        Surface(
            onClick = onClick,
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerHighest
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (examDate == null) "Choose a date" else examDateText(examDate),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (examDate == null) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
                Icon(painterResource(R.drawable.ic_calendar), contentDescription = null)
            }
        }
        if (error != null) {
            FieldError(text = error)
        } else {
            Text(
                text = "Must be a future date",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TopicsField(
    topics: List<String>,
    newTopic: String,
    error: String?,
    onNewTopicChange: (String) -> Unit,
    onAddTopic: () -> Unit,
    onRemoveTopic: (index: Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FieldLabel(text = "Topics")
            Text(
                text = if (topics.size == 1) "1 topic" else "${topics.size} topics",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        topics.forEachIndexed { index, topic ->
            TopicChip(name = topic, onRemove = { onRemoveTopic(index) })
        }
        AddTopic(
            name = newTopic,
            isError = error != null && newTopic.isNotBlank(),
            onNameChange = onNewTopicChange,
            onAddTopic = onAddTopic
        )
        if (error != null) FieldError(text = error)
    }
}

@Composable
private fun TopicChip(name: String, onRemove: () -> Unit) {
    Surface(shape = TopicShape, color = MaterialTheme.colorScheme.surfaceContainerHighest) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = name,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            IconButton(onClick = onRemove) {
                Icon(painterResource(R.drawable.ic_close), contentDescription = "Remove $name")
            }
        }
    }
}

@Composable
private fun AddTopic(
    name: String,
    isError: Boolean,
    onNameChange: (String) -> Unit,
    onAddTopic: () -> Unit
) {
    var isAdding by rememberSaveable { mutableStateOf(false) }

    if (isAdding) {
        val focusRequester = remember { FocusRequester() }
        val submit = { if (name.isBlank()) isAdding = false else onAddTopic() }
        FormTextField(
            value = name,
            onValueChange = onNameChange,
            placeholder = "Topic name",
            modifier = Modifier.focusRequester(focusRequester),
            isError = isError,
            keyboardActions = KeyboardActions(onDone = { submit() }),
            trailingIcon = {
                TextButton(onClick = submit) {
                    Text(text = if (name.isBlank()) "Close" else "Add")
                }
            }
        )
        LaunchedEffect(Unit) { focusRequester.requestFocus() }
    } else {
        AddTopicButton(onClick = { isAdding = true })
    }
}

@Composable
private fun AddTopicButton(onClick: () -> Unit) {
    val borderColor = MaterialTheme.colorScheme.outlineVariant
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(TopicShape)
            .clickable(role = Role.Button, onClick = onClick)
            .drawBehind {
                val dash = 4.dp.toPx()
                drawRoundRect(
                    color = borderColor,
                    cornerRadius = CornerRadius(10.dp.toPx()),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash))
                    )
                )
            },
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(painterResource(R.drawable.ic_plus), contentDescription = null)
        FieldLabel(text = "Add topic")
    }
}

@Composable
private fun SchedulePreview(daysUntilExam: Int, topicCount: Int) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(MaterialTheme.colorScheme.surface, TopicShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(painterResource(R.drawable.ic_calendar), contentDescription = null)
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = if (daysUntilExam == 1) "1 day until your exam" else "$daysUntilExam days until your exam",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = studyPaceText(daysUntilExam, topicCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(text = text, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
}

@Composable
private fun FieldError(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error
    )
}

@Composable
private fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(text = placeholder) },
        trailingIcon = trailingIcon,
        isError = isError,
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Sentences,
            imeAction = ImeAction.Done
        ),
        keyboardActions = keyboardActions,
        shape = MaterialTheme.shapes.medium,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            errorContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            errorIndicatorColor = Color.Transparent
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExamDatePicker(
    examDate: Long?,
    onDateSelected: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val futureDates = remember {
        val today = LocalDate.now()
        object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                utcTimeMillis / MILLIS_PER_DAY > today.toEpochDay()

            override fun isSelectableYear(year: Int): Boolean = year >= today.year
        }
    }
    val state = rememberDatePickerState(
        initialSelectedDateMillis = examDate?.let { it * MILLIS_PER_DAY },
        selectableDates = futureDates
    )
    val colors = DatePickerDefaults.colors(containerColor = MaterialTheme.colorScheme.surface)

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { state.selectedDateMillis?.let { onDateSelected(it / MILLIS_PER_DAY) } },
                enabled = state.selectedDateMillis != null
            ) {
                Text(text = "Set date")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(text = "Cancel") }
        },
        colors = colors
    ) {
        DatePicker(state = state, colors = colors)
    }
}

private fun examDateText(examDate: Long): String =
    LocalDate.ofEpochDay(examDate).format(ExamDateFormat)

private fun studyPaceText(days: Int, topicCount: Int): String {
    if (topicCount == 0) return "Add topics to see your pace"
    if (topicCount > days) {
        val topicsPerDay = (topicCount + days - 1) / days
        return "About $topicsPerDay topics every day"
    }
    val daysPerTopic = days / topicCount
    return if (daysPerTopic == 1) "About 1 topic every day" else "About 1 topic every $daysPerTopic days"
}

@Preview(name = "New plan with data", showBackground = true, widthDp = 375, heightDp = 812)
@Composable
private fun PlanFormContentPreview() {
    PlanFormPreview(
        uiState = PlanFormUiState(
            subject = "Biology",
            examDate = LocalDate.of(2026, 12, 4).toEpochDay(),
            daysUntilExam = 11,
            topics = listOf("Cell Structure", "Genetics", "Evolution")
        )
    )
}

@Preview(name = "New plan empty", showBackground = true, widthDp = 375, heightDp = 812)
@Composable
private fun PlanFormEmptyPreview() {
    PlanFormPreview(uiState = PlanFormUiState())
}

@Preview(name = "New plan with errors", showBackground = true, widthDp = 375, heightDp = 812)
@Composable
private fun PlanFormErrorsPreview() {
    PlanFormPreview(
        uiState = PlanFormUiState(
            subjectError = "Enter a subject",
            examDateError = "Choose a future date",
            topicsError = "Add at least one topic"
        )
    )
}

@Composable
private fun PlanFormPreview(uiState: PlanFormUiState) {
    FinalProjectTheme {
        PlanFormContent(
            uiState = uiState,
            onSubjectChange = {},
            onExamDateChange = {},
            onNewTopicChange = {},
            onAddTopic = {},
            onRemoveTopic = {},
            onSaveClick = {},
            onBack = {}
        )
    }
}
