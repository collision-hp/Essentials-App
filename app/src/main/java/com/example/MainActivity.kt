package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.*
import com.example.ui.EssentialsViewModel
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private val viewModel: EssentialsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme(darkTheme = true, dynamicColor = false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.Black
                ) {
                    EssentialsScreen(viewModel = viewModel)
                }
            }
        }
    }
}

// Custom Modifier to draw dot grid background like the prototype, optimized with GPU caching to avoid jank
fun Modifier.dotGridBackground(
    dotColor: Color = Color(0xFF222222),
    dotRadius: Dp = 1.1.dp,
    spacing: Dp = 14.dp
) = this.drawWithCache {
    val radiusPx = dotRadius.toPx()
    val spacingPx = spacing.toPx()
    val tileSize = spacingPx.toInt().coerceAtLeast(1)
    
    val androidBitmap = android.graphics.Bitmap.createBitmap(
        tileSize,
        tileSize,
        android.graphics.Bitmap.Config.ARGB_8888
    )
    val canvas = android.graphics.Canvas(androidBitmap)
    val paint = android.graphics.Paint().apply {
        color = dotColor.toArgb()
        isAntiAlias = true
    }
    
    canvas.drawCircle(0f, 0f, radiusPx, paint)
    
    val imageBitmap = androidBitmap.asImageBitmap()
    val shader = ImageShader(imageBitmap, TileMode.Repeated, TileMode.Repeated)
    val brush = ShaderBrush(shader)
    
    onDrawBehind {
        drawRect(brush)
    }
}

val letterMaps = mapOf(
    'A' to listOf(
        "01110",
        "10001",
        "10001",
        "11111",
        "10001",
        "10001",
        "10001"
    ),
    'B' to listOf(
        "11110",
        "10001",
        "10001",
        "11110",
        "10001",
        "10001",
        "11110"
    ),
    'C' to listOf(
        "01111",
        "10000",
        "10000",
        "10000",
        "10000",
        "10000",
        "01111"
    ),
    'D' to listOf(
        "11110",
        "10001",
        "10001",
        "10001",
        "10001",
        "10001",
        "11110"
    ),
    'E' to listOf(
        "11111",
        "10000",
        "10000",
        "11110",
        "10000",
        "10000",
        "11111"
    ),
    'F' to listOf(
        "11111",
        "10000",
        "10000",
        "11110",
        "10000",
        "10000",
        "10000"
    ),
    'G' to listOf(
        "01111",
        "10000",
        "10000",
        "10111",
        "10001",
        "10001",
        "01111"
    ),
    'H' to listOf(
        "10001",
        "10001",
        "10001",
        "11111",
        "10001",
        "10001",
        "10001"
    ),
    'I' to listOf(
        "11111",
        "00100",
        "00100",
        "00100",
        "00100",
        "00100",
        "11111"
    ),
    'J' to listOf(
        "11111",
        "00010",
        "00010",
        "00010",
        "00010",
        "10010",
        "01100"
    ),
    'K' to listOf(
        "10001",
        "10010",
        "10100",
        "11000",
        "10100",
        "10010",
        "10001"
    ),
    'L' to listOf(
        "10000",
        "10000",
        "10000",
        "10000",
        "10000",
        "10000",
        "11111"
    ),
    'M' to listOf(
        "10001",
        "11011",
        "10101",
        "10001",
        "10001",
        "10001",
        "10001"
    ),
    'N' to listOf(
        "10001",
        "11001",
        "10101",
        "10011",
        "10001",
        "10001",
        "10001"
    ),
    'O' to listOf(
        "01110",
        "10001",
        "10001",
        "10001",
        "10001",
        "10001",
        "01110"
    ),
    'P' to listOf(
        "11110",
        "10001",
        "10001",
        "11110",
        "10000",
        "10000",
        "10000"
    ),
    'Q' to listOf(
        "01110",
        "10001",
        "10001",
        "10001",
        "10101",
        "10011",
        "01111"
    ),
    'R' to listOf(
        "11110",
        "10001",
        "10001",
        "11110",
        "10100",
        "10010",
        "10001"
    ),
    'S' to listOf(
        "01111",
        "10000",
        "10000",
        "01110",
        "00001",
        "00001",
        "11110"
    ),
    'T' to listOf(
        "11111",
        "00100",
        "00100",
        "00100",
        "00100",
        "00100",
        "00100"
    ),
    'U' to listOf(
        "10001",
        "10001",
        "10001",
        "10001",
        "10001",
        "10001",
        "01110"
    ),
    'V' to listOf(
        "10001",
        "10001",
        "10001",
        "10001",
        "10001",
        "01010",
        "00100"
    ),
    'W' to listOf(
        "10001",
        "10001",
        "10001",
        "10101",
        "10101",
        "11011",
        "10001"
    ),
    'X' to listOf(
        "10001",
        "10001",
        "01010",
        "00100",
        "01010",
        "10001",
        "10001"
    ),
    'Y' to listOf(
        "10001",
        "10001",
        "01010",
        "00100",
        "00100",
        "00100",
        "00100"
    ),
    'Z' to listOf(
        "11111",
        "00001",
        "00010",
        "00100",
        "01000",
        "10000",
        "11111"
    ),
    ' ' to listOf(
        "00000",
        "00000",
        "00000",
        "00000",
        "00000",
        "00000",
        "00000"
    )
)

