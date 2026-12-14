
package com.selfmaxxing.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.selfmaxxing.app.data.local.AppDatabase
import com.selfmaxxing.app.data.local.TaskEntity
import com.selfmaxxing.app.data.local.TaskRepository
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Background = Color(0xFF0B1016)
private val SurfaceColor = Color(0xFF141C26)
private val SurfaceLight = Color(0xFF1B2632)
private val Mint = Color(0xFF86E4B5)
private val Blue = Color(0xFF82B8F5)
private val PrimaryText = Color(0xFFF2F5F8)
private val SecondaryText = Color(0xFF91A0AE)

private val AppColors = darkColorScheme(
    primary = Mint,
    onPrimary = Color(0xFF092016),
    secondary = Blue,
    background = Background,
    onBackground = PrimaryText,
    surface = SurfaceColor,
    onSurface = PrimaryText,
    surfaceVariant = SurfaceLight,
    onSurfaceVariant = SecondaryText
)

class MainActivity : ComponentActivity() {

    private val taskRepository: TaskRepository by lazy {
        val database = AppDatabase.getDatabase(applicationContext)
        TaskRepository(database.taskDao())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme(colorScheme = AppColors) {
                SelfMaxxingApp(taskRepository)
            }
        }
    }
}

@Composable
fun SelfMaxxingApp(repository: TaskRepository) {

    var selectedTab by remember { mutableStateOf("Home") }

    val tasks by repository.allTasks.collectAsState(
        initial = emptyList()
    )

    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = Background,
        bottomBar = {
            BottomNavigation(
                selectedTab = selectedTab,
                onSelect = { selectedTab = it }
            )
        }
    ) { innerPadding ->

        when (selectedTab) {

            "Home" -> HomeScreen(
                modifier = Modifier.padding(innerPadding),
                tasks = tasks,
                onAddTask = { title, subtitle ->
                    scope.launch {
                        repository.addTask(title, subtitle)
                    }
                },
                onUpdateTask = { task ->
                    scope.launch {
                        repository.updateTask(task)
                    }
                },
                onToggleTask = { task ->
                    scope.launch {
                        repository.toggleTask(task)
                    }
                },
                onDeleteTask = { task ->
                    scope.launch {
                        repository.deleteTask(task)
                    }
                }
            )

            else -> FeatureScreen(
                title = selectedTab,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun HomeScreen(
    modifier: Modifier = Modifier,
    tasks: List<TaskEntity>,
    onAddTask: (String, String) -> Unit,
    onUpdateTask: (TaskEntity) -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onDeleteTask: (TaskEntity) -> Unit
) {

    var showDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }

    val greeting = when (LocalTime.now().hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        else -> "Good evening"
    }

    val date = LocalDate.now().format(
        DateTimeFormatter.ofPattern(
            "EEEE, d MMMM",
            Locale.getDefault()
        )
    )

    val completedCount = tasks.count { it.isCompleted }

    val progress = if (tasks.isEmpty()) {
        0f
    } else {
        completedCount.toFloat() / tasks.size
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(top = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {

        // HEADER

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column {
                Text(
                    "SELFMAXXING",
                    color = Mint,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )

                Spacer(Modifier.height(7.dp))

                Text(
                    greeting,
                    color = PrimaryText,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    date,
                    color = SecondaryText,
                    fontSize = 13.sp
                )
            }

            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(SurfaceLight),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "S",
                    color = Mint,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // DAILY PROGRESS

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

            Text(
                "YOUR DAY AT A GLANCE",
                color = SecondaryText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = SurfaceColor
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(15.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Column {
                            Text(
                                "Daily progress",
                                color = PrimaryText,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                "Small steps create big changes.",
                                color = SecondaryText,
                                fontSize = 12.sp
                            )
                        }

                        Text(
                            "${(progress * 100).toInt()}%",
                            color = Mint,
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = Mint,
                        trackColor = SurfaceLight
                    )

                    Text(
                        "$completedCount of ${tasks.size} tasks completed",
                        color = SecondaryText,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // TASK SECTION

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Column {
                    Text(
                        "Your tasks",
                        color = PrimaryText,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Focus on what matters.",
                        color = SecondaryText,
                        fontSize = 12.sp
                    )
                }

                TextButton(
                    onClick = {
                        editingTask = null
                        showDialog = true
                    }
                ) {
                    Text(
                        "+ Add task",
                        color = Mint,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (tasks.isEmpty()) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(17.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = SurfaceColor
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            "Nothing planned yet",
                            color = PrimaryText,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            "Add your first task and start making progress.",
                            color = SecondaryText,
                            fontSize = 12.sp
                        )

                        Button(
                            onClick = {
                                editingTask = null
                                showDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Mint,
                                contentColor = Color(0xFF092016)
                            )
                        ) {
                            Text("Create your first task")
                        }
                    }
                }

            } else {

                tasks.forEach { task ->

                    TaskRow(
                        task = task,
                        onToggle = { onToggleTask(task) },
                        onEdit = {
                            editingTask = task
                            showDialog = true
                        },
                        onDelete = {
                            onDeleteTask(task)
                        }
                    )
                }
            }
        }

        // FOCUS CARD

        FocusCard()

        // ROUTINE PREVIEW

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

            SectionHeader(
                "Your routines",
                "Build consistency, one day at a time."
            )

            RoutineRow("01", "Exercise", "Build your daily movement routine", Mint)
            RoutineRow("02", "Medication", "Set up your personal schedule", Blue)
            RoutineRow("03", "Food journal", "Keep track of your daily meals", Color(0xFFE5B978))
        }

        Text(
            "MAXIMIZE YOURSELF. EVERY SINGLE DAY.",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            color = SecondaryText,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp
        )
    }

    if (showDialog) {

        TaskDialog(
            existingTask = editingTask,
            onDismiss = {
                showDialog = false
                editingTask = null
            },
            onSave = { title, subtitle ->

                val currentTask = editingTask

                if (currentTask == null) {
                    onAddTask(title, subtitle)
                } else {
                    onUpdateTask(
                        currentTask.copy(
                            title = title,
                            subtitle = subtitle.ifBlank { "Personal task" }
                        )
                    )
                }

                showDialog = false
                editingTask = null
            }
        )
    }
}

@Composable
private fun TaskDialog(
    existingTask: TaskEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {

    var title by remember(existingTask?.id) {
        mutableStateOf(existingTask?.title ?: "")
    }

    var subtitle by remember(existingTask?.id) {
        mutableStateOf(existingTask?.subtitle ?: "")
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceColor,
        title = {
            Text(
                if (existingTask == null) "Create a task" else "Edit task",
                color = PrimaryText
            )
        },
        text = {

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task title") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Description (optional)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = {
                    onSave(
                        title.trim(),
                        subtitle.trim()
                    )
                }
            ) {
                Text("Save", color = Mint)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = SecondaryText)
            }
        }
    )
}

@Composable
private fun TaskRow(
    task: TaskEntity,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        color = SurfaceColor
    ) {

        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(25.dp)
                    .clip(CircleShape)
                    .background(
                        if (task.isCompleted) Mint else SurfaceLight
                    )
                    .clickable(onClick = onToggle),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (task.isCompleted) "✓" else "",
                    color = Color(0xFF092016),
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.width(13.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    task.title,
                    color = if (task.isCompleted) SecondaryText else PrimaryText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (task.isCompleted)
                        TextDecoration.LineThrough
                    else
                        TextDecoration.None
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    task.subtitle,
                    color = SecondaryText,
                    fontSize = 11.sp
                )
            }

            TextButton(onClick = onEdit) {
                Text("Edit", color = Blue, fontSize = 12.sp)
            }

            Text(
                "×",
                modifier = Modifier.clickable(onClick = onDelete),
                color = Color(0xFFE58A8A),
                fontSize = 23.sp
            )
        }
    }
}

