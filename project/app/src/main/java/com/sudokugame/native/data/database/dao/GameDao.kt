package com.sudokugame.native.data.database.dao

import androidx.room.*
import com.sudokugame.native.data.database.entity.GameEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    
    @Query("SELECT * FROM games WHERE id = :id")
    suspend fun getGame(id: Long): GameEntity?
    
    @Query("SELECT * FROM games ORDER BY createdAt DESC LIMIT 1")
    suspend fun getCurrentGame(): GameEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGame(game: GameEntity): Long
    
    @Update
    suspend fun updateGame(game: GameEntity)
    
    @Delete
    suspend fun deleteGame(game: GameEntity)
    
    @Query("DELETE FROM games WHERE id = :id")
    suspend fun deleteGameById(id: Long)
    
    @Query("SELECT * FROM games ORDER BY createdAt DESC")
    fun getAllGames(): Flow<List<GameEntity>>
}