@Composable
fun NothingDotMatrixText(
    text: String,
    dotColor: Color,
    dotSize: Dp = 2.dp,
    spacing: Dp = 1.dp,
    charSpacing: Dp = 4.dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(charSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        text.uppercase().forEach { char ->
            val pattern = letterMaps[char] ?: letterMaps[' ']!!
            Column(
                verticalArrangement = Arrangement.spacedBy(spacing)
            ) {
                pattern.forEach { rowString ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(spacing)
                    ) {
                        rowString.forEach { pixel ->
                            Box(
                                modifier = Modifier
                                    .size(dotSize)
                                    .clip(CircleShape)
                                    .background(if (pixel == '1') dotColor else Color.Transparent)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EssentialsScreen(viewModel: EssentialsViewModel) {
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val workTasks by viewModel.workTasks.collectAsStateWithLifecycle()
    val checklists by viewModel.checklists.collectAsStateWithLifecycle()
    val todos by viewModel.todos.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(0) } // 0: Notes, 1: Work, 2: Lists, 3: To Dos
    BackHandler(enabled = activeTab != 0) {
        activeTab = 0
    }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }

    val notesFiltered = remember(notes, searchQuery) {
        if (searchQuery.isBlank()) notes else {
            notes.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.content.contains(searchQuery, ignoreCase = true) ||
                (it.tag ?: "").contains(searchQuery, ignoreCase = true)
            }
        }
    }

    val workTasksFiltered = remember(workTasks, searchQuery) {
        if (searchQuery.isBlank()) workTasks else {
            workTasks.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.descriptor.contains(searchQuery, ignoreCase = true) ||
                it.priority.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    val checklistsFiltered = remember(checklists, searchQuery) {
        if (searchQuery.isBlank()) checklists else {
            checklists.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                (Converters().fromString(it.itemsJson) ?: emptyList()).any { item ->
                    item.text.contains(searchQuery, ignoreCase = true)
                }
            }
        }
    }

    val todosFiltered = remember(todos, searchQuery) {
        if (searchQuery.isBlank()) todos else {
            todos.filter {
                it.text.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    // Dialog state management
    var showAddNoteDialog by remember { mutableStateOf(false) }
    var showAddWorkDialog by remember { mutableStateOf(false) }
    var showAddListDialog by remember { mutableStateOf(false) }
    var showAddTodoDialog by remember { mutableStateOf(false) }

    var editingNote by remember { mutableStateOf<NoteEntity?>(null) }
    var editingWorkTask by remember { mutableStateOf<WorkTaskEntity?>(null) }
    var editingChecklist by remember { mutableStateOf<ChecklistEntity?>(null) }
    var editingTodo by remember { mutableStateOf<TodoEntity?>(null) }

    var showAboutDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .dotGridBackground(),
        containerColor = Color.Transparent,
        bottomBar = {
            // Elegant centered bottom pill and custom glowing red FAB
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Reset/About Button
                    IconButton(
                        onClick = { showAboutDialog = true },
                        modifier = Modifier
                            .size(42.dp)
                            .background(Color(0xFF141414), RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFF2A2A2A), RoundedCornerShape(12.dp))
                            .testTag("about_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "About Essentials",
                            tint = Color(0xFF8A8A86),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Centered pill acting as action descriptor
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .background(Color(0xFF141414), RoundedCornerShape(21.dp))
                            .border(1.dp, Color(0xFF2A2A2A), RoundedCornerShape(21.dp))
                            .clickable {
                                when (activeTab) {
                                    0 -> showAddNoteDialog = true
                                    1 -> showAddWorkDialog = true
                                    2 -> showAddListDialog = true
                                    3 -> showAddTodoDialog = true
                                }
                            }
                            .testTag("action_pill"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when (activeTab) {
                                0 -> "CREATE A NOTE"
                                1 -> "ADD A TASK"
                                2 -> "ADD A LIST"
                                else -> "ADD A TO DO"
                            },
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.5.sp,
                            color = Color(0xFF8A8A86)
                        )
                    }

                    // Floating action pencil button in bright red with glow/shadow
                    IconButton(
                        onClick = {
                            when (activeTab) {
                                0 -> showAddNoteDialog = true
                                1 -> showAddWorkDialog = true
                                2 -> showAddListDialog = true
                                3 -> showAddTodoDialog = true
                            }
                        },
                        modifier = Modifier
                            .size(42.dp)
                            .background(Color(0xFFE5342A), CircleShape)
                            .testTag("fab_add")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Add Item",
                            tint = Color.Black,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Top App Bar Area / Search Input
            if (isSearchActive) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                "Search notes, tasks, list items...",
                                fontSize = 12.sp,
                                color = Color(0xFF8A8A86),
                                fontFamily = FontFamily.Monospace
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = Color(0xFFE5342A),
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear Search",
                                        tint = Color(0xFF8A8A86),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFF0F0F0F),
                            unfocusedContainerColor = Color(0xFF0F0F0F),
                            focusedIndicatorColor = Color(0xFFE5342A),
                            unfocusedIndicatorColor = Color(0xFF262626),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        textStyle = LocalTextStyle.current.copy(
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    )

                    IconButton(
                        onClick = {
                            isSearchActive = false
                            searchQuery = ""
                        },
                        modifier = Modifier
                            .size(34.dp)
                            .background(Color(0xFF0F0F0F), CircleShape)
                            .border(1.dp, Color(0xFF262626), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Search",
                            tint = Color(0xFF8A8A86),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        NothingDotMatrixText(
                            text = "ESSENTIALS",
                            dotColor = Color(0xFFF5F5F0),
                            dotSize = 2.2.dp,
                            spacing = 1.dp,
                            charSpacing = 4.dp
                        )
                        Text(
                            text = "PERSONAL SPACE",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp,
                            letterSpacing = 4.sp,
                            color = Color(0xFFE5342A)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { isSearchActive = true },
                            modifier = Modifier
                                .size(34.dp)
                                .background(Color(0xFF0F0F0F), CircleShape)
                                .border(1.dp, Color(0xFF262626), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = Color(0xFF8A8A86),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Custom Tabs Selector - Fits the page width perfectly, removing horizontal scroll to avoid overlap or overflow
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Notes", "Work", "Lists", "To Dos").forEachIndexed { index, title ->
                    val isActive = activeTab == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isActive) Color(0xFFE5342A) else Color(0xFF0F0F0F))
                            .border(
                                width = 1.dp,
                                color = if (isActive) Color(0xFFE5342A) else Color(0xFF262626),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable { activeTab = index }
                            .padding(vertical = 8.dp)
                            .testTag("tab_$index"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            letterSpacing = 0.5.sp,
                            color = if (isActive) Color.Black else Color(0xFF8A8A86)
                        )
                    }
                }
            }

            // Main Active Content Space
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                AnimatedContent(
                    targetState = activeTab,
                    transitionSpec = {
                        fadeIn() togetherWith fadeOut()
                    },
                    label = "TabTransition"
                ) { targetTab ->
                    when (targetTab) {
                        0 -> NotesScreen(
                            notes = notesFiltered,
                            onNoteClick = { editingNote = it }
                        )
                        1 -> WorkScreen(
                            tasks = workTasksFiltered,
                            onTaskClick = { editingWorkTask = it }
                        )
                        2 -> ListsScreen(
                            checklists = checklistsFiltered,
                            onListClick = { editingChecklist = it },
                            onToggleItem = { checklist, itemIndex ->
                                viewModel.toggleChecklistItem(checklist, itemIndex)
                            }
                        )
                        3 -> ToDosScreen(
                            todos = todosFiltered,
                            onTodoClick = { editingTodo = it },
                            onToggleStatus = { viewModel.toggleTodoStatus(it) }
                        )
                    }
                }
            }
        }
    }

    // Dialog: About/Info
    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = {
                Text(
                    "Essentials",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF5F5F0)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "A offline personal space to organize your day — combining keep-style notes, backlog tasks, progress-based checklists, and quick micro-tasks in one place.",
                        color = Color(0xFFF5F5F0)
                    )
                    Text(
                        "Everything stays local and private — no accounts, no sync delays, no internet required. Pin what matters most, track progress at a glance, and clear your mind by getting things out of your head and into Essentials.",
                        color = Color(0xFF8A8A86)
                    )
                    Text(
                        "Simple enough for a quick thought, structured enough for your whole day.",
                        color = Color(0xFF8A8A86)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("OK", color = Color(0xFFE5342A))
                }
            },
            containerColor = Color.Black,
            textContentColor = Color(0xFFF5F5F0)
        )
    }

    // --- DIALOGS FOR CREATION & EDITING ---

    // 1. NOTES DIALOG (Full-Screen Editor)
    if (showAddNoteDialog || editingNote != null) {
        val currentNote = editingNote
        var title by remember { mutableStateOf(currentNote?.title ?: "") }
        var content by remember { mutableStateOf(currentNote?.content ?: "") }
        var isPinned by remember { mutableStateOf(currentNote?.isPinned ?: false) }
        var tag by remember { mutableStateOf(currentNote?.tag ?: "") }
        var isGold by remember { mutableStateOf(currentNote?.colorHex == "#241a05") }

        Dialog(
            onDismissRequest = {
                if (title.isNotBlank() || content.isNotBlank()) {
                    if (currentNote == null) {
                        viewModel.addNote(title, content, isPinned, tag, isGold)
                    } else {
                        viewModel.updateNote(
                            currentNote.copy(
                                title = title,
                                content = content,
                                isPinned = isPinned,
                                tag = if (tag.isBlank()) null else tag.uppercase(),
                                colorHex = if (isGold) "#241a05" else "#141414"
                            )
                        )
                    }
                }
                showAddNoteDialog = false
                editingNote = null
            },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = if (isGold) Color(0xFF140F04) else Color.Black
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .dotGridBackground(dotColor = if (isGold) Color(0xFF2A200B) else Color(0xFF222222))
                        .systemBarsPadding()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        // Header Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    // Auto-save on back button
                                    if (title.isNotBlank() || content.isNotBlank()) {
                                        if (currentNote == null) {
                                            viewModel.addNote(title, content, isPinned, tag, isGold)
                                        } else {
                                            viewModel.updateNote(
                                                currentNote.copy(
                                                    title = title,
                                                    content = content,
                                                    isPinned = isPinned,
                                                    tag = if (tag.isBlank()) null else tag.uppercase(),
                                                    colorHex = if (isGold) "#241a05" else "#141414"
                                                )
                                            )
                                        }
                                    }
                                    showAddNoteDialog = false
                                    editingNote = null
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Save and Close",
                                    tint = Color.White
                                )
                            }

                            Text(
                                text = if (currentNote == null) "NEW NOTE" else "EDIT NOTE",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE5342A),
                                fontSize = 14.sp
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Pin Note Toggle
                                IconButton(
                                    onClick = { isPinned = !isPinned },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                                        contentDescription = "Pin Note",
                                        tint = if (isPinned) Color(0xFFFFB400) else Color(0xFF8A8A86)
                                    )
                                }

                                // Gold Backing Palette Toggle
                                IconButton(
                                    onClick = { isGold = !isGold },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Palette,
                                        contentDescription = "Gold Backing Theme",
                                        tint = if (isGold) Color(0xFFFFB400) else Color(0xFF8A8A86)
                                    )
                                }

                                // Delete Button
                                if (currentNote != null) {
                                    IconButton(
                                        onClick = {
                                            viewModel.deleteNote(currentNote)
                                            editingNote = null
                                            showAddNoteDialog = false
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete Note",
                                            tint = Color(0xFFE5342A)
                                        )
                                    }
                                }
                            }
                        }

                        // Title Text Field
                        TextField(
                            value = title,
                            onValueChange = { title = it },
                            placeholder = {
                                Text(
                                    "Title",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF555550)
                                )
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            textStyle = LocalTextStyle.current.copy(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("note_title_input")
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Tag Input Field
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Label,
                                contentDescription = "Tag",
                                tint = Color(0xFFE5342A),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            TextField(
                                value = tag,
                                onValueChange = { tag = it },
                                placeholder = {
                                    Text(
                                        "Add label/tag (e.g. BRAINSTORM)",
                                        fontSize = 13.sp,
                                        color = Color(0xFF555550)
                                    )
                                },
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    disabledContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    focusedTextColor = Color(0xFFE5342A),
                                    unfocusedTextColor = Color(0xFFE5342A)
                                ),
                                textStyle = LocalTextStyle.current.copy(
                                    fontSize = 13.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("note_tag_input")
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Note Content Text Field (Multi-line, taking up remaining screen height)
                        TextField(
                            value = content,
                            onValueChange = { content = it },
                            placeholder = {
                                Text(
                                    "Take a note...",
                                    fontSize = 17.sp,
                                    color = Color(0xFF8A8A86)
                                )
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = Color(0xFFF5F5F0),
                                unfocusedTextColor = Color(0xFFF5F5F0)
                            ),
                            textStyle = LocalTextStyle.current.copy(
                                fontSize = 17.sp,
                                lineHeight = 24.sp
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .testTag("note_content_input")
                        )
                    }
                }
            }
        }
    }

    // 2. WORK DIALOG (Full-Screen Editor)
    if (showAddWorkDialog || editingWorkTask != null) {
        val currentTask = editingWorkTask
        var title by remember { mutableStateOf(currentTask?.title ?: "") }
        var descriptor by remember { mutableStateOf(currentTask?.descriptor ?: "") }
        var priority by remember { mutableStateOf(currentTask?.priority ?: "LOW") }
        var status by remember { mutableStateOf(currentTask?.status ?: "In Progress") }

        Dialog(
            onDismissRequest = {
                if (title.isNotBlank()) {
                    if (currentTask == null) {
                        viewModel.addWorkTask(title, descriptor, priority, status)
                    } else {
                        viewModel.updateWorkTask(
                            currentTask.copy(
                                title = title,
                                descriptor = descriptor,
                                priority = priority,
                                status = status
                            )
                        )
                    }
                }
                showAddWorkDialog = false
                editingWorkTask = null
            },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color.Black
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .dotGridBackground(dotColor = Color(0xFF222222))
                        .systemBarsPadding()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Header Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    if (title.isNotBlank()) {
                                        if (currentTask == null) {
                                            viewModel.addWorkTask(title, descriptor, priority, status)
                                        } else {
                                            viewModel.updateWorkTask(
                                                currentTask.copy(
                                                    title = title,
                                                    descriptor = descriptor,
                                                    priority = priority,
                                                    status = status
                                                )
                                            )
                                        }
                                    }
                                    showAddWorkDialog = false
                                    editingWorkTask = null
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Save and Close",
                                    tint = Color.White
                                )
                            }

                            Text(
                                text = if (currentTask == null) "NEW WORK TASK" else "EDIT WORK TASK",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE5342A),
                                fontSize = 14.sp
                            )

                            if (currentTask != null) {
                                IconButton(
                                    onClick = {
                                        viewModel.deleteWorkTask(currentTask)
                                        editingWorkTask = null
                                        showAddWorkDialog = false
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete Task",
                                        tint = Color(0xFFE5342A)
                                    )
                                }
                            } else {
                                Box(modifier = Modifier.size(48.dp)) // Spacer to balance
                            }
                        }

                        // Title Text Field
                        TextField(
                            value = title,
                            onValueChange = { title = it },
                            placeholder = {
                                Text(
                                    "Task Title",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF555550)
                                )
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            textStyle = LocalTextStyle.current.copy(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("work_title_input")
                        )

                        // Descriptor Field
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Meta Info",
                                tint = Color(0xFF8A8A86),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            TextField(
                                value = descriptor,
                                onValueChange = { descriptor = it },
                                placeholder = {
                                    Text(
                                        "Metadata / context (e.g. Design · 2 steps left)",
                                        fontSize = 14.sp,
                                        color = Color(0xFF555550)
                                    )
                                },
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    disabledContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    focusedTextColor = Color(0xFF8A8A86),
                                    unfocusedTextColor = Color(0xFF8A8A86)
                                ),
                                textStyle = LocalTextStyle.current.copy(
                                    fontSize = 14.sp,
                                    fontFamily = FontFamily.Monospace
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("work_meta_input")
                            )
                        }

                        HorizontalDivider(color = Color(0xFF1F1F1F), thickness = 1.dp)

                        // Priority selection section
                        Text(
                            "Priority Level",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("DUE TODAY", "DUE FRI", "LOW", "DONE").forEach { p ->
                                val isSelected = priority == p
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) Color(0xFFE5342A) else Color(0xFF141414))
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) Color(0xFFE5342A) else Color(0xFF2A2A2A),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { priority = p }
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        p,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.Black else Color.White,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Status selection section
                        Text(
                            "Workflow Progress State",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("In Progress", "Backlog", "Done").forEach { s ->
                                val isSelected = status == s
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) Color(0xFFFFB400) else Color(0xFF141414))
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) Color(0xFFFFB400) else Color(0xFF2A2A2A),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { status = s }
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        s,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.Black else Color.White,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // 3. CHECKLIST DIALOG (Full-Screen Editor)
    if (showAddListDialog || editingChecklist != null) {
        val currentList = editingChecklist
        var title by remember { mutableStateOf(currentList?.title ?: "") }
        var itemsString by remember {
            val conv = Converters()
            val initial = currentList?.let { conv.fromString(it.itemsJson)?.map { it.text }?.joinToString("\n") } ?: ""
            mutableStateOf(initial)
        }
        var isYellow by remember { mutableStateOf(currentList?.isYellow ?: false) }

        Dialog(
            onDismissRequest = {
                if (title.isNotBlank()) {
                    val splitItems = itemsString.split("\n").map { it.trim() }.filter { it.isNotBlank() }
                    if (currentList == null) {
                        viewModel.addChecklist(title, splitItems, isYellow)
                    } else {
                        val oldItems = Converters().fromString(currentList.itemsJson) ?: emptyList()
                        val updatedItems = splitItems.map { text ->
                            val oldMatch = oldItems.find { it.text == text }
                            ChecklistItem(text, oldMatch?.isDone ?: false)
                        }
                        viewModel.updateChecklistItems(currentList.copy(title = title, isYellow = isYellow), updatedItems)
                    }
                }
                showAddListDialog = false
                editingChecklist = null
            },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = if (isYellow) Color(0xFF141006) else Color.Black
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .dotGridBackground(dotColor = if (isYellow) Color(0xFF2A220B) else Color(0xFF222222))
                        .systemBarsPadding()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        // Header Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    if (title.isNotBlank()) {
                                        val splitItems = itemsString.split("\n").map { it.trim() }.filter { it.isNotBlank() }
                                        if (currentList == null) {
                                            viewModel.addChecklist(title, splitItems, isYellow)
                                        } else {
                                            val oldItems = Converters().fromString(currentList.itemsJson) ?: emptyList()
                                            val updatedItems = splitItems.map { text ->
                                                val oldMatch = oldItems.find { it.text == text }
                                                ChecklistItem(text, oldMatch?.isDone ?: false)
                                            }
                                            viewModel.updateChecklistItems(currentList.copy(title = title, isYellow = isYellow), updatedItems)
                                        }
                                    }
                                    showAddListDialog = false
                                    editingChecklist = null
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Save and Close",
                                    tint = Color.White
                                )
                            }

                            Text(
                                text = if (currentList == null) "NEW CHECKLIST" else "EDIT CHECKLIST",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE5342A),
                                fontSize = 14.sp
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Yellow Theme Palette Toggle
                                IconButton(
                                    onClick = { isYellow = !isYellow },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Palette,
                                        contentDescription = "Yellow Theme Backing",
                                        tint = if (isYellow) Color(0xFFFFB400) else Color(0xFF8A8A86)
                                    )
                                }

                                if (currentList != null) {
                                    IconButton(
                                        onClick = {
                                            viewModel.deleteChecklist(currentList)
                                            editingChecklist = null
                                            showAddListDialog = false
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete List",
                                            tint = Color(0xFFE5342A)
                                        )
                                    }
                                }
                            }
                        }

                        // Title Text Field
                        TextField(
                            value = title,
                            onValueChange = { title = it },
                            placeholder = {
                                Text(
                                    "List Title",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF555550)
                                )
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            textStyle = LocalTextStyle.current.copy(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("list_title_input")
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Checklist Items Text Field (Multi-line, taking up remaining screen height)
                        TextField(
                            value = itemsString,
                            onValueChange = { itemsString = it },
                            placeholder = {
                                Text(
                                    "Add items (one per line)...\ne.g.\nBuy groceries\nWalk the dog\nWorkout at 6pm",
                                    fontSize = 17.sp,
                                    color = Color(0xFF8A8A86)
                                )
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = Color(0xFFF5F5F0),
                                unfocusedTextColor = Color(0xFFF5F5F0)
                            ),
                            textStyle = LocalTextStyle.current.copy(
                                fontSize = 17.sp,
                                lineHeight = 26.sp
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .testTag("list_items_input")
                        )

                        // Yellow toggle row
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 4.dp)
                                .clickable { isYellow = !isYellow }
                        ) {
                            Checkbox(
                                checked = isYellow,
                                onCheckedChange = { isYellow = it },
                                colors = CheckboxDefaults.colors(checkedColor = Color(0xFFFFB400))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Use Yellow Brutalist Accent Card",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }

    // 4. TODO DIALOG (Full-Screen Editor)
    if (showAddTodoDialog || editingTodo != null) {
        val currentTodo = editingTodo
        var text by remember { mutableStateOf(currentTodo?.text ?: "") }
        var status by remember { mutableStateOf(currentTodo?.status ?: "pending") }
        var isLater by remember { mutableStateOf(currentTodo?.isLater ?: false) }

        Dialog(
            onDismissRequest = {
                if (text.isNotBlank()) {
                    if (currentTodo == null) {
                        viewModel.addTodo(text, status, isLater)
                    } else {
                        viewModel.updateTodo(
                            currentTodo.copy(
                                text = text,
                                status = status,
                                isLater = isLater
                            )
                        )
                    }
                }
                showAddTodoDialog = false
                editingTodo = null
            },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color.Black
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .dotGridBackground(dotColor = Color(0xFF222222))
                        .systemBarsPadding()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Header Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    if (text.isNotBlank()) {
                                        if (currentTodo == null) {
                                            viewModel.addTodo(text, status, isLater)
                                        } else {
                                            viewModel.updateTodo(
                                                currentTodo.copy(
                                                    text = text,
                                                    status = status,
                                                    isLater = isLater
                                                )
                                            )
                                        }
                                    }
                                    showAddTodoDialog = false
                                    editingTodo = null
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Save and Close",
                                    tint = Color.White
                                )
                            }

                            Text(
                                text = if (currentTodo == null) "NEW TO DO" else "EDIT TO DO",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFE5342A),
                                fontSize = 14.sp
                            )

                            if (currentTodo != null) {
                                IconButton(
                                    onClick = {
                                        viewModel.deleteTodo(currentTodo)
                                        editingTodo = null
                                        showAddTodoDialog = false
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete To Do",
                                        tint = Color(0xFFE5342A)
                                    )
                                }
                            } else {
                                Box(modifier = Modifier.size(48.dp)) // Spacer to balance
                            }
                        }

                        // Text Description Field
                        TextField(
                            value = text,
                            onValueChange = { text = it },
                            placeholder = {
                                Text(
                                    "Task description",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF555550)
                                )
                            },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            textStyle = LocalTextStyle.current.copy(
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("todo_text_input")
                        )

                        HorizontalDivider(color = Color(0xFF1F1F1F), thickness = 1.dp)

                        // Status selection section
                        Text(
                            "Task Status",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                Triple("pending", "Pending (Green)", Color(0xFF2FBF6E)),
                                Triple("mid", "Active (Amber)", Color(0xFFFFB400)),
                                Triple("done", "Done (Grey)", Color(0xFF4D4D4A))
                            ).forEach { (sValue, sLabel, sColor) ->
                                val isSelected = status == sValue
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) sColor else Color(0xFF141414))
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) sColor else Color(0xFF2A2A2A),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { status = sValue }
                                        .padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        sLabel,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.Black else Color.White,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Later queue toggle
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 4.dp)
                                .clickable { isLater = !isLater }
                        ) {
                            Checkbox(
                                checked = isLater,
                                onCheckedChange = { isLater = it },
                                colors = CheckboxDefaults.colors(checkedColor = Color(0xFFE5342A))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Queue in 'Later' Section",
                                color = Color.White,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}

// ================== TAB SCREEN COMPONENTS ==================

// 1. NOTES TAB
@Composable
fun NotesScreen(
    notes: List<NoteEntity>,
    onNoteClick: (NoteEntity) -> Unit
) {
    val pinned = notes.filter { it.isPinned }
    val unpinned = notes.filter { !it.isPinned }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (pinned.isNotEmpty()) {
            item {
                SectionLabel(label = "📌 Pinned", icon = Icons.Default.PushPin)
            }
            item {
                NotesMasonryGrid(notes = pinned, onNoteClick = onNoteClick)
            }
        }

        if (unpinned.isNotEmpty()) {
            item {
                SectionLabel(label = "Others", icon = null)
            }
            item {
                NotesMasonryGrid(notes = unpinned, onNoteClick = onNoteClick)
            }
        }

        if (notes.isEmpty()) {
            item {
                EmptyState(message = "Your Keep-style space is empty. Tap 'CREATE A NOTE' to begin!")
            }
        }
    }
}

