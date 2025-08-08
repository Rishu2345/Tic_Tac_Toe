package com.example.tictactoe

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase


@Dao
interface HistoryDao{
    @Insert
    suspend fun setTheHistory(userGamesHistory: UserGamesHistory)

    @Query("Select * From gamingHistory")
    suspend fun getAllHistory():List<UserGamesHistory>

    @Query("Select * From gamingHistory ORDER BY id DESC LIMIT 5")
    suspend fun getFiveRecentHistory():List<UserGamesHistory>

    @Query("SELECT * FROM gamingHistory WHERE opponentName LIKE :prefix ||'%' " )
    suspend fun searchHistoryByName(prefix :String):List<UserGamesHistory>

}

@Database(entities = [UserGamesHistory::class], version = 1)
abstract class GameDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao

    companion object {
        @Volatile
        private var Instance: GameDatabase? = null

        fun getDatabase(context: Context): GameDatabase {
            return Instance ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GameDatabase::class.java,
                    "app_database"
                ).build()
                Instance = instance
                instance
            }
        }
    }
}