@Composable
private fun FocusCard() {

    var focusActive by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF18352D)
        )
    ) {

        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                if (focusActive) "FOCUS MODE ACTIVE" else "YOUR NEXT LEVEL STARTS NOW",
                color = Mint,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                if (focusActive) "Stay with what matters."
                else "Give your attention to what matters.",
                color = PrimaryText,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "Put distractions aside and take one meaningful step.",
                color = Color(0xFFB8D4C8),
                fontSize = 13.sp
            )

            Button(
                onClick = { focusActive = !focusActive },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Mint,
                    contentColor = Color(0xFF092016)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    if (focusActive) "End focus mode"
                    else "Start focus mode"
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {

        Text(
            title,
            color = PrimaryText,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            subtitle,
            color = SecondaryText,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun RoutineRow(
    symbol: String,
    title: String,
    subtitle: String,
    accent: Color
) {

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        color = SurfaceColor
    ) {

        Row(
            modifier = Modifier.padding(15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(SurfaceLight),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    symbol,
                    color = accent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.width(13.dp))

            Column {
                Text(
                    title,
                    color = PrimaryText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(Modifier.height(3.dp))

                Text(
                    subtitle,
                    color = SecondaryText,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun BottomNavigation(
    selectedTab: String,
    onSelect: (String) -> Unit
) {

    val items = listOf(
        "Home" to "⌂",
        "Plan" to "▦",
        "Routines" to "◉",
        "Focus" to "◎"
    )

    Surface(
        color = SurfaceColor,
        shadowElevation = 8.dp
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {

            items.forEach { item ->

                val isSelected = selectedTab == item.first

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelect(item.first) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {

                    Text(
                        item.second,
                        color = if (isSelected) Mint else SecondaryText,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        item.first,
                        color = if (isSelected) Mint else SecondaryText,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected)
                            FontWeight.Bold
                        else
                            FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureScreen(
    title: String,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            title,
            color = Mint,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "Your $title workspace will be built in the next development stage.",
            color = SecondaryText,
            fontSize = 14.sp
        )
    }
}