@Composable
fun NotesMasonryGrid(notes: List<NoteEntity>, onNoteClick: (NoteEntity) -> Unit) {
    val leftNotes = mutableListOf<NoteEntity>()
    val rightNotes = mutableListOf<NoteEntity>()
    notes.forEachIndexed { index, note ->
        if (index % 2 == 0) leftNotes.add(note) else rightNotes.add(note)
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            leftNotes.forEach { note ->
                NoteCardItem(note = note, onClick = { onNoteClick(note) })
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rightNotes.forEach { note ->
                NoteCardItem(note = note, onClick = { onNoteClick(note) })
            }
        }
    }
}

@Composable
fun NoteCardItem(note: NoteEntity, onClick: () -> Unit) {
    val isGold = note.colorHex == "#241a05"
    val cardBackground = if (isGold) {
        Brush.linearGradient(colors = listOf(Color(0xFF241A05), Color(0xFF1A1204)))
    } else {
        Brush.linearGradient(colors = listOf(Color(0xFF141414), Color(0xFF0F0F0F)))
    }
    val borderColor = if (isGold) Color(0xFF3A2A06) else Color(0xFF262626)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(cardBackground)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(12.dp)
            .testTag("note_item_${note.id}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = note.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (note.isPinned) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = "Pinned",
                        tint = Color(0xFFFFB400),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Text(
                text = note.content,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                color = Color(0xFF8A8A86),
                maxLines = 6,
                overflow = TextOverflow.Ellipsis
            )

            if (!note.tag.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF1A0908))
                        .border(1.dp, Color(0xFF3A1613), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = note.tag,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE5342A),
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}

