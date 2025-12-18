package com.sudokugame.native.data.database

import androidx.room.TypeConverter
import com.sudokugame.native.domain.model.SudokuVariant
import com.sudokugame.native.domain.model.Difficulty
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString

class DatabaseConverters {
    
    @TypeConverter
    fun fromSudokuVariant(variant: SudokuVariant): String = variant.name
    
    @TypeConverter
    fun toSudokuVariant(variant: String): SudokuVariant = 
        SudokuVariant.valueOf(variant)
    
    @TypeConverter
    fun fromDifficulty(difficulty: Difficulty): String = difficulty.name
    
    @TypeConverter
    fun toDifficulty(difficulty: String): Difficulty = 
        Difficulty.valueOf(difficulty)
    
    @TypeConverter
    fun fromIntList(list: List<List<Int>>): String = 
        Json.encodeToString(list)
    
    @TypeConverter
    fun toIntList(json: String): List<List<Int>> = 
        Json.decodeFromString(json)
    
    @TypeConverter
    fun fromIntSet(set: Set<Int>): String = 
        Json.encodeToString(set.toList())
    
    @TypeConverter
    fun toIntSet(json: String): Set<Int> = 
        Json.decodeFromString<List<Int>>(json).toSet()
}