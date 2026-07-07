package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EssentialsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: EssentialsRepository
    private val converters = Converters()

    private val moshi = com.squareup.moshi.Moshi.Builder().add(com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory()).build()
    private val noteAdapter = moshi.adapter(NoteEntity::class.java)
    private val workTaskAdapter = moshi.adapter(WorkTaskEntity::class.java)
    private val checklistAdapter = moshi.adapter(ChecklistEntity::class.java)
    private val todoAdapter = moshi.adapter(TodoEntity::class.java)

    val notes: StateFlow<List<NoteEntity>>
    val workTasks: StateFlow<List<WorkTaskEntity>>
    val checklists: StateFlow<List<ChecklistEntity>>
    val todos: StateFlow<List<TodoEntity>>
    val trash: StateFlow<List<TrashEntity>>

    init {
        val db = AppDatabase.getDatabase(application)
        repository = EssentialsRepository(db.appDao())

        notes = repository.allNotes.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        workTasks = repository.allWorkTasks.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        checklists = repository.allChecklists.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        todos = repository.allTodos.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        trash = repository.allTrash.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Auto delete trash older than 10 days
        viewModelScope.launch {
            val cutoff = System.currentTimeMillis() - (10L * 24 * 60 * 60 * 1000)
            repository.deleteTrashOlderThan(cutoff)
        }

        // Prepopulate with prototype data on first launch
        viewModelScope.launch {
            checkAndPrepopulate()
        }
    }

    private suspend fun checkAndPrepopulate() {
        val existingNotes = repository.allNotes.first()
        if (existingNotes.isEmpty()) {
            // Notes Prepopulation
            repository.insertNote(
                NoteEntity(
                    title = "Quote of the Day",
                    content = "Hope your day is filled with little moments of joy — small things make the biggest impact.",
                    isPinned = true,
                    tag = "DAILY",
                    colorHex = "#241a05" // gold/amber background
                )
            )
            repository.insertNote(
                NoteEntity(
                    title = "Love Note",
                    content = "Just wanted to say I'm thinking of you. You've got this — take it one step at a time.",
                    isPinned = true,
                    tag = null,
                    colorHex = "#241a05" // gold/amber background
                )
            )
            repository.insertNote(
                NoteEntity(
                    title = "Poetry Time",
                    content = "The sky is painted in shades of blue today, reminding me of peaceful times.",
                    isPinned = false,
                    tag = null,
                    colorHex = "#141414" // standard dark surface
                )
            )
            repository.insertNote(
                NoteEntity(
                    title = "Life Like",
                    content = "Life is a bit like a dance — keep moving, even when the steps aren't perfect.",
                    isPinned = false,
                    tag = null,
                    colorHex = "#141414"
                )
            )
            repository.insertNote(
                NoteEntity(
                    title = "Ideas",
                    content = "The best ideas come when you least expect them. Stay curious.",
                    isPinned = false,
                    tag = "BRAINSTORM",
                    colorHex = "#141414"
                )
            )
            repository.insertNote(
                NoteEntity(
                    title = "Greetings",
                    content = "Wishing you a productive day. May your coffee be strong.",
                    isPinned = false,
                    tag = null,
                    colorHex = "#141414"
                )
            )
        }

        val existingWork = repository.allWorkTasks.first()
        if (existingWork.isEmpty()) {
            // Work Prepopulation
            repository.insertWorkTask(
                WorkTaskEntity(
                    title = "Q3 Client Deck",
                    descriptor = "Marketing · 3 slides left",
                    priority = "HIGH",
                    status = "In Progress"
                )
            )
            repository.insertWorkTask(
                WorkTaskEntity(
                    title = "Sprint Retro Notes",
                    descriptor = "Engineering · draft started",
                    priority = "MEDIUM",
                    status = "In Progress"
                )
            )
            repository.insertWorkTask(
                WorkTaskEntity(
                    title = "Vendor Contract Review",
                    descriptor = "Legal · not started",
                    priority = "LOW",
                    status = "Backlog"
                )
            )
            repository.insertWorkTask(
                WorkTaskEntity(
                    title = "Onboarding Guide Update",
                    descriptor = "HR · not started",
                    priority = "LOW",
                    status = "Backlog"
                )
            )
            repository.insertWorkTask(
                WorkTaskEntity(
                    title = "Weekly Standup Summary",
                    descriptor = "Ops · archived",
                    priority = "DONE",
                    status = "Done"
                )
            )
        }

        val existingChecklists = repository.allChecklists.first()
        if (existingChecklists.isEmpty()) {
            // Checklists Prepopulation
            val groceryItems = listOf(
                ChecklistItem("Milk", false),
                ChecklistItem("Eggs", false),
                ChecklistItem("Bread", true),
                ChecklistItem("Chicken breasts", true),
                ChecklistItem("Spinach", true),
                ChecklistItem("Bananas", true)
            )
            repository.insertChecklist(
                ChecklistEntity(
                    title = "Grocery Shopping",
                    itemsJson = converters.fromList(groceryItems),
                    isYellow = false
                )
            )

            val bakingItems = listOf(
                ChecklistItem("All-purpose flour", false),
                ChecklistItem("Sugar", false),
                ChecklistItem("Baking powder", false),
                ChecklistItem("Vanilla extract", false),
                ChecklistItem("Butter", true),
                ChecklistItem("Chocolate chips", true)
            )
            repository.insertChecklist(
                ChecklistEntity(
                    title = "Baking Essentials",
                    itemsJson = converters.fromList(bakingItems),
                    isYellow = false
                )
            )

            val healthyEating = listOf(
                ChecklistItem("Almond milk", false),
                ChecklistItem("Quinoa", false),
                ChecklistItem("Avocados", false),
                ChecklistItem("Kale", false),
                ChecklistItem("Sweet potatoes", false),
                ChecklistItem("Chia seeds", false)
            )
            repository.insertChecklist(
                ChecklistEntity(
                    title = "Healthy Eating",
                    itemsJson = converters.fromList(healthyEating),
                    isYellow = true
                )
            )

            val household = listOf(
                ChecklistItem("Dish soap", false),
                ChecklistItem("Paper towels", false),
                ChecklistItem("Laundry detergent", false),
                ChecklistItem("Trash bags", false),
                ChecklistItem("Sponges", false)
            )
            repository.insertChecklist(
                ChecklistEntity(
                    title = "Household Essentials",
                    itemsJson = converters.fromList(household),
                    isYellow = true
                )
            )

            val bbqs = listOf(
                ChecklistItem("Hamburger buns", false),
                ChecklistItem("Ground beef", true),
                ChecklistItem("Hot dogs", true),
                ChecklistItem("Ketchup", true),
                ChecklistItem("Mustard", true)
            )
            repository.insertChecklist(
                ChecklistEntity(
                    title = "Weekend BBQ",
                    itemsJson = converters.fromList(bbqs),
                    isYellow = false
                )
            )

            val ps5 = listOf(
                ChecklistItem("Shadow", false),
                ChecklistItem("Rain", false),
                ChecklistItem("TMNT", false),
                ChecklistItem("Cuphead", false),
                ChecklistItem("Astro", false),
                ChecklistItem("Shaolin", false)
            )
            repository.insertChecklist(
                ChecklistEntity(
                    title = "PS5 Games",
                    itemsJson = converters.fromList(ps5),
                    isYellow = true
                )
            )
        }

        val existingTodos = repository.allTodos.first()
        if (existingTodos.isEmpty()) {
            // Todos Prepopulation
            repository.insertTodo(TodoEntity(text = "Organize your workspace", status = "done", isLater = false))
            repository.insertTodo(TodoEntity(text = "Respond to any pending emails", status = "mid", isLater = false))
            repository.insertTodo(TodoEntity(text = "Make a to-do list for upcoming projects", status = "mid", isLater = false))
            repository.insertTodo(TodoEntity(text = "Research new marketing strategies", status = "pending", isLater = false))
            repository.insertTodo(TodoEntity(text = "Prepare social media posts", status = "pending", isLater = true))
            repository.insertTodo(TodoEntity(text = "Call the internet provider", status = "pending", isLater = true))
            repository.insertTodo(TodoEntity(text = "Draft a budget for the next quarter", status = "pending", isLater = true))
        }
    }

    // --- Notes operations ---
    fun addNote(title: String, content: String, isPinned: Boolean, tag: String?, colorHex: String) {
        viewModelScope.launch {
            repository.insertNote(
                NoteEntity(
                    title = title,
                    content = content,
                    isPinned = isPinned,
                    tag = if (tag.isNullOrBlank()) null else tag.uppercase(),
                    colorHex = colorHex
                )
            )
        }
    }

    fun updateNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.insertNote(note)
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            try {
                val json = noteAdapter.toJson(note)
                repository.insertTrash(
                    TrashEntity(
                        itemType = "note",
                        originalId = note.id,
                        title = note.title.ifBlank { "Untitled Note" },
                        contentJson = json
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
            repository.deleteNote(note)
        }
    }

    // --- Work Tasks operations ---
    fun addWorkTask(title: String, descriptor: String, priority: String, status: String) {
        viewModelScope.launch {
            repository.insertWorkTask(
                WorkTaskEntity(
                    title = title,
                    descriptor = descriptor,
                    priority = priority,
                    status = status
                )
            )
        }
    }

    fun updateWorkTask(task: WorkTaskEntity) {
        viewModelScope.launch {
            repository.insertWorkTask(task)
        }
    }

    fun deleteWorkTask(task: WorkTaskEntity) {
        viewModelScope.launch {
            try {
                val json = workTaskAdapter.toJson(task)
                repository.insertTrash(
                    TrashEntity(
                        itemType = "work_task",
                        originalId = task.id,
                        title = task.title.ifBlank { "Untitled Task" },
                        contentJson = json
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
            repository.deleteWorkTask(task)
        }
    }

    // --- Checklist operations ---
    fun addChecklist(title: String, itemsText: List<String>, isYellow: Boolean, colorHex: String? = null) {
        viewModelScope.launch {
            val items = itemsText.filter { it.isNotBlank() }.map { ChecklistItem(it, false) }
            repository.insertChecklist(
                ChecklistEntity(
                    title = title,
                    itemsJson = converters.fromList(items),
                    isYellow = isYellow,
                    colorHex = colorHex
                )
            )
        }
    }

    fun deleteChecklist(checklist: ChecklistEntity) {
        viewModelScope.launch {
            try {
                val json = checklistAdapter.toJson(checklist)
                repository.insertTrash(
                    TrashEntity(
                        itemType = "checklist",
                        originalId = checklist.id,
                        title = checklist.title.ifBlank { "Untitled Checklist" },
                        contentJson = json
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
            repository.deleteChecklist(checklist)
        }
    }

    fun toggleChecklistItem(checklist: ChecklistEntity, itemIndex: Int) {
        viewModelScope.launch {
            val items = converters.fromString(checklist.itemsJson)?.toMutableList() ?: mutableListOf()
            if (itemIndex in items.indices) {
                val item = items[itemIndex]
                items[itemIndex] = item.copy(isDone = !item.isDone)
                val updatedJson = converters.fromList(items)
                repository.insertChecklist(checklist.copy(itemsJson = updatedJson))
            }
        }
    }

    fun updateChecklistItems(checklist: ChecklistEntity, updatedItems: List<ChecklistItem>) {
        viewModelScope.launch {
            repository.insertChecklist(
                checklist.copy(itemsJson = converters.fromList(updatedItems))
            )
        }
    }

    fun updateChecklist(checklist: ChecklistEntity) {
        viewModelScope.launch {
            repository.insertChecklist(checklist)
        }
    }

    // --- Todos operations ---
    fun addTodo(text: String, status: String, isLater: Boolean) {
        viewModelScope.launch {
            repository.insertTodo(
                TodoEntity(
                    text = text,
                    status = status,
                    isLater = isLater
                )
            )
        }
    }

    fun updateTodo(todo: TodoEntity) {
        viewModelScope.launch {
            repository.insertTodo(todo)
        }
    }

    fun deleteTodo(todo: TodoEntity) {
        viewModelScope.launch {
            try {
                val json = todoAdapter.toJson(todo)
                repository.insertTrash(
                    TrashEntity(
                        itemType = "todo",
                        originalId = todo.id,
                        title = todo.text.ifBlank { "Untitled To Do" },
                        contentJson = json
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
            repository.deleteTodo(todo)
        }
    }

    fun toggleTodoStatus(todo: TodoEntity) {
        viewModelScope.launch {
            val nextStatus = when (todo.status) {
                "pending" -> "mid"
                "mid" -> "done"
                else -> "pending"
            }
            repository.insertTodo(todo.copy(status = nextStatus))
        }
    }

    // --- Direct Deletions & Unsaved Trashing operations ---
    fun deleteNoteDirectly(note: NoteEntity) {
        viewModelScope.launch {
            repository.deleteNote(note)
        }
    }

    fun deleteWorkTaskDirectly(task: WorkTaskEntity) {
        viewModelScope.launch {
            repository.deleteWorkTask(task)
        }
    }

    fun deleteChecklistDirectly(checklist: ChecklistEntity) {
        viewModelScope.launch {
            repository.deleteChecklist(checklist)
        }
    }

    fun deleteTodoDirectly(todo: TodoEntity) {
        viewModelScope.launch {
            repository.deleteTodo(todo)
        }
    }

    fun trashNewNote(title: String, content: String, isPinned: Boolean, tag: String, colorHex: String) {
        viewModelScope.launch {
            try {
                val note = NoteEntity(title = title, content = content, isPinned = isPinned, tag = if (tag.isBlank()) null else tag.uppercase(), colorHex = colorHex)
                val json = noteAdapter.toJson(note)
                repository.insertTrash(
                    TrashEntity(
                        itemType = "note",
                        originalId = 0,
                        title = note.title.ifBlank { "Untitled Note" },
                        contentJson = json
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun trashNewWorkTask(title: String, descriptor: String, priority: String, status: String) {
        viewModelScope.launch {
            try {
                val task = WorkTaskEntity(title = title, descriptor = descriptor, priority = priority, status = status)
                val json = workTaskAdapter.toJson(task)
                repository.insertTrash(
                    TrashEntity(
                        itemType = "work_task",
                        originalId = 0,
                        title = task.title.ifBlank { "Untitled Task" },
                        contentJson = json
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun trashNewChecklist(title: String, itemsText: List<String>, isYellow: Boolean, colorHex: String?) {
        viewModelScope.launch {
            try {
                val items = itemsText.filter { it.isNotBlank() }.map { ChecklistItem(it, false) }
                val checklist = ChecklistEntity(
                    title = title,
                    itemsJson = converters.fromList(items),
                    isYellow = isYellow,
                    colorHex = colorHex
                )
                val json = checklistAdapter.toJson(checklist)
                repository.insertTrash(
                    TrashEntity(
                        itemType = "checklist",
                        originalId = 0,
                        title = checklist.title.ifBlank { "Untitled Checklist" },
                        contentJson = json
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun trashNewTodo(text: String, status: String, isLater: Boolean) {
        viewModelScope.launch {
            try {
                val todo = TodoEntity(text = text, status = status, isLater = isLater)
                val json = todoAdapter.toJson(todo)
                repository.insertTrash(
                    TrashEntity(
                        itemType = "todo",
                        originalId = 0,
                        title = todo.text.ifBlank { "Untitled To Do" },
                        contentJson = json
                    )
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // --- Trash / Recycle Bin operations ---
    fun restoreTrash(trashEntity: TrashEntity) {
        viewModelScope.launch {
            try {
                when (trashEntity.itemType) {
                    "note" -> {
                        noteAdapter.fromJson(trashEntity.contentJson)?.let {
                            repository.insertNote(it)
                        }
                    }
                    "work_task" -> {
                        workTaskAdapter.fromJson(trashEntity.contentJson)?.let {
                            repository.insertWorkTask(it)
                        }
                    }
                    "checklist" -> {
                        checklistAdapter.fromJson(trashEntity.contentJson)?.let {
                            repository.insertChecklist(it)
                        }
                    }
                    "todo" -> {
                        todoAdapter.fromJson(trashEntity.contentJson)?.let {
                            repository.insertTodo(it)
                        }
                    }
                }
                repository.deleteTrash(trashEntity)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun deleteTrashPermanently(trashEntity: TrashEntity) {
        viewModelScope.launch {
            repository.deleteTrash(trashEntity)
        }
    }

    fun deleteTrashByOriginalId(itemType: String, originalId: Int) {
        viewModelScope.launch {
            repository.deleteTrashByOriginalId(itemType, originalId)
        }
    }

    fun emptyRecycleBin() {
        viewModelScope.launch {
            val allTrashList = repository.allTrash.first()
            for (item in allTrashList) {
                repository.deleteTrash(item)
            }
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            val db = AppDatabase.getDatabase(getApplication())
            db.clearAllTables()
            checkAndPrepopulate()
        }
    }

    // --- Backup & Restore ---
    fun getBackupJson(): String? {
        return try {
            val payload = BackupPayload(
                notes = notes.value,
                workTasks = workTasks.value,
                checklists = checklists.value,
                todos = todos.value,
                trash = trash.value
            )
            val adapter = moshi.adapter(BackupPayload::class.java)
            adapter.toJson(payload)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun exportBackupToUri(uri: Uri, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = try {
                val json = getBackupJson()
                if (json != null) {
                    getApplication<Application>().contentResolver.openOutputStream(uri)?.use { outputStream ->
                        outputStream.write(json.toByteArray(Charsets.UTF_8))
                    }
                    true
                } else {
                    false
                }
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
            onComplete(success)
        }
    }

    fun parseBackupJson(json: String): BackupPayload? {
        return try {
            if (!json.contains("notes") && !json.contains("workTasks") && !json.contains("checklists") && !json.contains("todos")) {
                return null
            }
            val adapter = moshi.adapter(BackupPayload::class.java)
            adapter.fromJson(json)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun importBackupFromUri(uri: Uri, onParsed: (BackupPayload?) -> Unit) {
        viewModelScope.launch {
            val payload = try {
                val json = getApplication<Application>().contentResolver.openInputStream(uri)?.use { inputStream ->
                    inputStream.bufferedReader().use { it.readText() }
                }
                if (json != null) {
                    parseBackupJson(json)
                } else {
                    null
                }
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
            onParsed(payload)
        }
    }

    fun importBackup(payload: BackupPayload, mode: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = try {
                if (mode == "REPLACE") {
                    val db = AppDatabase.getDatabase(getApplication())
                    db.clearAllTables()
                }

                // Insert all backup items. Using OnConflictStrategy.REPLACE ensures matching unique IDs update/overwrite as expected.
                payload.notes.forEach { repository.insertNote(it) }
                payload.workTasks.forEach { repository.insertWorkTask(it) }
                payload.checklists.forEach { repository.insertChecklist(it) }
                payload.todos.forEach { repository.insertTodo(it) }
                payload.trash.forEach { repository.insertTrash(it) }

                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
            onComplete(success)
        }
    }
}
