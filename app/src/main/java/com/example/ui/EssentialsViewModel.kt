package com.example.ui

import android.app.Application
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

    val notes: StateFlow<List<NoteEntity>>
    val workTasks: StateFlow<List<WorkTaskEntity>>
    val checklists: StateFlow<List<ChecklistEntity>>
    val todos: StateFlow<List<TodoEntity>>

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
                    priority = "DUE TODAY",
                    status = "In Progress"
                )
            )
            repository.insertWorkTask(
                WorkTaskEntity(
                    title = "Sprint Retro Notes",
                    descriptor = "Engineering · draft started",
                    priority = "DUE FRI",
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
    fun addNote(title: String, content: String, isPinned: Boolean, tag: String?, isGold: Boolean) {
        viewModelScope.launch {
            repository.insertNote(
                NoteEntity(
                    title = title,
                    content = content,
                    isPinned = isPinned,
                    tag = if (tag.isNullOrBlank()) null else tag.uppercase(),
                    colorHex = if (isGold) "#241a05" else "#141414"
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
            repository.deleteWorkTask(task)
        }
    }

    // --- Checklist operations ---
    fun addChecklist(title: String, itemsText: List<String>, isYellow: Boolean) {
        viewModelScope.launch {
            val items = itemsText.filter { it.isNotBlank() }.map { ChecklistItem(it, false) }
            repository.insertChecklist(
                ChecklistEntity(
                    title = title,
                    itemsJson = converters.fromList(items),
                    isYellow = isYellow
                )
            )
        }
    }

    fun deleteChecklist(checklist: ChecklistEntity) {
        viewModelScope.launch {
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

    fun clearAllData() {
        viewModelScope.launch {
            val db = AppDatabase.getDatabase(getApplication())
            db.clearAllTables()
            checkAndPrepopulate()
        }
    }
}
