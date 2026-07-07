package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.platform.LocalView
import android.view.WindowManager
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsAnimationCompat
import androidx.core.view.WindowInsetsCompat
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import com.example.data.*
import com.example.ui.EssentialsViewModel
import com.example.ui.KeepLikeEditor
import com.example.ui.rememberKeepTextFieldState
import com.example.ui.theme.MyApplicationTheme

data class NoteTheme(
    val id: String,
    val name: String,
    val hexCode: String,
    val backgroundColor: Color,
    val cardBackgroundBrush: Brush,
    val editorBackground: Color,
    val textColor: Color,
    val secondaryTextColor: Color,
    val accentColor: Color,
    val dotColor: Color
)

val noteThemes = listOf(
    NoteTheme(
        id = "default",
        name = "DEFAULT DARK",
        hexCode = "#141414",
        backgroundColor = Color(0xFF141414),
        cardBackgroundBrush = Brush.linearGradient(colors = listOf(Color(0xFF141414), Color(0xFF0F0F0F))),
        editorBackground = Color.Black,
        textColor = Color.White,
        secondaryTextColor = Color(0xFF8A8A86),
        accentColor = Color(0xFF262626),
        dotColor = Color(0xFF222222)
    ),
    NoteTheme(
        id = "gold",
        name = "GOLD / YELLOW",
        hexCode = "#241A05",
        backgroundColor = Color(0xFF241A05),
        cardBackgroundBrush = Brush.linearGradient(colors = listOf(Color(0xFF241A05), Color(0xFF1A1204))),
        editorBackground = Color(0xFF140F04),
        textColor = Color.White,
        secondaryTextColor = Color(0xFFFFB400).copy(alpha = 0.7f),
        accentColor = Color(0xFF3A2A06),
        dotColor = Color(0xFF2A200B)
    ),
    NoteTheme(
        id = "mint",
        name = "MINT",
        hexCode = "#1F3B2E",
        backgroundColor = Color(0xFF1F3B2E),
        cardBackgroundBrush = Brush.linearGradient(colors = listOf(Color(0xFF1F3B2E), Color(0xFF14271E))),
        editorBackground = Color(0xFF12241C),
        textColor = Color.White,
        secondaryTextColor = Color(0xFF86BFA4),
        accentColor = Color(0xFF2C5542),
        dotColor = Color(0xFF183025)
    ),
    NoteTheme(
        id = "peach",
        name = "PEACH",
        hexCode = "#3D2A1A",
        backgroundColor = Color(0xFF3D2A1A),
        cardBackgroundBrush = Brush.linearGradient(colors = listOf(Color(0xFF3D2A1A), Color(0xFF2B1C10))),
        editorBackground = Color(0xFF25190F),
        textColor = Color.White,
        secondaryTextColor = Color(0xFFD6A47E),
        accentColor = Color(0xFF5A3F27),
        dotColor = Color(0xFF2D1F13)
    ),
    NoteTheme(
        id = "sky",
        name = "SKY",
        hexCode = "#1A2E3D",
        backgroundColor = Color(0xFF1A2E3D),
        cardBackgroundBrush = Brush.linearGradient(colors = listOf(Color(0xFF1A2E3D), Color(0xFF11202B))),
        editorBackground = Color(0xFF101C25),
        textColor = Color.White,
        secondaryTextColor = Color(0xFF8BB5CE),
        accentColor = Color(0xFF29465B),
        dotColor = Color(0xFF142430)
    ),
    NoteTheme(
        id = "lilac",
        name = "LILAC",
        hexCode = "#2A1F3D",
        backgroundColor = Color(0xFF2A1F3D),
        cardBackgroundBrush = Brush.linearGradient(colors = listOf(Color(0xFF2A1F3D), Color(0xFF1B132B))),
        editorBackground = Color(0xFF191225),
        textColor = Color.White,
        secondaryTextColor = Color(0xFFBFAAD8),
        accentColor = Color(0xFF3F2F5B),
        dotColor = Color(0xFF1F172E)
    ),
    NoteTheme(
        id = "coral",
        name = "CORAL PINK",
        hexCode = "#3D1F24",
        backgroundColor = Color(0xFF3D1F24),
        cardBackgroundBrush = Brush.linearGradient(colors = listOf(Color(0xFF3D1F24), Color(0xFF2B1418))),
        editorBackground = Color(0xFF251215),
        textColor = Color.White,
        secondaryTextColor = Color(0xFFD3969F),
        accentColor = Color(0xFF5D2E36),
        dotColor = Color(0xFF2D161A)
    )
)

fun getNoteTheme(colorHex: String?): NoteTheme {
    return when (colorHex?.uppercase()) {
        "#241A05" -> noteThemes[1]
        "#1F3B2E" -> noteThemes[2]
        "#3D2A1A" -> noteThemes[3]
        "#1A2E3D" -> noteThemes[4]
        "#2A1F3D" -> noteThemes[5]
        "#3D1F24" -> noteThemes[6]
        else -> noteThemes[0]
    }
}

@Composable
fun rememberDialogInsets(decorView: android.view.View?): DialogInsets {
    val density = LocalDensity.current
    var statusBarHeight by remember { mutableStateOf(0.dp) }
    var bottomPadding by remember { mutableStateOf(0.dp) }

    DisposableEffect(decorView, density) {
        if (decorView == null) return@DisposableEffect onDispose {}

        val updateInsets = { insets: WindowInsetsCompat ->
            val statusBar = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            
            val sbHeightDp = with(density) { statusBar.top.toDp() }
            val bpHeightDp = with(density) { maxOf(systemBars.bottom, ime.bottom).toDp() }
            
            if (statusBarHeight != sbHeightDp) {
                statusBarHeight = sbHeightDp
            }
            if (bottomPadding != bpHeightDp) {
                bottomPadding = bpHeightDp
            }
        }

        val rootInsets = ViewCompat.getRootWindowInsets(decorView)
        if (rootInsets != null) {
            updateInsets(rootInsets)
        }

        ViewCompat.setOnApplyWindowInsetsListener(decorView) { _, insets ->
            updateInsets(insets)
            insets
        }

        val callback = object : WindowInsetsAnimationCompat.Callback(DISPATCH_MODE_STOP) {
            override fun onProgress(
                insets: WindowInsetsCompat,
                runningAnimations: MutableList<WindowInsetsAnimationCompat>
            ): WindowInsetsCompat {
                updateInsets(insets)
                return insets
            }
        }
        ViewCompat.setWindowInsetsAnimationCallback(decorView, callback)

        onDispose {
            ViewCompat.setOnApplyWindowInsetsListener(decorView, null)
            ViewCompat.setWindowInsetsAnimationCallback(decorView, null)
        }
    }

    return remember(statusBarHeight, bottomPadding) {
        DialogInsets(statusBarHeight, bottomPadding)
    }
}

data class DialogInsets(val statusBarHeight: Dp, val bottomPadding: Dp)