// 2. WORK TAB
@Composable
fun WorkScreen(
    tasks: List<WorkTaskEntity>,
    onTaskClick: (WorkTaskEntity) -> Unit
) {
    val inProgress = tasks.filter { it.status == "In Progress" }
    val backlog = tasks.filter { it.status == "Backlog" }
    val done = tasks.filter { it.status == "Done" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (inProgress.isNotEmpty()) {
            item {
                SectionLabel(label = "In Progress", icon = Icons.Outlined.PlayCircle)
            }
            items(inProgress, key = { it.id }) { task ->
                WorkTaskCard(task = task, onClick = { onTaskClick(task) })
            }
        }

        if (backlog.isNotEmpty()) {
            item {
                SectionLabel(label = "Backlog", icon = Icons.Outlined.FormatListBulleted)
            }
            items(backlog, key = { it.id }) { task ->
                WorkTaskCard(task = task, onClick = { onTaskClick(task) })
            }
        }

        if (done.isNotEmpty()) {
            item {
                SectionLabel(label = "Done", icon = Icons.Outlined.CheckCircle)
            }
            items(done, key = { it.id }) { task ->
                WorkTaskCard(task = task, onClick = { onTaskClick(task) }, isDoneStyle = true)
            }
        }

        if (tasks.isEmpty()) {
            item {
                EmptyState(message = "No workflow backlog tasks found. Tap 'ADD A TASK' to get started!")
            }
        }
    }
}

