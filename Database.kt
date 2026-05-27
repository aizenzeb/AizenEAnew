package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "mt5_accounts")
data class Mt5Account(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val loginNumber: String,
    val broker: String,
    val server: String,
    val leverage: String,
    val balance: Double = 100000.0,
    val equity: Double = 100000.0,
    val isCopyTarget: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_signals")
data class SavedSignal(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val symbol: String,
    val type: String, // "BUY" or "SELL"
    val timeframe: String, // "H4", "H1", "M15", "M5"
    val entryPrice: Double,
    val tp: Double,
    val sl: Double,
    val profitLoss: Double = 0.0,
    val status: String, // "PENDING", "ACTIVE", "TP_HIT", "SL_HIT"
    val narrative: String, // Confluence summary
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface Mt5AccountDao {
    @Query("SELECT * FROM mt5_accounts ORDER BY id DESC")
    fun getAllAccounts(): Flow<List<Mt5Account>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: Mt5Account)

    @Delete
    suspend fun deleteAccount(account: Mt5Account)

    @Query("UPDATE mt5_accounts SET balance = :balance, equity = :equity WHERE id = :id")
    suspend fun updateBalanceEquity(id: Int, balance: Double, equity: Double)
}

@Dao
interface SavedSignalDao {
    @Query("SELECT * FROM saved_signals ORDER BY timestamp DESC")
    fun getAllSignals(): Flow<List<SavedSignal>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSignal(signal: SavedSignal)

    @Update
    suspend fun updateSignal(signal: SavedSignal)

    @Query("DELETE FROM saved_signals")
    suspend fun clearAllSignals()
}

@Database(entities = [Mt5Account::class, SavedSignal::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mt5AccountDao(): Mt5AccountDao
    abstract fun savedSignalDao(): SavedSignalDao
}