class MainActivity : ComponentActivity() {
    private val viewModel: EssentialsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme(darkTheme = true, dynamicColor = false) {
                val currentDensity = LocalDensity.current
                val customDensity = remember(currentDensity) {
                    Density(
                        density = currentDensity.density,
                        fontScale = currentDensity.fontScale.coerceIn(0.85f, 1.25f)
                    )
                }
                CompositionLocalProvider(LocalDensity provides customDensity) {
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
}

// Extension to scale DP sizes proportionally to the user's system font scaling
@Composable
fun Dp.scaled(): Dp {
    val fontScale = LocalDensity.current.fontScale
    return this * fontScale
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
    val trash by viewModel.trash.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(0) } // 0: Notes, 1: Work, 2: Lists, 3: To Dos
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

    var isEditMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<Int>()) }
    var showBulkDeleteConfirmationDialog by remember { mutableStateOf(false) }

    var showAboutDialog by remember { mutableStateOf(false) }
    var showRecycleBinDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    var showImportProgress by remember { mutableStateOf(false) }
    var showSuccessMessage by remember { mutableStateOf<String?>(null) }
    var showErrorMessage by remember { mutableStateOf<String?>(null) }
    var pendingBackupPayload by remember { mutableStateOf<BackupPayload?>(null) }
    var showImportConfirmDialog by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.exportBackupToUri(uri) { success ->
                if (success) {
                    showSuccessMessage = "Backup exported successfully!"
                } else {
                    showErrorMessage = "Failed to export backup."
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            showImportProgress = true
            viewModel.importBackupFromUri(uri) { payload ->
                showImportProgress = false
                if (payload != null) {
                    pendingBackupPayload = payload
                    showImportConfirmDialog = true
                } else {
                    showErrorMessage = "Invalid or corrupted backup file."
                }
            }
        }
    }

    var showDeleteConfirmationDialog by remember { mutableStateOf(false) }
    var pendingDeleteType by remember { mutableStateOf<String?>(null) }
    var pendingDeleteNote by remember { mutableStateOf<NoteEntity?>(null) }
    var pendingDeleteWorkTask by remember { mutableStateOf<WorkTaskEntity?>(null) }
    var pendingDeleteChecklist by remember { mutableStateOf<ChecklistEntity?>(null) }
    var pendingDeleteTodo by remember { mutableStateOf<TodoEntity?>(null) }

    val isBackHandlerEnabled = isSearchActive || isEditMode || activeTab != 0
    BackHandler(enabled = isBackHandlerEnabled) {
        if (isSearchActive) {
            isSearchActive = false
            searchQuery = ""
        } else if (isEditMode) {
            isEditMode = false
            selectedIds = emptySet()
        } else if (activeTab != 0) {
            activeTab = 0
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .dotGridBackground(),
        containerColor = Color.Transparent,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { snackbarData ->
                val isUndoAction = snackbarData.visuals.actionLabel != null
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 8.dp)
                        .navigationBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF0F0F0F))
                            .border(1.dp, Color(0xFF262626), RoundedCornerShape(16.dp))
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                tint = Color(0xFFE5342A),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = snackbarData.visuals.message,
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFFF5F5F0),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (isUndoAction) {
                            TextButton(
                                onClick = { snackbarData.performAction() },
                                modifier = Modifier
                                    .testTag("snackbar_action_button")
                                    .height(36.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Undo,
                                        contentDescription = null,
                                        tint = Color(0xFFE5342A),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = snackbarData.visuals.actionLabel?.uppercase() ?: "UNDO",
                                        color = Color(0xFFE5342A),
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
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
                    Box(
                        modifier = Modifier
                            .size(48.dp.scaled())
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF141414))
                            .border(1.dp, Color(0xFF2A2A2A), RoundedCornerShape(12.dp))
                            .clickable { showAboutDialog = true }
                            .testTag("about_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "About Essentials",
                            tint = Color(0xFF8A8A86),
                            modifier = Modifier.size(24.dp.scaled())
                        )
                    }

                    Spacer(modifier = Modifier.width(20.dp.scaled()))

                    // Centered pill acting as action descriptor
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp.scaled())
                            .background(Color(0xFF141414), RoundedCornerShape(24.dp))
                            .border(1.dp, Color(0xFF2A2A2A), RoundedCornerShape(24.dp))
                            .clickable {
                                if (isEditMode) {
                                    isEditMode = false
                                    selectedIds = emptySet()
                                } else {
                                    when (activeTab) {
                                        0 -> showAddNoteDialog = true
                                        1 -> showAddWorkDialog = true
                                        2 -> showAddListDialog = true
                                        3 -> showAddTodoDialog = true
                                    }
                                }
                            }
                            .testTag("action_pill"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isEditMode) {
                                if (selectedIds.isEmpty()) "SELECT ITEMS" else "${selectedIds.size} SELECTED"
                            } else {
                                when (activeTab) {
                                    0 -> "CREATE A NOTE"
                                    1 -> "ADD A TASK"
                                    2 -> "ADD A LIST"
                                    else -> "ADD A TO DO"
                                }
                            },
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            letterSpacing = 1.5.sp,
                            color = if (isEditMode && selectedIds.isNotEmpty()) Color(0xFFE5342A) else Color(0xFFAAAAAA)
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
            // Top App Bar Area / Search Input / Selection Mode
            if (isEditMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp.scaled())
                                .clip(CircleShape)
                                .background(Color(0xFF0F0F0F))
                                .border(1.dp, Color(0xFF262626), CircleShape)
                                .clickable {
                                    isEditMode = false
                                    selectedIds = emptySet()
                                }
                                .testTag("edit_mode_cancel_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Cancel Selection",
                                tint = Color(0xFF8A8A86),
                                modifier = Modifier.size(24.dp.scaled())
                            )
                        }
                        Text(
                            text = "${selectedIds.size} SELECTED",
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color(0xFFF5F5F0)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Select All Action
                        Box(
                            modifier = Modifier
                                .size(48.dp.scaled())
                                .clip(CircleShape)
                                .background(Color(0xFF0F0F0F))
                                .border(1.dp, Color(0xFF262626), CircleShape)
                                .clickable {
                                    val currentTabIds = when (activeTab) {
                                        0 -> notesFiltered.map { it.id }.toSet()
                                        1 -> workTasksFiltered.map { it.id }.toSet()
                                        2 -> checklistsFiltered.map { it.id }.toSet()
                                        3 -> todosFiltered.map { it.id }.toSet()
                                        else -> emptySet()
                                    }
                                    if (selectedIds.containsAll(currentTabIds) && currentTabIds.isNotEmpty()) {
                                        selectedIds = emptySet()
                                    } else {
                                        selectedIds = currentTabIds
                                    }
                                }
                                .testTag("edit_mode_select_all_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            val currentTabIds = when (activeTab) {
                                0 -> notesFiltered.map { it.id }.toSet()
                                1 -> workTasksFiltered.map { it.id }.toSet()
                                2 -> checklistsFiltered.map { it.id }.toSet()
                                3 -> todosFiltered.map { it.id }.toSet()
                                else -> emptySet()
                            }
                            val isAllSelected = currentTabIds.isNotEmpty() && selectedIds.containsAll(currentTabIds)
                            Icon(
                                imageVector = Icons.Default.SelectAll,
                                contentDescription = if (isAllSelected) "Deselect All" else "Select All",
                                tint = if (isAllSelected) Color(0xFFE5342A) else Color(0xFF8A8A86),
                                modifier = Modifier.size(24.dp.scaled())
                            )
                        }

                        // Delete Action
                        Box(
                            modifier = Modifier
                                .size(48.dp.scaled())
                                .clip(CircleShape)
                                .background(Color(0xFF0F0F0F))
                                .border(1.dp, Color(0xFFE5342A), CircleShape)
                                .clickable {
                                    if (selectedIds.isNotEmpty()) {
                                        showBulkDeleteConfirmationDialog = true
                                    }
                                }
                                .testTag("edit_mode_delete_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete Selected",
                                tint = Color(0xFFE5342A),
                                modifier = Modifier.size(24.dp.scaled())
                            )
                        }
                    }
                }
            } else if (isSearchActive) {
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
                                fontSize = 14.sp,
                                color = Color(0xFF8A8A86),
                                fontFamily = FontFamily.Monospace
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = Color(0xFFE5342A),
                                modifier = Modifier.size(18.dp.scaled())
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear Search",
                                        tint = Color(0xFF8A8A86),
                                        modifier = Modifier.size(18.dp.scaled())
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
                            fontSize = 14.sp,
                            fontFamily = FontFamily.Monospace
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp.scaled())
                    )

                    Box(
                        modifier = Modifier
                            .size(48.dp.scaled())
                            .clip(CircleShape)
                            .background(Color(0xFF0F0F0F))
                            .border(1.dp, Color(0xFF262626), CircleShape)
                            .clickable {
                                isSearchActive = false
                                searchQuery = ""
                            }
                            .testTag("close_search_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Search",
                            tint = Color(0xFF8A8A86),
                            modifier = Modifier.size(24.dp.scaled())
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
                            fontSize = 11.sp,
                            letterSpacing = 2.sp,
                            color = Color(0xFFE5342A)
                        )
                    }

                     Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp.scaled())
                                .clip(CircleShape)
                                .background(Color(0xFF0F0F0F))
                                .border(1.dp, Color(0xFF262626), CircleShape)
                                .clickable { isSearchActive = true }
                                .testTag("search_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = Color(0xFF8A8A86),
                                modifier = Modifier.size(24.dp.scaled())
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp.scaled())
                                .clip(CircleShape)
                                .background(Color(0xFF0F0F0F))
                                .border(1.dp, Color(0xFF262626), CircleShape)
                                .clickable { showRecycleBinDialog = true }
                                .testTag("recycle_bin_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Recycle Bin",
                                tint = Color(0xFF8A8A86),
                                modifier = Modifier.size(24.dp.scaled())
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp.scaled())
                                .clip(CircleShape)
                                .background(Color(0xFF0F0F0F))
                                .border(1.dp, Color(0xFF262626), CircleShape)
                                .clickable { showSettingsDialog = true }
                                .testTag("settings_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = Color(0xFF8A8A86),
                                modifier = Modifier.size(24.dp.scaled())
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
                            .clickable {
                                activeTab = index
                                isEditMode = false
                                selectedIds = emptySet()
                            }
                            .padding(vertical = 10.dp)
                            .testTag("tab_$index"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 15.sp,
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
                    val onToggleSelect: (Int) -> Unit = { id ->
                        if (selectedIds.contains(id)) {
                            selectedIds = selectedIds - id
                        } else {
                            selectedIds = selectedIds + id
                        }
                    }

                    val onLongSelect: (Int) -> Unit = { id ->
                        isEditMode = true
                        selectedIds = setOf(id)
                    }

                    when (targetTab) {
                        0 -> NotesScreen(
                            notes = notesFiltered,
                            onNoteClick = { editingNote = it },
                            isEditMode = isEditMode,
                            selectedIds = selectedIds,
                            onToggleSelect = onToggleSelect,
                            onLongSelect = onLongSelect
                        )
                        1 -> WorkScreen(
                            tasks = workTasksFiltered,
                            onTaskClick = { editingWorkTask = it },
                            isEditMode = isEditMode,
                            selectedIds = selectedIds,
                            onToggleSelect = onToggleSelect,
                            onLongSelect = onLongSelect
                        )
                        2 -> ListsScreen(
                            checklists = checklistsFiltered,
                            onListClick = { editingChecklist = it },
                            onToggleItem = { checklist, itemIndex ->
                                viewModel.toggleChecklistItem(checklist, itemIndex)
                            },
                            isEditMode = isEditMode,
                            selectedIds = selectedIds,
                            onToggleSelect = onToggleSelect,
                            onLongSelect = onLongSelect
                        )
                        3 -> ToDosScreen(
                            todos = todosFiltered,
                            onTodoClick = { editingTodo = it },
                            onToggleStatus = { viewModel.toggleTodoStatus(it) },
                            isEditMode = isEditMode,
                            selectedIds = selectedIds,
                            onToggleSelect = onToggleSelect,
                            onLongSelect = onLongSelect
                        )
                    }
                }
            }
        }
    }

    // Dialog: Settings (Backup & Restore)
    if (showSettingsDialog) {
        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = {
                Text(
                    "SETTINGS",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF5F5F0)
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        "BACKUP & RESTORE",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE5342A)
                    )
                    
                    // Export Backup Option
                    Button(
                        onClick = {
                            val sdf = java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", java.util.Locale.US)
                            val formattedDate = sdf.format(java.util.Date())
                            val fileName = "NotesApp_Backup_$formattedDate.json"
                            exportLauncher.launch(fileName)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF141414)),
                        border = BorderStroke(1.dp, Color(0xFF262626)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("export_backup_button")
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Upload,
                                contentDescription = null,
                                tint = Color(0xFFE5342A)
                            )
                            Column {
                                Text(
                                    "Export Backup",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF5F5F0)
                                )
                                Text(
                                    "Save your data to a JSON file",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = Color(0xFF8A8A86)
                                )
                            }
                        }
                    }

                    // Import Backup Option
                    Button(
                        onClick = {
                            importLauncher.launch(arrayOf("application/json", "application/octet-stream", "*/*"))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF141414)),
                        border = BorderStroke(1.dp, Color(0xFF262626)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("import_backup_button")
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                tint = Color(0xFFE5342A)
                            )
                            Column {
                                Text(
                                    "Import Backup",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFF5F5F0)
                                )
                                Text(
                                    "Restore your data from a JSON file",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = Color(0xFF8A8A86)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showSettingsDialog = false },
                    modifier = Modifier.testTag("close_settings_button")
                ) {
                    Text("CLOSE", color = Color(0xFF8A8A86), fontFamily = FontFamily.Monospace)
                }
            },
            containerColor = Color.Black,
            modifier = Modifier.border(1.dp, Color(0xFF262626), RoundedCornerShape(28.dp))
        )
    }

    // Dialog: Import Confirmation (Replace or Merge)
    if (showImportConfirmDialog && pendingBackupPayload != null) {
        val payload = pendingBackupPayload!!
        AlertDialog(
            onDismissRequest = {
                showImportConfirmDialog = false
                pendingBackupPayload = null
            },
            title = {
                Text(
                    "IMPORT DATA",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF5F5F0)
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "We found a valid backup file containing:",
                        color = Color(0xFFF5F5F0),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp
                    )
                    Text(
                        "- ${payload.notes?.size ?: 0} Notes\n" +
                        "- ${payload.workTasks?.size ?: 0} Work Tasks\n" +
                        "- ${payload.checklists?.size ?: 0} Checklists\n" +
                        "- ${payload.todos?.size ?: 0} To Dos\n" +
                        "- ${payload.trash?.size ?: 0} Trash Items",
                        color = Color(0xFF8A8A86),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                    Text(
                        "How would you like to restore this data?",
                        color = Color(0xFFF5F5F0),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            confirmButton = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(
                        onClick = {
                            showImportConfirmDialog = false
                            showImportProgress = true
                            viewModel.importBackup(payload, "MERGE") { success ->
                                showImportProgress = false
                                if (success) {
                                    showSuccessMessage = "Data merged successfully!"
                                } else {
                                    showErrorMessage = "Failed to import data."
                                }
                                pendingBackupPayload = null
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("confirm_merge_button")
                    ) {
                        Text("MERGE", color = Color(0xFFE5342A), fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }

                    TextButton(
                        onClick = {
                            showImportConfirmDialog = false
                            showImportProgress = true
                            viewModel.importBackup(payload, "REPLACE") { success ->
                                showImportProgress = false
                                if (success) {
                                    showSuccessMessage = "Data replaced successfully!"
                                } else {
                                    showErrorMessage = "Failed to import data."
                                }
                                pendingBackupPayload = null
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("confirm_replace_button")
                    ) {
                        Text("REPLACE", color = Color(0xFFE5342A), fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showImportConfirmDialog = false
                        pendingBackupPayload = null
                    },
                    modifier = Modifier.testTag("cancel_import_button")
                ) {
                    Text("CANCEL", color = Color(0xFF8A8A86), fontFamily = FontFamily.Monospace)
                }
            },
            containerColor = Color.Black,
            modifier = Modifier.border(1.dp, Color(0xFF262626), RoundedCornerShape(28.dp))
        )
    }

    // Dialog: Import Progress Indicator
    if (showImportProgress) {
        AlertDialog(
            onDismissRequest = {},
            title = {
                Text(
                    "IMPORTING DATA",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF5F5F0)
                )
            },
            text = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                ) {
                    androidx.compose.material3.CircularProgressIndicator(color = Color(0xFFE5342A))
                    Text(
                        "Restoring items into database...",
                        color = Color(0xFF8A8A86),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp
                    )
                }
            },
            confirmButton = {},
            containerColor = Color.Black,
            modifier = Modifier.border(1.dp, Color(0xFF262626), RoundedCornerShape(28.dp))
        )
    }

    // Dialog: Success Confirm
    if (showSuccessMessage != null) {
        AlertDialog(
            onDismissRequest = { showSuccessMessage = null },
            title = {
                Text(
                    "SUCCESS",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF00FF00)
                )
            },
            text = {
                Text(
                    showSuccessMessage!!,
                    color = Color(0xFFF5F5F0),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { showSuccessMessage = null },
                    modifier = Modifier.testTag("success_confirm_button")
                ) {
                    Text("OK", color = Color(0xFFE5342A), fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = Color.Black,
            modifier = Modifier.border(1.dp, Color(0xFF262626), RoundedCornerShape(28.dp))
        )
    }

    // Dialog: Error Confirm
    if (showErrorMessage != null) {
        AlertDialog(
            onDismissRequest = { showErrorMessage = null },
            title = {
                Text(
                    "ERROR",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE5342A)
                )
            },
            text = {
                Text(
                    showErrorMessage!!,
                    color = Color(0xFFF5F5F0),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { showErrorMessage = null },
                    modifier = Modifier.testTag("error_confirm_button")
                ) {
                    Text("OK", color = Color(0xFFE5342A), fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                }
            },
            containerColor = Color.Black,
            modifier = Modifier.border(1.dp, Color(0xFF262626), RoundedCornerShape(28.dp))
        )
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

    // Dialog: Bulk Delete Confirmation
    if (showBulkDeleteConfirmationDialog) {
        AlertDialog(
            onDismissRequest = {
                showBulkDeleteConfirmationDialog = false
            },
            title = {
                Text(
                    "MOVE SELECTED TO RECYCLE BIN?",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF5F5F0)
                )
            },
            text = {
                Text(
                    "Do you want to move the selected ${selectedIds.size} item(s) to the recycle bin? They will be automatically deleted permanently after 10 days.",
                    color = Color(0xFF8A8A86),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val idsToMove = selectedIds
                        selectedIds = emptySet()
                        isEditMode = false
                        showBulkDeleteConfirmationDialog = false

                        if (idsToMove.isNotEmpty()) {
                            when (activeTab) {
                                0 -> {
                                    notes.filter { it.id in idsToMove }.forEach {
                                        viewModel.deleteNote(it)
                                    }
                                }
                                1 -> {
                                    workTasks.filter { it.id in idsToMove }.forEach {
                                        viewModel.deleteWorkTask(it)
                                    }
                                }
                                2 -> {
                                    checklists.filter { it.id in idsToMove }.forEach {
                                        viewModel.deleteChecklist(it)
                                    }
                                }
                                3 -> {
                                    todos.filter { it.id in idsToMove }.forEach {
                                        viewModel.deleteTodo(it)
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier.testTag("confirm_bulk_delete_button")
                ) {
                    Text("MOVE TO BIN", color = Color(0xFFE5342A), fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showBulkDeleteConfirmationDialog = false
                    },
                    modifier = Modifier.testTag("cancel_bulk_delete_button")
                ) {
                    Text("CANCEL", color = Color(0xFF8A8A86), fontFamily = FontFamily.Monospace)
                }
            },
            containerColor = Color(0xFF0F0F0F),
            shape = RoundedCornerShape(20.dp)
        )
    }

    // Dialog: Delete Confirmation
    if (showDeleteConfirmationDialog) {
        AlertDialog(
            onDismissRequest = {
                showDeleteConfirmationDialog = false
                pendingDeleteType = null
                pendingDeleteNote = null
                pendingDeleteWorkTask = null
                pendingDeleteChecklist = null
                pendingDeleteTodo = null
            },
            title = {
                Text(
                    "MOVE TO RECYCLE BIN?",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF5F5F0)
                )
            },
            text = {
                Text(
                    "Do you want to move this item to the recycle bin? It will be automatically deleted permanently after 10 days.",
                    color = Color(0xFF8A8A86),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        when (pendingDeleteType) {
                            "note" -> {
                                pendingDeleteNote?.let {
                                    viewModel.deleteNote(it)
                                    editingNote = null
                                    showAddNoteDialog = false
                                }
                            }
                            "work_task" -> {
                                pendingDeleteWorkTask?.let {
                                    viewModel.deleteWorkTask(it)
                                    editingWorkTask = null
                                    showAddWorkDialog = false
                                }
                            }
                            "checklist" -> {
                                pendingDeleteChecklist?.let {
                                    viewModel.deleteChecklist(it)
                                    editingChecklist = null
                                    showAddListDialog = false
                                }
                            }
                            "todo" -> {
                                pendingDeleteTodo?.let {
                                    viewModel.deleteTodo(it)
                                    editingTodo = null
                                    showAddTodoDialog = false
                                }
                            }
                        }
                        showDeleteConfirmationDialog = false
                        pendingDeleteType = null
                        pendingDeleteNote = null
                        pendingDeleteWorkTask = null
                        pendingDeleteChecklist = null
                        pendingDeleteTodo = null
                    },
                    modifier = Modifier.testTag("confirm_delete_button")
                ) {
                    Text("MOVE TO BIN", color = Color(0xFFE5342A), fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmationDialog = false
                        pendingDeleteType = null
                        pendingDeleteNote = null
                        pendingDeleteWorkTask = null
                        pendingDeleteChecklist = null
                        pendingDeleteTodo = null
                    },
                    modifier = Modifier.testTag("cancel_delete_button")
                ) {
                    Text("CANCEL", color = Color(0xFF8A8A86), fontFamily = FontFamily.Monospace)
                }
            },
            containerColor = Color(0xFF0F0F0F),
            titleContentColor = Color(0xFFF5F5F0),
            textContentColor = Color(0xFF8A8A86),
            modifier = Modifier.border(1.dp, Color(0xFF262626), RoundedCornerShape(28.dp))
        )
    }

    // Dialog: Recycle Bin
    if (showRecycleBinDialog) {
        var itemToRestore by remember { mutableStateOf<TrashEntity?>(null) }
        var itemToDeletePermanently by remember { mutableStateOf<TrashEntity?>(null) }
        var showEmptyBinConfirmation by remember { mutableStateOf(false) }

        Dialog(
            onDismissRequest = { showRecycleBinDialog = false },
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
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(20.dp)
                    ) {
                        // Header Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                NothingDotMatrixText(
                                    text = "RECYCLE BIN",
                                    dotColor = Color(0xFFF5F5F0),
                                    dotSize = 2.2.dp,
                                    spacing = 1.dp,
                                    charSpacing = 4.dp
                                )
                                Text(
                                    text = "AUTO-DELETES IN 10 DAYS",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    letterSpacing = 2.sp,
                                    color = Color(0xFFE5342A)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(48.dp.scaled())
                                    .clip(CircleShape)
                                    .background(Color(0xFF0F0F0F))
                                    .border(1.dp, Color(0xFF262626), CircleShape)
                                    .clickable { showRecycleBinDialog = false }
                                    .testTag("close_recycle_bin_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Close",
                                    tint = Color(0xFF8A8A86),
                                    modifier = Modifier.size(24.dp.scaled())
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        if (trash.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Empty",
                                        tint = Color(0xFF444444),
                                        modifier = Modifier.size(64.dp.scaled())
                                    )
                                    Text(
                                        text = "Recycle Bin is empty",
                                        fontFamily = FontFamily.Monospace,
                                        color = Color(0xFF8A8A86),
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        } else {
                            // Top actions
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                 TextButton(
                                     onClick = { showEmptyBinConfirmation = true },
                                     modifier = Modifier.testTag("empty_recycle_bin")
                                 ) {
                                     Row(
                                         horizontalArrangement = Arrangement.spacedBy(4.dp),
                                         verticalAlignment = Alignment.CenterVertically
                                     ) {
                                         Icon(
                                             imageVector = Icons.Default.Delete,
                                             contentDescription = "Empty Bin",
                                             tint = Color(0xFFE5342A),
                                             modifier = Modifier.size(16.dp.scaled())
                                         )
                                         Text(
                                             text = "EMPTY BIN",
                                             fontFamily = FontFamily.Monospace,
                                             fontWeight = FontWeight.Bold,
                                             fontSize = 12.sp,
                                             color = Color(0xFFE5342A)
                                         )
                                     }
                                 }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(trash) { item ->
                                    val daysLeft = 10 - ((System.currentTimeMillis() - item.deletedAt) / (24L * 60 * 60 * 1000)).toInt()
                                    val daysLeftText = if (daysLeft <= 1) "1 day remaining" else "$daysLeft days remaining"

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFF0F0F0F), RoundedCornerShape(16.dp))
                                            .border(1.dp, Color(0xFF262626), RoundedCornerShape(16.dp))
                                            .padding(16.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    // Type badge
                                                    Box(
                                                        modifier = Modifier
                                                            .background(Color(0xFF241a05), RoundedCornerShape(6.dp))
                                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(
                                                            text = item.itemType.uppercase(),
                                                            color = Color(0xFFE5A93C),
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            fontFamily = FontFamily.Monospace
                                                        )
                                                    }
                                                    // Days left alert
                                                    Text(
                                                        text = daysLeftText,
                                                        color = if (daysLeft <= 2) Color(0xFFE5342A) else Color(0xFF8A8A86),
                                                        fontSize = 11.sp,
                                                        fontFamily = FontFamily.Monospace
                                                    )
                                                }

                                                Spacer(modifier = Modifier.height(6.dp))

                                                Text(
                                                    text = item.title,
                                                    color = Color.White,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }

                                            Spacer(modifier = Modifier.width(8.dp))

                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                // Restore Button
                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp.scaled())
                                                        .clip(CircleShape)
                                                        .background(Color(0xFF1F1F1F))
                                                        .clickable { itemToRestore = item },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Undo,
                                                        contentDescription = "Restore",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(16.dp.scaled())
                                                    )
                                                }

                                                // Permanent Delete Button
                                                Box(
                                                    modifier = Modifier
                                                        .size(36.dp.scaled())
                                                        .clip(CircleShape)
                                                        .background(Color(0xFF2D1515))
                                                        .clickable { itemToDeletePermanently = item },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = "Delete Permanently",
                                                        tint = Color(0xFFE5342A),
                                                        modifier = Modifier.size(16.dp.scaled())
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (itemToRestore != null) {
            AlertDialog(
                onDismissRequest = { itemToRestore = null },
                title = {
                    Text(
                        "RESTORE ITEM?",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF5F5F0)
                    )
                },
                text = {
                    Text(
                        "Do you want to restore \"${itemToRestore?.title}\" back to your space?",
                        color = Color(0xFF8A8A86),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            itemToRestore?.let { viewModel.restoreTrash(it) }
                            itemToRestore = null
                        },
                        modifier = Modifier.testTag("confirm_restore_button")
                    ) {
                        Text("RESTORE", color = Color(0xFFE5A93C), fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { itemToRestore = null },
                        modifier = Modifier.testTag("cancel_restore_button")
                    ) {
                        Text("CANCEL", color = Color(0xFF8A8A86), fontFamily = FontFamily.Monospace)
                    }
                },
                containerColor = Color(0xFF0F0F0F),
                titleContentColor = Color(0xFFF5F5F0),
                textContentColor = Color(0xFF8A8A86),
                modifier = Modifier.border(1.dp, Color(0xFF262626), RoundedCornerShape(28.dp))
            )
        }

        if (itemToDeletePermanently != null) {
            AlertDialog(
                onDismissRequest = { itemToDeletePermanently = null },
                title = {
                    Text(
                        "DELETE PERMANENTLY?",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE5342A)
                    )
                },
                text = {
                    Text(
                        "Are you sure you want to permanently delete \"${itemToDeletePermanently?.title}\"? This action cannot be undone.",
                        color = Color(0xFF8A8A86),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            itemToDeletePermanently?.let { viewModel.deleteTrashPermanently(it) }
                            itemToDeletePermanently = null
                        },
                        modifier = Modifier.testTag("confirm_delete_permanent_button")
                    ) {
                        Text("DELETE", color = Color(0xFFE5342A), fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { itemToDeletePermanently = null },
                        modifier = Modifier.testTag("cancel_delete_permanent_button")
                    ) {
                        Text("CANCEL", color = Color(0xFF8A8A86), fontFamily = FontFamily.Monospace)
                    }
                },
                containerColor = Color(0xFF0F0F0F),
                titleContentColor = Color(0xFFF5F5F0),
                textContentColor = Color(0xFF8A8A86),
                modifier = Modifier.border(1.dp, Color(0xFF262626), RoundedCornerShape(28.dp))
            )
        }

        if (showEmptyBinConfirmation) {
            AlertDialog(
                onDismissRequest = { showEmptyBinConfirmation = false },
                title = {
                    Text(
                        "EMPTY RECYCLE BIN?",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE5342A)
                    )
                },
                text = {
                    Text(
                        "Are you sure you want to permanently delete all items from the recycle bin? This action cannot be undone.",
                        color = Color(0xFF8A8A86),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.emptyRecycleBin()
                            showEmptyBinConfirmation = false
                        },
                        modifier = Modifier.testTag("confirm_empty_bin_button")
                    ) {
                        Text("EMPTY BIN", color = Color(0xFFE5342A), fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showEmptyBinConfirmation = false },
                        modifier = Modifier.testTag("cancel_empty_bin_button")
                    ) {
                        Text("CANCEL", color = Color(0xFF8A8A86), fontFamily = FontFamily.Monospace)
                    }
                },
                containerColor = Color(0xFF0F0F0F),
                titleContentColor = Color(0xFFF5F5F0),
                textContentColor = Color(0xFF8A8A86),
                modifier = Modifier.border(1.dp, Color(0xFF262626), RoundedCornerShape(28.dp))
            )
        }
    }

    // --- DIALOGS FOR CREATION & EDITING ---

    // 1. NOTES DIALOG (Full-Screen Editor)
    if (showAddNoteDialog || editingNote != null) {
        val currentNote = editingNote
        var title by remember { mutableStateOf(currentNote?.title ?: "") }
        var content by remember { mutableStateOf(currentNote?.content ?: "") }
        var isPinned by remember { mutableStateOf(currentNote?.isPinned ?: false) }
        var tag by remember { mutableStateOf(currentNote?.tag ?: "") }
        var selectedColorHex by remember { mutableStateOf(currentNote?.colorHex ?: "#141414") }
        var showThemeSelectorDialog by remember { mutableStateOf(false) }
        val currentTheme = getNoteTheme(selectedColorHex)
        var showValidationPrompt by remember { mutableStateOf(false) }

        // Undo/Redo tracking
        data class NoteTextState(val title: String, val content: String, val tag: String)
        val history = remember { mutableStateListOf(NoteTextState(title, content, tag)) }
        var historyIndex by remember { mutableStateOf(0) }
        var isUndoingOrRedoing by remember { mutableStateOf(false) }

        val noteTitleState = rememberKeepTextFieldState(title) { title = it }
        val noteTagState = rememberKeepTextFieldState(tag) { tag = it }
        val noteContentState = rememberKeepTextFieldState(content) { content = it }

        val pushHistory = { t: String, c: String, tg: String ->
            if (!isUndoingOrRedoing) {
                val newState = NoteTextState(t, c, tg)
                if (historyIndex < history.size - 1) {
                    while (history.size - 1 > historyIndex) {
                        history.removeAt(history.size - 1)
                    }
                }
                if (history.isEmpty() || history[historyIndex] != newState) {
                    history.add(newState)
                    if (history.size > 100) {
                        history.removeAt(0)
                    } else {
                        historyIndex++
                    }
                }
            }
        }

        val handleUndo = {
            if (historyIndex > 0) {
                isUndoingOrRedoing = true
                historyIndex--
                val prev = history[historyIndex]
                title = prev.title
                content = prev.content
                tag = prev.tag
                isUndoingOrRedoing = false
            }
        }

        val handleRedo = {
            if (historyIndex < history.size - 1) {
                isUndoingOrRedoing = true
                historyIndex++
                val next = history[historyIndex]
                title = next.title
                content = next.content
                tag = next.tag
                isUndoingOrRedoing = false
            }
        }

        Dialog(
            onDismissRequest = {
                if (title.isBlank() && content.isNotBlank()) {
                    showValidationPrompt = true
                } else {
                    if (title.isNotBlank() || content.isNotBlank()) {
                        if (currentNote == null) {
                            viewModel.addNote(title, content, isPinned, tag, selectedColorHex)
                        } else {
                            viewModel.updateNote(
                                currentNote.copy(
                                    title = title,
                                    content = content,
                                    isPinned = isPinned,
                                    tag = if (tag.isBlank()) null else tag.uppercase(),
                                    colorHex = selectedColorHex
                                )
                            )
                        }
                    }
                    showAddNoteDialog = false
                    editingNote = null
                }
            },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            val dialogView = LocalView.current
            val window = remember(dialogView) { (dialogView.parent as? DialogWindowProvider)?.window }
            val decorView = remember(window) { window?.decorView }
            val dialogInsets = rememberDialogInsets(decorView)

            SideEffect {
                if (window != null) {
                    window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
                    window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT)
                    androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)
                }
            }
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = currentTheme.editorBackground
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .dotGridBackground(dotColor = currentTheme.dotColor)
                        .padding(top = dialogInsets.statusBarHeight, bottom = dialogInsets.bottomPadding)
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
                                    if (title.isBlank() && content.isNotBlank()) {
                                        showValidationPrompt = true
                                    } else {
                                        // Auto-save on back button
                                        if (title.isNotBlank() || content.isNotBlank()) {
                                            if (currentNote == null) {
                                                viewModel.addNote(title, content, isPinned, tag, selectedColorHex)
                                            } else {
                                                viewModel.updateNote(
                                                    currentNote.copy(
                                                        title = title,
                                                        content = content,
                                                        isPinned = isPinned,
                                                        tag = if (tag.isBlank()) null else tag.uppercase(),
                                                        colorHex = selectedColorHex
                                                    )
                                                )
                                            }
                                        }
                                        showAddNoteDialog = false
                                        editingNote = null
                                    }
                                },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Save and Close",
                                    tint = currentTheme.textColor
                                )
                            }

                            Text(
                                text = if (currentNote == null) "NEW NOTE" else "EDIT NOTE",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (currentTheme.id == "default" || currentTheme.id == "gold") Color(0xFFE5342A) else currentTheme.textColor,
                                fontSize = 14.sp
                            )

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Undo Button
                                val canUndo = historyIndex > 0
                                IconButton(
                                    onClick = handleUndo,
                                    enabled = canUndo,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Undo,
                                        contentDescription = "Undo",
                                        tint = if (canUndo) currentTheme.textColor else currentTheme.textColor.copy(alpha = 0.25f)
                                    )
                                }

                                // Redo Button
                                val canRedo = historyIndex < history.size - 1
                                IconButton(
                                    onClick = handleRedo,
                                    enabled = canRedo,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Redo,
                                        contentDescription = "Redo",
                                        tint = if (canRedo) currentTheme.textColor else currentTheme.textColor.copy(alpha = 0.25f)
                                    )
                                }

                                // Pin Note Toggle
                                IconButton(
                                    onClick = { isPinned = !isPinned },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                                        contentDescription = "Pin Note",
                                        tint = if (isPinned) Color(0xFFFFB400) else currentTheme.secondaryTextColor
                                    )
                                }

                                // Theme Selector Toggle
                                IconButton(
                                    onClick = { showThemeSelectorDialog = true },
                                    modifier = Modifier.size(40.dp).testTag("note_theme_palette_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Palette,
                                        contentDescription = "Select Theme",
                                        tint = if (selectedColorHex != "#141414") {
                                            if (currentTheme.id == "default" || currentTheme.id == "gold") Color(0xFFFFB400) else currentTheme.textColor
                                        } else {
                                            currentTheme.secondaryTextColor
                                        }
                                    )
                                }

                                // Delete Button
                                IconButton(
                                    onClick = {
                                        if (title.isBlank()) {
                                            if (currentNote != null) {
                                                viewModel.deleteNoteDirectly(currentNote)
                                            }
                                            showAddNoteDialog = false
                                            editingNote = null
                                        } else {
                                            if (currentNote != null) {
                                                pendingDeleteType = "note"
                                                pendingDeleteNote = currentNote
                                                showDeleteConfirmationDialog = true
                                            } else {
                                                viewModel.trashNewNote(title, content, isPinned, tag, selectedColorHex)
                                                showAddNoteDialog = false
                                                editingNote = null
                                            }
                                        }
                                    },
                                    modifier = Modifier.size(40.dp).testTag("delete_note_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete Note",
                                        tint = Color(0xFFE5342A)
                                    )
                                }
                            }
                        }

                        // Dialog: Note Theme Selector
                        if (showThemeSelectorDialog) {
                            AlertDialog(
                                onDismissRequest = { showThemeSelectorDialog = false },
                                title = {
                                    Text(
                                        "SELECT THEME",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFF5F5F0)
                                    )
                                },
                                text = {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                             text = "Choose a background color style for this note:",
                                             color = Color(0xFF8A8A86),
                                             fontFamily = FontFamily.Monospace,
                                             fontSize = 13.sp
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        LazyVerticalGrid(
                                            columns = GridCells.Fixed(2),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(240.dp)
                                        ) {
                                            items(noteThemes) { theme ->
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(50.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(theme.cardBackgroundBrush)
                                                        .border(
                                                            width = if (selectedColorHex == theme.hexCode) 2.dp else 1.dp,
                                                            color = if (selectedColorHex == theme.hexCode) Color.White else theme.accentColor,
                                                            shape = RoundedCornerShape(10.dp)
                                                        )
                                                        .clickable {
                                                            selectedColorHex = theme.hexCode
                                                            showThemeSelectorDialog = false
                                                        }
                                                        .padding(horizontal = 8.dp)
                                                        .testTag("theme_option_${theme.id}"),
                                                    contentAlignment = Alignment.CenterStart
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        // Small color indicator circle
                                                        Box(
                                                            modifier = Modifier
                                                                .size(12.dp)
                                                                .background(theme.textColor, CircleShape)
                                                                .border(1.dp, theme.accentColor, CircleShape),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            if (selectedColorHex == theme.hexCode) {
                                                                Icon(
                                                                    imageVector = Icons.Default.Check,
                                                                    contentDescription = "Selected",
                                                                    tint = theme.backgroundColor,
                                                                    modifier = Modifier.size(9.dp)
                                                                )
                                                            }
                                                        }
                                                        Text(
                                                            text = theme.name,
                                                             fontFamily = FontFamily.Monospace,
                                                             fontSize = 10.sp,
                                                             fontWeight = FontWeight.Bold,
                                                             color = theme.textColor,
                                                             maxLines = 1,
                                                             overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                },
                                confirmButton = {
                                    TextButton(
                                        onClick = { showThemeSelectorDialog = false },
                                        modifier = Modifier.testTag("close_theme_selector_button")
                                    ) {
                                        Text("CLOSE", color = Color(0xFF8A8A86), fontFamily = FontFamily.Monospace)
                                    }
                                },
                                containerColor = Color(0xFF0F0F0F),
                                titleContentColor = Color(0xFFF5F5F0),
                                textContentColor = Color(0xFF8A8A86),
                                modifier = Modifier.border(1.dp, Color(0xFF262626), RoundedCornerShape(28.dp))
                            )
                        }
                        val noteContentFocusRequester = remember { FocusRequester() }
                        val noteTitleFocusRequester = remember { FocusRequester() }

                        // Scrollable Container for Note Fields
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    noteContentFocusRequester.requestFocus()
                                }
                        ) {
                            // Title Text Field
                            KeepLikeEditor(
                                value = noteTitleState.value,
                                onValueChange = {
                                    noteTitleState.value = it
                                    pushHistory(it.text, content, tag)
                                },
                                placeholder = "Title",
                                singleLine = true,
                                focusRequester = noteTitleFocusRequester,
                                textStyle = LocalTextStyle.current.copy(
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = currentTheme.textColor
                                ),
                                placeholderStyle = LocalTextStyle.current.copy(
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = currentTheme.textColor.copy(alpha = 0.4f)
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "note_title_input"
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
                                    tint = if (currentTheme.id == "default" || currentTheme.id == "gold") Color(0xFFE5342A) else currentTheme.textColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                KeepLikeEditor(
                                    value = noteTagState.value,
                                    onValueChange = {
                                        noteTagState.value = it
                                        pushHistory(title, content, it.text)
                                    },
                                    placeholder = "Add label/tag (e.g. BRAINSTORM)",
                                    singleLine = true,
                                    textStyle = LocalTextStyle.current.copy(
                                        fontSize = 13.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = if (currentTheme.id == "default" || currentTheme.id == "gold") Color(0xFFE5342A) else currentTheme.textColor
                                    ),
                                    placeholderStyle = LocalTextStyle.current.copy(
                                        fontSize = 13.sp,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = currentTheme.textColor.copy(alpha = 0.4f)
                                    ),
                                    modifier = Modifier.weight(1f),
                                    testTag = "note_tag_input"
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Note Content Text Field (Multi-line, taking up remaining screen height)
                            KeepLikeEditor(
                                value = noteContentState.value,
                                onValueChange = {
                                    noteContentState.value = it
                                    pushHistory(title, it.text, tag)
                                },
                                placeholder = "Take a note...",
                                autoFocus = (currentNote == null),
                                focusRequester = noteContentFocusRequester,
                                textStyle = LocalTextStyle.current.copy(
                                    fontSize = 17.sp,
                                    lineHeight = 24.sp,
                                    color = currentTheme.textColor
                                ),
                                placeholderStyle = LocalTextStyle.current.copy(
                                    fontSize = 17.sp,
                                    color = currentTheme.secondaryTextColor
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "note_content_input"
                            )

                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }

                    if (showValidationPrompt) {
                        AlertDialog(
                            onDismissRequest = { showValidationPrompt = false },
                            title = {
                                Text(
                                    "TITLE REQUIRED",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE5342A)
                                )
                            },
                            text = {
                                Text(
                                    "Please mention the title to save the 'Note'",
                                    color = Color(0xFF8A8A86),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 14.sp
                                )
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = { showValidationPrompt = false },
                                    modifier = Modifier.testTag("dismiss_validation_prompt")
                                ) {
                                    Text("OK", color = Color(0xFFE5342A), fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                }
                            },
                            containerColor = Color(0xFF0F0F0F),
                            titleContentColor = Color(0xFFF5F5F0),
                            textContentColor = Color(0xFF8A8A86),
                            modifier = Modifier.border(1.dp, Color(0xFF262626), RoundedCornerShape(28.dp))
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
        var showValidationPrompt by remember { mutableStateOf(false) }

        // Undo/Redo tracking
        data class WorkTextState(val title: String, val descriptor: String)
        val history = remember { mutableStateListOf(WorkTextState(title, descriptor)) }
        var historyIndex by remember { mutableStateOf(0) }
        var isUndoingOrRedoing by remember { mutableStateOf(false) }

        val workTitleState = rememberKeepTextFieldState(title) { title = it }
        val workDescriptorState = rememberKeepTextFieldState(descriptor) { descriptor = it }

        val pushHistory = { t: String, d: String ->
            if (!isUndoingOrRedoing) {
                val newState = WorkTextState(t, d)
                if (historyIndex < history.size - 1) {
                    while (history.size - 1 > historyIndex) {
                        history.removeAt(history.size - 1)
                    }
                }
                if (history.isEmpty() || history[historyIndex] != newState) {
                    history.add(newState)
                    if (history.size > 100) {
                        history.removeAt(0)
                    } else {
                        historyIndex++
                    }
                }
            }
        }

        val handleUndo = {
            if (historyIndex > 0) {
                isUndoingOrRedoing = true
                historyIndex--
                val prev = history[historyIndex]
                title = prev.title
                descriptor = prev.descriptor
                isUndoingOrRedoing = false
            }
        }

        val handleRedo = {
            if (historyIndex < history.size - 1) {
                isUndoingOrRedoing = true
                historyIndex++
                val next = history[historyIndex]
                title = next.title
                descriptor = next.descriptor
                isUndoingOrRedoing = false
            }
        }

        Dialog(
            onDismissRequest = {
                if (title.isBlank() && descriptor.isNotBlank()) {
                    showValidationPrompt = true
                } else {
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
                }
            },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            val dialogView = LocalView.current
            val window = remember(dialogView) { (dialogView.parent as? DialogWindowProvider)?.window }
            val decorView = remember(window) { window?.decorView }
            val dialogInsets = rememberDialogInsets(decorView)

            SideEffect {
                if (window != null) {
                    window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
                    window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT)
                    androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)
                }
            }
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color.Black
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .dotGridBackground(dotColor = Color(0xFF222222))
                        .padding(top = dialogInsets.statusBarHeight, bottom = dialogInsets.bottomPadding)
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
                                    if (title.isBlank() && descriptor.isNotBlank()) {
                                        showValidationPrompt = true
                                    } else {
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
                                    }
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

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Undo Button
                                val canUndo = historyIndex > 0
                                IconButton(
                                    onClick = handleUndo,
                                    enabled = canUndo,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Undo,
                                        contentDescription = "Undo",
                                        tint = if (canUndo) Color.White else Color(0xFF444444)
                                    )
                                }

                                // Redo Button
                                val canRedo = historyIndex < history.size - 1
                                IconButton(
                                    onClick = handleRedo,
                                    enabled = canRedo,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Redo,
                                        contentDescription = "Redo",
                                        tint = if (canRedo) Color.White else Color(0xFF444444)
                                    )
                                }

                                // Delete Button
                                IconButton(
                                    onClick = {
                                        if (title.isBlank()) {
                                            if (currentTask != null) {
                                                viewModel.deleteWorkTaskDirectly(currentTask)
                                            }
                                            showAddWorkDialog = false
                                            editingWorkTask = null
                                        } else {
                                            if (currentTask != null) {
                                                pendingDeleteType = "work_task"
                                                pendingDeleteWorkTask = currentTask
                                                showDeleteConfirmationDialog = true
                                            } else {
                                                viewModel.trashNewWorkTask(title, descriptor, priority, status)
                                                showAddWorkDialog = false
                                                editingWorkTask = null
                                            }
                                        }
                                    },
                                    modifier = Modifier.size(40.dp).testTag("delete_work_task_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete Task",
                                        tint = Color(0xFFE5342A)
                                    )
                                }
                            }
                        }

                        val workDescriptorFocusRequester = remember { FocusRequester() }

                        // Scrollable Container for Work Task Fields
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    workDescriptorFocusRequester.requestFocus()
                                },
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Title Text Field
                            KeepLikeEditor(
                                value = workTitleState.value,
                                onValueChange = {
                                    workTitleState.value = it
                                    pushHistory(it.text, descriptor)
                                },
                                placeholder = "Task Title",
                                singleLine = true,
                                textStyle = LocalTextStyle.current.copy(
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.White
                                ),
                                placeholderStyle = LocalTextStyle.current.copy(
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFF555550)
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "work_title_input"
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
                                KeepLikeEditor(
                                    value = workDescriptorState.value,
                                    onValueChange = {
                                        workDescriptorState.value = it
                                        pushHistory(title, it.text)
                                    },
                                    placeholder = "Metadata / context (e.g. Design · 2 steps left)",
                                    singleLine = true,
                                    autoFocus = (currentTask == null),
                                    focusRequester = workDescriptorFocusRequester,
                                    textStyle = LocalTextStyle.current.copy(
                                        fontSize = 14.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color(0xFF8A8A86)
                                    ),
                                    placeholderStyle = LocalTextStyle.current.copy(
                                        fontSize = 14.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color(0xFF555550)
                                    ),
                                    modifier = Modifier.weight(1f),
                                    testTag = "work_meta_input"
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
                                listOf("HIGH", "MEDIUM", "LOW", "DONE").forEach { p ->
                                    val isSelected = priority == p
                                    val selectionColor = when (p) {
                                        "HIGH" -> Color(0xFFE5342A) // Red
                                        "MEDIUM" -> Color(0xFFFFB400) // Yellow/Gold
                                        "DONE" -> Color(0xFF2FBF6E) // Green
                                        else -> Color(0xFF8A8A86) // Grey (LOW)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isSelected) selectionColor else Color(0xFF141414))
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) selectionColor else Color(0xFF2A2A2A),
                                                shape = RoundedCornerShape(12.dp)
                                            )
                                            .clickable { priority = p }
                                            .padding(vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            p,
                                            fontSize = 13.sp,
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
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color.Black else Color.White,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }

                    if (showValidationPrompt) {
                        AlertDialog(
                            onDismissRequest = { showValidationPrompt = false },
                            title = {
                                Text(
                                    "TITLE REQUIRED",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE5342A)
                                )
                            },
                            text = {
                                Text(
                                    "Please mention the title to save the 'Work Task'",
                                    color = Color(0xFF8A8A86),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 14.sp
                                )
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = { showValidationPrompt = false },
                                    modifier = Modifier.testTag("dismiss_validation_prompt")
                                ) {
                                    Text("OK", color = Color(0xFFE5342A), fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                }
                            },
                            containerColor = Color(0xFF0F0F0F),
                            titleContentColor = Color(0xFFF5F5F0),
                            textContentColor = Color(0xFF8A8A86),
                            modifier = Modifier.border(1.dp, Color(0xFF262626), RoundedCornerShape(28.dp))
                        )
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
        var selectedColorHex by remember { mutableStateOf(currentList?.colorHex ?: if (currentList?.isYellow == true) "#241A05" else "#141414") }
        var showThemeSelectorDialog by remember { mutableStateOf(false) }
        val currentTheme = getNoteTheme(selectedColorHex)
        var showValidationPrompt by remember { mutableStateOf(false) }

        // Undo/Redo tracking
        data class ChecklistTextState(val title: String, val itemsString: String)
        val history = remember { mutableStateListOf(ChecklistTextState(title, itemsString)) }
        var historyIndex by remember { mutableStateOf(0) }
        var isUndoingOrRedoing by remember { mutableStateOf(false) }

        val listTitleState = rememberKeepTextFieldState(title) { title = it }
        val listItemsState = rememberKeepTextFieldState(itemsString) { itemsString = it }

        val pushHistory = { t: String, i: String ->
            if (!isUndoingOrRedoing) {
                val newState = ChecklistTextState(t, i)
                if (historyIndex < history.size - 1) {
                    while (history.size - 1 > historyIndex) {
                        history.removeAt(history.size - 1)
                    }
                }
                if (history.isEmpty() || history[historyIndex] != newState) {
                    history.add(newState)
                    if (history.size > 100) {
                        history.removeAt(0)
                    } else {
                        historyIndex++
                    }
                }
            }
        }

        val handleUndo = {
            if (historyIndex > 0) {
                isUndoingOrRedoing = true
                historyIndex--
                val prev = history[historyIndex]
                title = prev.title
                itemsString = prev.itemsString
                isUndoingOrRedoing = false
            }
        }

        val handleRedo = {
            if (historyIndex < history.size - 1) {
                isUndoingOrRedoing = true
                historyIndex++
                val next = history[historyIndex]
                title = next.title
                itemsString = next.itemsString
                isUndoingOrRedoing = false
            }
        }

        Dialog(
            onDismissRequest = {
                if (title.isBlank() && itemsString.isNotBlank()) {
                    showValidationPrompt = true
                } else {
                    if (title.isNotBlank()) {
                        val splitItems = itemsString.split("\n").map { it.trim() }.filter { it.isNotBlank() }
                        if (currentList == null) {
                            viewModel.addChecklist(title, splitItems, isYellow, selectedColorHex)
                        } else {
                            val oldItems = Converters().fromString(currentList.itemsJson) ?: emptyList()
                            val updatedItems = splitItems.map { text ->
                                val oldMatch = oldItems.find { it.text == text }
                                ChecklistItem(text, oldMatch?.isDone ?: false)
                            }
                            viewModel.updateChecklistItems(currentList.copy(title = title, isYellow = isYellow, colorHex = selectedColorHex), updatedItems)
                        }
                    }
                    showAddListDialog = false
                    editingChecklist = null
                }
            },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            val dialogView = LocalView.current
            val window = remember(dialogView) { (dialogView.parent as? DialogWindowProvider)?.window }
            val decorView = remember(window) { window?.decorView }
            val dialogInsets = rememberDialogInsets(decorView)

            SideEffect {
                if (window != null) {
                    window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
                    window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT)
                    androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)
                }
            }
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = currentTheme.editorBackground
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .dotGridBackground(dotColor = currentTheme.dotColor)
                        .padding(top = dialogInsets.statusBarHeight, bottom = dialogInsets.bottomPadding)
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
                                    if (title.isBlank() && itemsString.isNotBlank()) {
                                        showValidationPrompt = true
                                    } else {
                                        if (title.isNotBlank()) {
                                            val splitItems = itemsString.split("\n").map { it.trim() }.filter { it.isNotBlank() }
                                            if (currentList == null) {
                                                viewModel.addChecklist(title, splitItems, isYellow, selectedColorHex)
                                            } else {
                                                val oldItems = Converters().fromString(currentList.itemsJson) ?: emptyList()
                                                val updatedItems = splitItems.map { text ->
                                                    val oldMatch = oldItems.find { it.text == text }
                                                    ChecklistItem(text, oldMatch?.isDone ?: false)
                                                }
                                                viewModel.updateChecklistItems(currentList.copy(title = title, isYellow = isYellow, colorHex = selectedColorHex), updatedItems)
                                            }
                                        }
                                        showAddListDialog = false
                                        editingChecklist = null
                                    }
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
                                // Undo Button
                                val canUndo = historyIndex > 0
                                IconButton(
                                    onClick = handleUndo,
                                    enabled = canUndo,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Undo,
                                        contentDescription = "Undo",
                                        tint = if (canUndo) Color.White else Color(0xFF444444)
                                    )
                                }

                                // Redo Button
                                val canRedo = historyIndex < history.size - 1
                                IconButton(
                                    onClick = handleRedo,
                                    enabled = canRedo,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Redo,
                                        contentDescription = "Redo",
                                        tint = if (canRedo) Color.White else Color(0xFF444444)
                                    )
                                }

                                // Yellow Theme Palette Toggle
                                IconButton(
                                    onClick = { showThemeSelectorDialog = true },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Palette,
                                        contentDescription = "Select Theme",
                                        tint = if (selectedColorHex != "#141414") {
                                            if (currentTheme.id == "default" || currentTheme.id == "gold") Color(0xFFFFB400) else currentTheme.textColor
                                        } else {
                                            currentTheme.secondaryTextColor
                                        }
                                    )
                                }

                                // Delete Button
                                IconButton(
                                    onClick = {
                                        if (title.isBlank()) {
                                            if (currentList != null) {
                                                viewModel.deleteChecklistDirectly(currentList)
                                            }
                                            showAddListDialog = false
                                            editingChecklist = null
                                        } else {
                                            if (currentList != null) {
                                                pendingDeleteType = "checklist"
                                                pendingDeleteChecklist = currentList
                                                showDeleteConfirmationDialog = true
                                            } else {
                                                val splitItems = itemsString.split("\n").map { it.trim() }.filter { it.isNotBlank() }
                                                viewModel.trashNewChecklist(title, splitItems, isYellow, selectedColorHex)
                                                showAddListDialog = false
                                                editingChecklist = null
                                            }
                                        }
                                    },
                                    modifier = Modifier.size(40.dp).testTag("delete_checklist_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete List",
                                        tint = Color(0xFFE5342A)
                                    )
                                }
                            }
                        }

                        val listItemsFocusRequester = remember { FocusRequester() }

                        // Scrollable Container for Checklist Fields
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    listItemsFocusRequester.requestFocus()
                                }
                        ) {
                            // Title Text Field
                            KeepLikeEditor(
                                value = listTitleState.value,
                                onValueChange = {
                                    listTitleState.value = it
                                    pushHistory(it.text, itemsString)
                                },
                                placeholder = "List Title",
                                singleLine = true,
                                textStyle = LocalTextStyle.current.copy(
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.White
                                ),
                                placeholderStyle = LocalTextStyle.current.copy(
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFF555550)
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "list_title_input"
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Checklist Items Text Field (Multi-line)
                            KeepLikeEditor(
                                value = listItemsState.value,
                                onValueChange = {
                                    listItemsState.value = it
                                    pushHistory(title, it.text)
                                },
                                placeholder = "Add items (one per line)...\ne.g.\nBuy groceries\nWalk the dog\nWorkout at 6pm",
                                autoFocus = (currentList == null),
                                focusRequester = listItemsFocusRequester,
                                textStyle = LocalTextStyle.current.copy(
                                    fontSize = 17.sp,
                                    lineHeight = 26.sp,
                                    color = Color(0xFFF5F5F0)
                                ),
                                placeholderStyle = LocalTextStyle.current.copy(
                                    fontSize = 17.sp,
                                    color = Color(0xFF8A8A86)
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "list_items_input"
                            )

                            Spacer(modifier = Modifier.height(24.dp))
                        }

                        // Dialog: Checklist Theme Selector
                        if (showThemeSelectorDialog) {
                            AlertDialog(
                                onDismissRequest = { showThemeSelectorDialog = false },
                                title = {
                                    Text(
                                        "SELECT THEME",
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFF5F5F0)
                                    )
                                },
                                text = {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                             text = "Choose a background color style for this list:",
                                             color = Color(0xFF8A8A86),
                                             fontFamily = FontFamily.Monospace,
                                             fontSize = 13.sp
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        LazyVerticalGrid(
                                            columns = GridCells.Fixed(2),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(240.dp)
                                        ) {
                                            items(noteThemes) { theme ->
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(50.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(theme.cardBackgroundBrush)
                                                        .border(
                                                            width = if (selectedColorHex == theme.hexCode) 2.dp else 1.dp,
                                                            color = if (selectedColorHex == theme.hexCode) Color.White else theme.accentColor,
                                                            shape = RoundedCornerShape(10.dp)
                                                        )
                                                        .clickable {
                                                            selectedColorHex = theme.hexCode
                                                            showThemeSelectorDialog = false
                                                        }
                                                        .padding(horizontal = 8.dp)
                                                        .testTag("checklist_theme_option_${theme.id}"),
                                                    contentAlignment = Alignment.CenterStart
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        // Small color indicator circle
                                                        Box(
                                                            modifier = Modifier
                                                                .size(12.dp)
                                                                .clip(CircleShape)
                                                                .background(theme.textColor)
                                                        )
                                                        Text(
                                                            text = theme.name,
                                                            color = theme.textColor,
                                                            fontFamily = FontFamily.Monospace,
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                },
                                confirmButton = {},
                                dismissButton = {
                                    TextButton(onClick = { showThemeSelectorDialog = false }) {
                                        Text("CANCEL", color = Color(0xFFE5342A), fontFamily = FontFamily.Monospace)
                                    }
                                },
                                containerColor = Color(0xFF0F0F0F),
                                titleContentColor = Color(0xFFF5F5F0),
                                textContentColor = Color(0xFF8A8A86),
                                modifier = Modifier.border(1.dp, Color(0xFF262626), RoundedCornerShape(28.dp))
                            )
                        }
                    }

                    if (showValidationPrompt) {
                        AlertDialog(
                            onDismissRequest = { showValidationPrompt = false },
                            title = {
                                Text(
                                    "TITLE REQUIRED",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE5342A)
                                )
                            },
                            text = {
                                Text(
                                    "Please mention the title to save the 'Checklist'",
                                    color = Color(0xFF8A8A86),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 14.sp
                                )
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = { showValidationPrompt = false },
                                    modifier = Modifier.testTag("dismiss_validation_prompt")
                                ) {
                                    Text("OK", color = Color(0xFFE5342A), fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                }
                            },
                            containerColor = Color(0xFF0F0F0F),
                            titleContentColor = Color(0xFFF5F5F0),
                            textContentColor = Color(0xFF8A8A86),
                            modifier = Modifier.border(1.dp, Color(0xFF262626), RoundedCornerShape(28.dp))
                        )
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
        var showValidationPrompt by remember { mutableStateOf(false) }

        // Undo/Redo tracking
        data class TodoTextState(val text: String)
        val history = remember { mutableStateListOf(TodoTextState(text)) }
        var historyIndex by remember { mutableStateOf(0) }
        var isUndoingOrRedoing by remember { mutableStateOf(false) }

        val todoTextState = rememberKeepTextFieldState(text) { text = it }

        val pushHistory = { t: String ->
            if (!isUndoingOrRedoing) {
                val newState = TodoTextState(t)
                if (historyIndex < history.size - 1) {
                    while (history.size - 1 > historyIndex) {
                        history.removeAt(history.size - 1)
                    }
                }
                if (history.isEmpty() || history[historyIndex] != newState) {
                    history.add(newState)
                    if (history.size > 100) {
                        history.removeAt(0)
                    } else {
                        historyIndex++
                    }
                }
            }
        }

        val handleUndo = {
            if (historyIndex > 0) {
                isUndoingOrRedoing = true
                historyIndex--
                val prev = history[historyIndex]
                text = prev.text
                isUndoingOrRedoing = false
            }
        }

        val handleRedo = {
            if (historyIndex < history.size - 1) {
                isUndoingOrRedoing = true
                historyIndex++
                val next = history[historyIndex]
                text = next.text
                isUndoingOrRedoing = false
            }
        }

        Dialog(
            onDismissRequest = {
                if (text.isBlank() && (status != "pending" || isLater || currentTodo != null)) {
                    showValidationPrompt = true
                } else {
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
                }
            },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            val dialogView = LocalView.current
            val window = remember(dialogView) { (dialogView.parent as? DialogWindowProvider)?.window }
            val decorView = remember(window) { window?.decorView }
            val dialogInsets = rememberDialogInsets(decorView)

            SideEffect {
                if (window != null) {
                    window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
                    window.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT)
                    androidx.core.view.WindowCompat.setDecorFitsSystemWindows(window, false)
                }
            }
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color.Black
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .dotGridBackground(dotColor = Color(0xFF222222))
                        .padding(top = dialogInsets.statusBarHeight, bottom = dialogInsets.bottomPadding)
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
                                    if (text.isBlank() && (status != "pending" || isLater || currentTodo != null)) {
                                        showValidationPrompt = true
                                    } else {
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
                                    }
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

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Undo Button
                                val canUndo = historyIndex > 0
                                IconButton(
                                    onClick = handleUndo,
                                    enabled = canUndo,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Undo,
                                        contentDescription = "Undo",
                                        tint = if (canUndo) Color.White else Color(0xFF444444)
                                    )
                                }

                                // Redo Button
                                val canRedo = historyIndex < history.size - 1
                                IconButton(
                                    onClick = handleRedo,
                                    enabled = canRedo,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Redo,
                                        contentDescription = "Redo",
                                        tint = if (canRedo) Color.White else Color(0xFF444444)
                                    )
                                }

                                // Delete Button
                                IconButton(
                                    onClick = {
                                        if (text.isBlank()) {
                                            if (currentTodo != null) {
                                                viewModel.deleteTodoDirectly(currentTodo)
                                            }
                                            showAddTodoDialog = false
                                            editingTodo = null
                                        } else {
                                            if (currentTodo != null) {
                                                pendingDeleteType = "todo"
                                                pendingDeleteTodo = currentTodo
                                                showDeleteConfirmationDialog = true
                                            } else {
                                                viewModel.trashNewTodo(text, status, isLater)
                                                showAddTodoDialog = false
                                                editingTodo = null
                                            }
                                        }
                                    },
                                    modifier = Modifier.size(40.dp).testTag("delete_todo_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete To Do",
                                        tint = Color(0xFFE5342A)
                                    )
                                }
                            }
                        }

                        val todoTextFocusRequester = remember { FocusRequester() }

                        // Scrollable Container for To Do Fields
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    todoTextFocusRequester.requestFocus()
                                },
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Text Description Field
                            KeepLikeEditor(
                                value = todoTextState.value,
                                onValueChange = {
                                    todoTextState.value = it
                                    pushHistory(it.text)
                                },
                                placeholder = "Task description",
                                autoFocus = (currentTodo == null),
                                focusRequester = todoTextFocusRequester,
                                textStyle = LocalTextStyle.current.copy(
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color.White
                                ),
                                placeholderStyle = LocalTextStyle.current.copy(
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFF555550)
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "todo_text_input"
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
                                            fontSize = 13.sp,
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

                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }

                    if (showValidationPrompt) {
                        AlertDialog(
                            onDismissRequest = { showValidationPrompt = false },
                            title = {
                                Text(
                                    "TITLE REQUIRED",
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFE5342A)
                                )
                            },
                            text = {
                                Text(
                                    "Please mention the title to save the 'To Do'",
                                    color = Color(0xFF8A8A86),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 14.sp
                                )
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = { showValidationPrompt = false },
                                    modifier = Modifier.testTag("dismiss_validation_prompt")
                                ) {
                                    Text("OK", color = Color(0xFFE5342A), fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                }
                            },
                            containerColor = Color(0xFF0F0F0F),
                            titleContentColor = Color(0xFFF5F5F0),
                            textContentColor = Color(0xFF8A8A86),
                            modifier = Modifier.border(1.dp, Color(0xFF262626), RoundedCornerShape(28.dp))
                        )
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
    onNoteClick: (NoteEntity) -> Unit,
    isEditMode: Boolean = false,
    selectedIds: Set<Int> = emptySet(),
    onToggleSelect: (Int) -> Unit = {},
    onLongSelect: (Int) -> Unit = {}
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
                SectionLabel(label = "📌 Pinned", icon = null)
            }
            item {
                NotesMasonryGrid(
                    notes = pinned,
                    onNoteClick = onNoteClick,
                    isEditMode = isEditMode,
                    selectedIds = selectedIds,
                    onToggleSelect = onToggleSelect,
                    onLongSelect = onLongSelect
                )
            }
        }

        if (unpinned.isNotEmpty()) {
            item {
                SectionLabel(label = "Others", icon = null)
            }
            item {
                NotesMasonryGrid(
                    notes = unpinned,
                    onNoteClick = onNoteClick,
                    isEditMode = isEditMode,
                    selectedIds = selectedIds,
                    onToggleSelect = onToggleSelect,
                    onLongSelect = onLongSelect
                )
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
fun NotesMasonryGrid(
    notes: List<NoteEntity>,
    onNoteClick: (NoteEntity) -> Unit,
    isEditMode: Boolean = false,
    selectedIds: Set<Int> = emptySet(),
    onToggleSelect: (Int) -> Unit = {},
    onLongSelect: (Int) -> Unit = {}
) {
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
                NoteCardItem(
                    note = note,
                    onClick = {
                        if (isEditMode) {
                            onToggleSelect(note.id)
                        } else {
                            onNoteClick(note)
                        }
                    },
                    isEditMode = isEditMode,
                    isSelected = selectedIds.contains(note.id),
                    onLongClick = { onLongSelect(note.id) }
                )
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rightNotes.forEach { note ->
                NoteCardItem(
                    note = note,
                    onClick = {
                        if (isEditMode) {
                            onToggleSelect(note.id)
                        } else {
                            onNoteClick(note)
                        }
                    },
                    isEditMode = isEditMode,
                    isSelected = selectedIds.contains(note.id),
                    onLongClick = { onLongSelect(note.id) }
                )
            }
        }
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
fun NoteCardItem(
    note: NoteEntity,
    onClick: () -> Unit,
    isEditMode: Boolean = false,
    isSelected: Boolean = false,
    onLongClick: (() -> Unit)? = null
) {
    val theme = getNoteTheme(note.colorHex)
    val cardBackground = theme.cardBackgroundBrush
    val borderColor = if (isEditMode && isSelected) Color(0xFFE5342A) else theme.accentColor
    val borderWidth = if (isEditMode && isSelected) 2.dp else 1.dp
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(cardBackground)
            .border(borderWidth, borderColor, RoundedCornerShape(14.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick?.let {
                    {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        it()
                    }
                }
            )
            .padding(12.dp)
            .testTag("note_item_${note.id}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isEditMode) {
                        // Custom Checkbox
                        Box(
                            modifier = Modifier
                                .size(16.dp.scaled())
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isSelected) Color(0xFFE5342A) else Color(0xFF141414))
                                .border(1.dp, if (isSelected) Color(0xFFE5342A) else Color(0xFF444444), RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = Color.Black,
                                    modifier = Modifier.size(12.dp.scaled())
                                )
                            }
                        }
                    }
                    Text(
                        text = note.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = theme.textColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (note.isPinned) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = "Pinned",
                        tint = if (theme.id == "default") Color(0xFFFFB400) else theme.textColor,
                        modifier = Modifier.size(14.dp.scaled())
                    )
                }
            }

            Text(
                text = note.content,
                fontSize = 11.5.sp,
                lineHeight = 16.sp,
                color = theme.secondaryTextColor,
                maxLines = 6,
                overflow = TextOverflow.Ellipsis
            )

            if (!note.tag.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (theme.id == "default" || theme.id == "gold") Color(0xFF1A0908) else theme.textColor.copy(alpha = 0.12f))
                        .border(1.dp, if (theme.id == "default" || theme.id == "gold") Color(0xFF3A1613) else theme.textColor.copy(alpha = 0.25f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = note.tag,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (theme.id == "default" || theme.id == "gold") Color(0xFFE5342A) else theme.textColor,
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
    onTaskClick: (WorkTaskEntity) -> Unit,
    isEditMode: Boolean = false,
    selectedIds: Set<Int> = emptySet(),
    onToggleSelect: (Int) -> Unit = {},
    onLongSelect: (Int) -> Unit = {}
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
                WorkTaskCard(
                    task = task,
                    onClick = {
                        if (isEditMode) {
                            onToggleSelect(task.id)
                        } else {
                            onTaskClick(task)
                        }
                    },
                    isEditMode = isEditMode,
                    isSelected = selectedIds.contains(task.id),
                    onLongClick = { onLongSelect(task.id) }
                )
            }
        }

        if (backlog.isNotEmpty()) {
            item {
                SectionLabel(label = "Backlog", icon = Icons.Outlined.FormatListBulleted)
            }
            items(backlog, key = { it.id }) { task ->
                WorkTaskCard(
                    task = task,
                    onClick = {
                        if (isEditMode) {
                            onToggleSelect(task.id)
                        } else {
                            onTaskClick(task)
                        }
                    },
                    isEditMode = isEditMode,
                    isSelected = selectedIds.contains(task.id),
                    onLongClick = { onLongSelect(task.id) }
                )
            }
        }

        if (done.isNotEmpty()) {
            item {
                SectionLabel(label = "Done", icon = Icons.Outlined.CheckCircle)
            }
            items(done, key = { it.id }) { task ->
                WorkTaskCard(
                    task = task,
                    onClick = {
                        if (isEditMode) {
                            onToggleSelect(task.id)
                        } else {
                            onTaskClick(task)
                        }
                    },
                    isDoneStyle = true,
                    isEditMode = isEditMode,
                    isSelected = selectedIds.contains(task.id),
                    onLongClick = { onLongSelect(task.id) }
                )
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
@OptIn(ExperimentalFoundationApi::class)
fun WorkTaskCard(
    task: WorkTaskEntity,
    onClick: () -> Unit,
    isDoneStyle: Boolean = false,
    isEditMode: Boolean = false,
    isSelected: Boolean = false,
    onLongClick: (() -> Unit)? = null
) {
    val borderColor = if (isEditMode && isSelected) Color(0xFFE5342A) else Color(0xFF262626)
    val borderWidth = if (isEditMode && isSelected) 2.dp else 1.dp
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF141414))
            .border(borderWidth, borderColor, RoundedCornerShape(14.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick?.let {
                    {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        it()
                    }
                }
            )
            .padding(14.dp)
            .testTag("work_item_${task.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1.5f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isEditMode) {
                    // Custom Checkbox
                    Box(
                        modifier = Modifier
                            .size(16.dp.scaled())
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (isSelected) Color(0xFFE5342A) else Color(0xFF1F1F1F))
                            .border(1.dp, if (isSelected) Color(0xFFE5342A) else Color(0xFF444444), RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = Color.Black,
                                modifier = Modifier.size(12.dp.scaled())
                            )
                        }
                    }
                }

                Column(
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
            }

            // Custom styled Material Badge matching mockup
            val badgeColor = when (task.priority) {
                "HIGH" -> Color(0xFFE5342A)
                "MEDIUM" -> Color(0xFFFFB400)
                "DONE" -> Color(0xFF2FBF6E)
                else -> Color(0xFF8A8A86)
            }
            val borderBadge = when (task.priority) {
                "HIGH" -> Color(0xFF3A1613)
                "MEDIUM" -> Color(0xFF3A2E13)
                "DONE" -> Color(0xFF133A22)
                else -> Color(0xFF2A2A2A)
            }
            val bgBadge = when (task.priority) {
                "HIGH" -> Color(0xFF1A0908)
                "MEDIUM" -> Color(0xFF1A1508)
                "DONE" -> Color(0xFF081A0F)
                else -> Color(0xFF1C1C1C)
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(bgBadge)
                    .border(1.dp, borderBadge, RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = task.priority,
                    fontSize = 11.sp,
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
    onToggleItem: (ChecklistEntity, Int) -> Unit,
    isEditMode: Boolean = false,
    selectedIds: Set<Int> = emptySet(),
    onToggleSelect: (Int) -> Unit = {},
    onLongSelect: (Int) -> Unit = {}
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
                        ChecklistCard(
                            list = list,
                            onTitleClick = { onListClick(list) },
                            onToggleItem = { onToggleItem(list, it) },
                            isEditMode = isEditMode,
                            isSelected = selectedIds.contains(list.id),
                            onToggleSelect = { onToggleSelect(list.id) },
                            onLongClick = { onLongSelect(list.id) }
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rightLists.forEach { list ->
                        ChecklistCard(
                            list = list,
                            onTitleClick = { onListClick(list) },
                            onToggleItem = { onToggleItem(list, it) },
                            isEditMode = isEditMode,
                            isSelected = selectedIds.contains(list.id),
                            onToggleSelect = { onToggleSelect(list.id) },
                            onLongClick = { onLongSelect(list.id) }
                        )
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChecklistCard(
    list: ChecklistEntity,
    onTitleClick: () -> Unit,
    onToggleItem: (Int) -> Unit,
    isEditMode: Boolean = false,
    isSelected: Boolean = false,
    onToggleSelect: () -> Unit = {},
    onLongClick: (() -> Unit)? = null
) {
    val items = remember(list.itemsJson) { Converters().fromString(list.itemsJson) ?: emptyList() }
    val totalCount = items.size
    val doneCount = items.count { it.isDone }
    val progressPercent = if (totalCount > 0) (doneCount.toFloat() / totalCount.toFloat()) else 0f

    val theme = getNoteTheme(list.colorHex ?: if (list.isYellow) "#241A05" else "#141414")
    val cardBackground = theme.cardBackgroundBrush
    val contentColor = theme.textColor
    val borderStrokeColor = if (isEditMode && isSelected) Color(0xFFE5342A) else theme.accentColor
    val borderWidth = if (isEditMode && isSelected) 2.dp else 1.dp
    val dimColor = theme.secondaryTextColor
    val faintColor = theme.secondaryTextColor.copy(alpha = 0.4f)
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(cardBackground)
            .border(borderWidth, borderStrokeColor, RoundedCornerShape(14.dp))
            .combinedClickable(
                onClick = {
                    if (isEditMode) {
                        onToggleSelect()
                    } else {
                        onTitleClick()
                    }
                },
                onLongClick = onLongClick?.let {
                    {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        it()
                    }
                }
            )
            .padding(14.dp)
            .testTag("checklist_item_${list.id}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Checklist Title
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isEditMode) {
                        // Custom Checkbox
                        Box(
                            modifier = Modifier
                                .size(16.dp.scaled())
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isSelected) Color(0xFFE5342A) else Color(0xFF141414))
                                .border(1.dp, if (isSelected) Color(0xFFE5342A) else Color(0xFF444444), RoundedCornerShape(4.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = Color.Black,
                                    modifier = Modifier.size(12.dp.scaled())
                                )
                            }
                        }
                    }
                    Text(
                        text = list.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!isEditMode) {
                    Icon(
                        imageVector = Icons.Default.EditNote,
                        contentDescription = "Edit list",
                        tint = dimColor,
                        modifier = Modifier.size(26.dp.scaled())
                    )
                }
            }

            // Items Check Grid
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items.take(8).forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .let {
                                if (!isEditMode) {
                                    it.clickable { onToggleItem(index) }
                                } else {
                                    it
                                }
                            }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp.scaled())
                                .clip(CircleShape)
                                .background(if (item.isDone) dimColor else faintColor)
                        )
                        Text(
                            text = item.text,
                            fontSize = 13.sp,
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
                        fontSize = 11.sp,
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
                                .background(if (theme.id == "default") Color(0xFFE5342A) else theme.textColor)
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
    onToggleStatus: (TodoEntity) -> Unit,
    isEditMode: Boolean = false,
    selectedIds: Set<Int> = emptySet(),
    onToggleSelect: (Int) -> Unit = {},
    onLongSelect: (Int) -> Unit = {}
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
                onDotClick = { onToggleStatus(todo) },
                isEditMode = isEditMode,
                isSelected = selectedIds.contains(todo.id),
                onToggleSelect = { onToggleSelect(todo.id) },
                onLongClick = { onLongSelect(todo.id) }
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
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF8A8A86)
                    )
                }
            }

            items(later, key = { it.id }) { todo ->
                TodoRowItem(
                    todo = todo,
                    onTextClick = { onTodoClick(todo) },
                    onDotClick = { onToggleStatus(todo) },
                    isEditMode = isEditMode,
                    isSelected = selectedIds.contains(todo.id),
                    onToggleSelect = { onToggleSelect(todo.id) },
                    onLongClick = { onLongSelect(todo.id) }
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
@OptIn(ExperimentalFoundationApi::class)
fun TodoRowItem(
    todo: TodoEntity,
    onTextClick: () -> Unit,
    onDotClick: () -> Unit,
    isEditMode: Boolean = false,
    isSelected: Boolean = false,
    onToggleSelect: () -> Unit = {},
    onLongClick: (() -> Unit)? = null
) {
    val borderColor = if (isEditMode && isSelected) Color(0xFFE5342A) else Color(0xFF262626)
    val borderWidth = if (isEditMode && isSelected) 2.dp else 1.dp
    val haptic = LocalHapticFeedback.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF141414))
            .border(borderWidth, borderColor, RoundedCornerShape(14.dp))
            .combinedClickable(
                onClick = {
                    if (isEditMode) {
                        onToggleSelect()
                    } else {
                        onTextClick()
                    }
                },
                onLongClick = onLongClick?.let {
                    {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        it()
                    }
                }
            )
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .testTag("todo_item_${todo.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isEditMode) {
                    // Custom Checkbox
                    Box(
                        modifier = Modifier
                            .size(16.dp.scaled())
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (isSelected) Color(0xFFE5342A) else Color(0xFF1F1F1F))
                            .border(1.dp, if (isSelected) Color(0xFFE5342A) else Color(0xFF444444), RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Selected",
                                tint = Color.Black,
                                modifier = Modifier.size(12.dp.scaled())
                                )
                            }
                        }
                    }

                Text(
                    text = todo.text,
                    fontSize = 12.5.sp,
                    color = if (todo.status == "done") Color(0xFF4D4D4A) else Color.White,
                    textDecoration = if (todo.status == "done") TextDecoration.LineThrough else TextDecoration.None
                )
            }

            if (!isEditMode) {
                // Minimalist dot status clicker
                val dotColor = when (todo.status) {
                    "done" -> Color(0xFF4D4D4A)
                    "mid" -> Color(0xFFFFB400)
                    else -> Color(0xFF2FBF6E)
                }

                Box(
                    modifier = Modifier
                        .size(24.dp.scaled())
                        .clickable { onDotClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp.scaled())
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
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
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF8A8A86),
                modifier = Modifier.size(14.dp.scaled())
            )
        }
        Text(
            text = label.uppercase(),
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp,
            letterSpacing = 1.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF8A8A86)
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
            modifier = Modifier.size(36.dp.scaled())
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
