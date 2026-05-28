package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "questions")
data class Question(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String,
    val questionText: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctAnswer: String, // "A", "B", "C", "D"
    val explanation: String,
    val isFavorite: Boolean = false,
    val timesPresented: Int = 0,
    val timesCorrect: Int = 0,
    val lastUserAnswer: String? = null,
    val isWrong: Boolean = false
)
