package com.sithum.rupeemanager.data

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "transactions")
data class FinanceTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val amountCents: Long,
    val category: String,
    val description: String,
    val dateMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "goals")
data class SavingsGoal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val targetCents: Long,
    val savedCents: Long = 0
)

@Entity(tableName = "settings")
data class FinanceSettings(
    @PrimaryKey val id: Int = 1,
    val openingBalanceCents: Long = 11_000_000L,
    val weeklyLimitCents: Long = 0L,
    val monthlyLimitCents: Long = 0L,
    @ColumnInfo(defaultValue = "'DARK'") val themeMode: String = "DARK"
)

@Entity(tableName = "todos")
data class TodoTask(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val notes: String = "",
    val dueDateMillis: Long? = null,
    val priority: String = "NORMAL",
    val isCompleted: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Dao
interface FinanceDao {
    @Query("SELECT * FROM transactions ORDER BY dateMillis DESC, id DESC")
    fun transactions(): Flow<List<FinanceTransaction>>

    @Query("SELECT * FROM goals ORDER BY id DESC")
    fun goals(): Flow<List<SavingsGoal>>

    @Query("SELECT * FROM settings WHERE id = 1")
    fun settings(): Flow<FinanceSettings?>

    @Query("SELECT * FROM todos ORDER BY isCompleted ASC, CASE priority WHEN 'HIGH' THEN 0 WHEN 'NORMAL' THEN 1 ELSE 2 END, dueDateMillis ASC, id DESC")
    fun todos(): Flow<List<TodoTask>>

    @Insert
    suspend fun addTransaction(item: FinanceTransaction)

    @Update
    suspend fun updateTransaction(item: FinanceTransaction)

    @Delete
    suspend fun deleteTransaction(item: FinanceTransaction)

    @Insert
    suspend fun addGoal(goal: SavingsGoal)

    @Update
    suspend fun updateGoal(goal: SavingsGoal)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSettings(settings: FinanceSettings)

    @Update
    suspend fun updateSettings(settings: FinanceSettings)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: FinanceSettings)

    @Insert
    suspend fun addTask(task: TodoTask)

    @Update
    suspend fun updateTask(task: TodoTask)

    @Delete
    suspend fun deleteTask(task: TodoTask)
}

@Database(
    entities = [FinanceTransaction::class, SavingsGoal::class, FinanceSettings::class, TodoTask::class],
    version = 2,
    exportSchema = false
)
abstract class FinanceDb : RoomDatabase() {
    abstract fun dao(): FinanceDao

    companion object {
        @Volatile private var INSTANCE: FinanceDb? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL(
                    "ALTER TABLE settings ADD COLUMN themeMode TEXT NOT NULL DEFAULT 'DARK'"
                )
                database.execSQL(
                    """CREATE TABLE IF NOT EXISTS todos (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        dueDateMillis INTEGER,
                        priority TEXT NOT NULL,
                        isCompleted INTEGER NOT NULL,
                        createdAtMillis INTEGER NOT NULL
                    )""".trimIndent()
                )
            }
        }

        fun get(context: Context): FinanceDb = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                FinanceDb::class.java,
                "rupee-finance.db"
            ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
        }
    }
}
