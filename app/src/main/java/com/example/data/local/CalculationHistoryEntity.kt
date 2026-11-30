package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculation_history")
data class CalculationHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val operandsSerialized: String,
    val operationName: String,
    val operationSymbol: String,
    val base: Int,
    val resultValue: String,
    val isFavorite: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun operandsList(): List<String> =
        if (operandsSerialized.isEmpty()) emptyList() else operandsSerialized.split("|")
}