@Composable
fun WorkTaskCard(task: WorkTaskEntity, onClick: () -> Unit, isDoneStyle: Boolean = false) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF141414))
            .border(1.dp, Color(0xFF262626), RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(14.dp)
            .testTag("work_item_${task.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1.5f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = task.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = Color.White,
                    textDecoration = if (isDoneStyle) TextDecoration.LineThrough else TextDecoration.None
                )
                Text(
                    text = task.descriptor,
                    fontSize = 10.5.sp,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFF4D4D4A)
                )
            }

            // Custom styled Material Badge matching mockup
            val badgeColor = when (task.priority) {
                "DUE TODAY" -> Color(0xFFE5342A)
                "DUE FRI" -> Color(0xFFFFB400)
                "DONE" -> Color(0xFF2FBF6E)
                else -> Color(0xFF8A8A86)
            }
            val borderBadge = if (task.priority == "DUE TODAY") Color(0xFF3A1613) else Color(0xFF2A2A2A)
            val bgBadge = if (task.priority == "DUE TODAY") Color(0xFF1A0908) else Color(0xFF1C1C1C)

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(bgBadge)
                    .border(1.dp, borderBadge, RoundedCornerShape(20.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = task.priority,
                    fontSize = 8.5.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

// 3. LISTS TAB
@Composable
fun ListsScreen(
    checklists: List<ChecklistEntity>,
    onListClick: (ChecklistEntity) -> Unit,
    onToggleItem: (ChecklistEntity, Int) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            SectionLabel(label = "Check-lists", icon = Icons.Outlined.CheckBox)
        }

        item {
            val leftLists = mutableListOf<ChecklistEntity>()
            val rightLists = mutableListOf<ChecklistEntity>()
            checklists.forEachIndexed { index, list ->
                if (index % 2 == 0) leftLists.add(list) else rightLists.add(list)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    leftLists.forEach { list ->
                        ChecklistCard(list = list, onTitleClick = { onListClick(list) }, onToggleItem = { onToggleItem(list, it) })
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rightLists.forEach { list ->
                        ChecklistCard(list = list, onTitleClick = { onListClick(list) }, onToggleItem = { onToggleItem(list, it) })
                    }
                }
            }
        }

        if (checklists.isEmpty()) {
            item {
                EmptyState(message = "No checklists available. Tap 'ADD A LIST' to define lists.")
            }
        }
    }
}

