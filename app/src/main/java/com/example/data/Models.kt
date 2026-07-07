package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val isPinned: Boolean = false,
    val tag: String? = null,
    val colorHex: String? = null, // Custom color hex representation
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "work_tasks")
data class WorkTaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val descriptor: String,
    val priority: String, // "DUE TODAY", "DUE FRI", "LOW", "DONE"
    val status: String, // "In Progress", "Backlog", "Done"
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "checklists")
data class ChecklistEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val itemsJson: String, // JSON serialized list of ChecklistItem
    val isYellow: Boolean = false, // Yellow custom background flag like prototype
    val colorHex: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

data class ChecklistItem(
    val text: String,
    val isDone: Boolean = false
)

@Entity(tableName = "todos")
data class TodoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val status: String, // "done", "mid", "pending"
    val isLater: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "trash")
data class TrashEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val itemType: String, // "note", "work_task", "checklist", "todo"
    val originalId: Int,
    val title: String, // UI title or content summary for display
    val contentJson: String,
    val deletedAt: Long = System.currentTimeMillis()
)

class Converters {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val listType = Types.newParameterizedType(List::class.java, ChecklistItem::class.java)
    private val adapter = moshi.adapter<List<ChecklistItem>>(listType)

    @TypeConverter
    fun fromString(value: String): List<ChecklistItem>? {
        return try {
            adapter.fromJson(value)
        } catch (e: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun fromList(list: List<ChecklistItem>): String {
        return adapter.toJson(list)
    }
}

data class BackupPayload(
    val notes: List<NoteEntity> = emptyList(),
    val workTasks: List<WorkTaskEntity> = emptyList(),
    val checklists: List<ChecklistEntity> = emptyList(),
    val todos: List<TodoEntity> = emptyList(),
    val trash: List<TrashEntity> = emptyList()
)
