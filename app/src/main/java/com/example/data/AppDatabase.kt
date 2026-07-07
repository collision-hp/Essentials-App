package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Notes
    @Query("SELECT * FROM notes ORDER BY isPinned DESC, timestamp DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity)

    @Delete
    suspend fun deleteNote(note: NoteEntity)

    // Work Tasks
    @Query("SELECT * FROM work_tasks ORDER BY timestamp DESC")
    fun getAllWorkTasks(): Flow<List<WorkTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkTask(task: WorkTaskEntity)

    @Delete
    suspend fun deleteWorkTask(task: WorkTaskEntity)

    // Checklists
    @Query("SELECT * FROM checklists ORDER BY timestamp DESC")
    fun getAllChecklists(): Flow<List<ChecklistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChecklist(checklist: ChecklistEntity)

    @Delete
    suspend fun deleteChecklist(checklist: ChecklistEntity)

    // Todos
    @Query("SELECT * FROM todos ORDER BY timestamp DESC")
    fun getAllTodos(): Flow<List<TodoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTodo(todo: TodoEntity)

    @Delete
    suspend fun deleteTodo(todo: TodoEntity)

    // Trash / Recycle Bin
    @Query("SELECT * FROM trash ORDER BY deletedAt DESC")
    fun getAllTrash(): Flow<List<TrashEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrash(trash: TrashEntity)

    @Delete
    suspend fun deleteTrash(trash: TrashEntity)

    @Query("DELETE FROM trash WHERE deletedAt < :cutoff")
    suspend fun deleteTrashOlderThan(cutoff: Long)

    @Query("DELETE FROM trash WHERE itemType = :itemType AND originalId = :originalId")
    suspend fun deleteTrashByOriginalId(itemType: String, originalId: Int)
}

@Database(
    entities = [
        NoteEntity::class,
        WorkTaskEntity::class,
        ChecklistEntity::class,
        TodoEntity::class,
        TrashEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "essentials_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class EssentialsRepository(private val appDao: AppDao) {
    val allNotes: Flow<List<NoteEntity>> = appDao.getAllNotes()
    val allWorkTasks: Flow<List<WorkTaskEntity>> = appDao.getAllWorkTasks()
    val allChecklists: Flow<List<ChecklistEntity>> = appDao.getAllChecklists()
    val allTodos: Flow<List<TodoEntity>> = appDao.getAllTodos()
    val allTrash: Flow<List<TrashEntity>> = appDao.getAllTrash()

    suspend fun insertNote(note: NoteEntity) = appDao.insertNote(note)
    suspend fun deleteNote(note: NoteEntity) = appDao.deleteNote(note)

    suspend fun insertWorkTask(task: WorkTaskEntity) = appDao.insertWorkTask(task)
    suspend fun deleteWorkTask(task: WorkTaskEntity) = appDao.deleteWorkTask(task)

    suspend fun insertChecklist(checklist: ChecklistEntity) = appDao.insertChecklist(checklist)
    suspend fun deleteChecklist(checklist: ChecklistEntity) = appDao.deleteChecklist(checklist)

    suspend fun insertTodo(todo: TodoEntity) = appDao.insertTodo(todo)
    suspend fun deleteTodo(todo: TodoEntity) = appDao.deleteTodo(todo)

    suspend fun insertTrash(trash: TrashEntity) = appDao.insertTrash(trash)
    suspend fun deleteTrash(trash: TrashEntity) = appDao.deleteTrash(trash)
    suspend fun deleteTrashOlderThan(cutoff: Long) = appDao.deleteTrashOlderThan(cutoff)
    suspend fun deleteTrashByOriginalId(itemType: String, originalId: Int) = appDao.deleteTrashByOriginalId(itemType, originalId)
}
