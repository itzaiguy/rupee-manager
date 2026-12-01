package com.sithum.rupeemanager.data

import android.content.Context
import androidx.room.*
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
    val monthlyLimitCents: Long = 0L
)

@Dao
interface FinanceDao {
    @Query("SELECT * FROM transactions ORDER BY dateMillis DESC, id DESC") fun transactions(): Flow<List<FinanceTransaction>>
    @Query("SELECT * FROM goals ORDER BY id DESC") fun goals(): Flow<List<SavingsGoal>>
    @Query("SELECT * FROM settings WHERE id = 1") fun settings(): Flow<FinanceSettings?>
    @Insert suspend fun addTransaction(item: FinanceTransaction)
    @Update suspend fun updateTransaction(item: FinanceTransaction)
    @Delete suspend fun deleteTransaction(item: FinanceTransaction)
    @Insert suspend fun addGoal(goal: SavingsGoal)
    @Update suspend fun updateGoal(goal: SavingsGoal)
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertSettings(settings: FinanceSettings)
    @Update suspend fun updateSettings(settings: FinanceSettings)
}

@Database(entities = [FinanceTransaction::class, SavingsGoal::class, FinanceSettings::class], version = 1, exportSchema = false)
abstract class FinanceDb : RoomDatabase() {
    abstract fun dao(): FinanceDao
    companion object {
        @Volatile private var INSTANCE: FinanceDb? = null
        fun get(context: Context): FinanceDb = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, FinanceDb::class.java, "rupee-finance.db").build().also { INSTANCE = it }
        }
    }
}
