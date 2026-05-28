package com.example.data

import kotlinx.coroutines.flow.Flow

class QuestionRepository(private val questionDao: QuestionDao) {
    val allQuestions: Flow<List<Question>> = questionDao.getAllQuestions()
    val wrongQuestions: Flow<List<Question>> = questionDao.getWrongQuestions()
    val favoriteQuestions: Flow<List<Question>> = questionDao.getFavoriteQuestions()

    fun getQuestionsByCategory(category: String): Flow<List<Question>> =
        questionDao.getQuestionsByCategory(category)

    suspend fun insert(question: Question) = questionDao.insert(question)
    suspend fun insertAll(questions: List<Question>) = questionDao.insertAll(questions)
    suspend fun update(question: Question) = questionDao.update(question)
    suspend fun getQuestionCount(): Int = questionDao.getQuestionCount()
    suspend fun resetAllProgress() = questionDao.resetAllProgress()
}