@Composable
fun ChecklistCard(
    list: ChecklistEntity,
    onTitleClick: () -> Unit,
    onToggleItem: (Int) -> Unit
) {
    val items = remember(list.itemsJson) { Converters().fromString(list.itemsJson) ?: emptyList() }
    val totalCount = items.size
    val doneCount = items.count { it.isDone }
    val progressPercent = if (totalCount > 0) (doneCount.toFloat() / totalCount.toFloat()) else 0f

    val isYellow = list.isYellow
    val containerBg = if (isYellow) Color(0xFFFFB400) else Color(0xFF141414)
    val contentColor = if (isYellow) Color(0xFF241A00) else Color.White
    val borderStrokeColor = if (isYellow) Color(0xFFFFB400) else Color(0xFF262626)
    val dimColor = if (isYellow) Color(0xFF8A6A1A) else Color(0xFF8A8A86)
    val faintColor = if (isYellow) Color(0xFF241A00).copy(alpha = 0.5f) else Color(0xFF4D4D4A)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(containerBg)
            .border(1.dp, borderStrokeColor, RoundedCornerShape(14.dp))
            .padding(14.dp)
            .testTag("checklist_item_${list.id}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Checklist Title
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onTitleClick() },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = list.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Default.EditNote,
                    contentDescription = "Edit list",
                    tint = dimColor,
                    modifier = Modifier.size(16.dp)
                )
            }

            // Items Check Grid
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items.take(8).forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleItem(index) }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (item.isDone) dimColor else faintColor)
                        )
                        Text(
                            text = item.text,
                            fontSize = 11.5.sp,
                            color = if (item.isDone) dimColor else contentColor,
                            textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (items.size > 8) {
                    Text(
                        "+ ${items.size - 8} more",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = dimColor
                    )
                }
            }

            // Red/Dark customized progress track
            if (totalCount > 0) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(faintColor)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressPercent)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(if (isYellow) Color(0xFF241A00) else Color(0xFFE5342A))
                        )
                    }
                }
            }
        }
    }
}

