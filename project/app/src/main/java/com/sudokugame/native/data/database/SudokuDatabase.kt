package com.sudokugame.native.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.sudokugame.native.data.database.dao.GameDao
import com.sudokugame.native.data.database.dao.HistoryDao
import com.sudokugame.native.data.database.entity.GameEntity
import com.sudokugame.native.data.database.entity.HistoryEntity

@Database(
    entities = [GameEntity::class, HistoryEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(DatabaseConverters::class)
abstract class SudokuDatabase : RoomDatabase() {
    
    abstract fun gameDao(): GameDao
    abstract fun historyDao(): HistoryDao
    
    companion object {
        const val DATABASE_NAME = "sudoku_database"
        
        fun create(context: Context): SudokuDatabase {
            return Room.databaseBuilder(
                context,
                SudokuDatabase::class.java,
                DATABASE_NAME
            ).build()
        }
    }
}