// 4. TO DOS TAB
@Composable
fun ToDosScreen(
    todos: List<TodoEntity>,
    onTodoClick: (TodoEntity) -> Unit,
    onToggleStatus: (TodoEntity) -> Unit
) {
    val current = todos.filter { !it.isLater }
    val later = todos.filter { it.isLater }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        item {
            SectionLabel(label = "To Dos Space", icon = Icons.Outlined.PlaylistAddCheck)
        }

        items(current, key = { it.id }) { todo ->
            TodoRowItem(
                todo = todo,
                onTextClick = { onTodoClick(todo) },
                onDotClick = { onToggleStatus(todo) }
            )
        }

        if (later.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "— later —",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF4D4D4A)
                    )
                }
            }

            items(later, key = { it.id }) { todo ->
                TodoRowItem(
                    todo = todo,
                    onTextClick = { onTodoClick(todo) },
                    onDotClick = { onToggleStatus(todo) }
                )
            }
        }

        if (todos.isEmpty()) {
            item {
                EmptyState(message = "Micro to-do list is empty. Tap 'ADD A TO DO' to append items.")
            }
        }
    }
}

@Composable
fun TodoRowItem(
    todo: TodoEntity,
    onTextClick: () -> Unit,
    onDotClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF141414))
            .border(1.dp, Color(0xFF262626), RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .testTag("todo_item_${todo.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = todo.text,
                fontSize = 12.5.sp,
                color = if (todo.status == "done") Color(0xFF4D4D4A) else Color.White,
                textDecoration = if (todo.status == "done") TextDecoration.LineThrough else TextDecoration.None,
                modifier = Modifier
                    .weight(1f)
                    .clickable { onTextClick() }
            )

            // Minimalist dot status clicker
            val dotColor = when (todo.status) {
                "done" -> Color(0xFF4D4D4A)
                "mid" -> Color(0xFFFFB400)
                else -> Color(0xFF2FBF6E)
            }

            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clickable { onDotClick() },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
        }
    }
}

// ================== SHARED REUSABLE COMPONENTS ==================

@Composable
fun SectionLabel(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF4D4D4A),
                modifier = Modifier.size(12.dp)
            )
        }
        Text(
            text = label.uppercase(),
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            letterSpacing = 1.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF4D4D4A)
        )
    }
}

@Composable
fun EmptyState(message: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Inbox,
            contentDescription = null,
            tint = Color(0xFF4D4D4A),
            modifier = Modifier.size(36.dp)
        )
        Text(
            text = message,
            color = Color(0xFF8A8A86),
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            modifier = Modifier.fillMaxWidth(),
            lineHeight = 18.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}
