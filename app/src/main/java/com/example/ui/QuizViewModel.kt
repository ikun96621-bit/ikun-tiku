package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.GeminiService
import com.example.data.Question
import com.example.data.QuestionRepository
import com.example.data.SampleQuestions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AiExplanationState {
    object Idle : AiExplanationState
    object Loading : AiExplanationState
    data class Success(val markdown: String) : AiExplanationState
    data class Error(val message: String) : AiExplanationState
}

class QuizViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: QuestionRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = QuestionRepository(database.questionDao())

        // Preseed questions if database is empty
        viewModelScope.launch {
            if (repository.getQuestionCount() == 0) {
                repository.insertAll(SampleQuestions.list)
            }
        }
    }

    // Expose lists reactively using Room Flow
    val allQuestions: StateFlow<List<Question>> = repository.allQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val wrongQuestions: StateFlow<List<Question>> = repository.wrongQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteQuestions: StateFlow<List<Question>> = repository.favoriteQuestions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Local State
    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    // Active practice questions state
    private val _practiceQuestions = MutableStateFlow<List<Question>>(emptyList())
    val practiceQuestions: StateFlow<List<Question>> = _practiceQuestions.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex: StateFlow<Int> = _currentQuestionIndex.asStateFlow()

    private val _selectedOption = MutableStateFlow<String?>(null)
    val selectedOption: StateFlow<String?> = _selectedOption.asStateFlow()

    private val _isAnswerSubmitted = MutableStateFlow(false)
    val isAnswerSubmitted: StateFlow<Boolean> = _isAnswerSubmitted.asStateFlow()

    // AI Explanation state
    private val _aiExplanation = MutableStateFlow<AiExplanationState>(AiExplanationState.Idle)
    val aiExplanation: StateFlow<AiExplanationState> = _aiExplanation.asStateFlow()

    // Mode: "practice" or "exam"
    private val _practiceMode = MutableStateFlow("practice") // "practice" or "exam"
    val practiceMode: StateFlow<String> = _practiceMode.asStateFlow()

    // Tracking overall score in current run
    private val _currentSessionCorrectCount = MutableStateFlow(0)
    val currentSessionCorrectCount: StateFlow<Int> = _currentSessionCorrectCount.asStateFlow()

    fun selectCategory(category: String?) {
        _selectedCategory.value = category
    }

    fun setPracticeMode(mode: String) {
        _practiceMode.value = mode
    }

    fun startPracticeSession(questions: List<Question>) {
        // Shuffle or set practice set
        _practiceQuestions.value = questions.shuffled()
        _currentQuestionIndex.value = 0
        _selectedOption.value = null
        _isAnswerSubmitted.value = false
        _currentSessionCorrectCount.value = 0
        _aiExplanation.value = AiExplanationState.Idle
    }

    fun selectOption(option: String) {
        if (!_isAnswerSubmitted.value) {
            _selectedOption.value = option
        }
    }

    fun submitAnswer() {
        val questions = _practiceQuestions.value
        val index = _currentQuestionIndex.value
        val userAns = _selectedOption.value
        if (questions.isEmpty() || index >= questions.size || userAns == null || _isAnswerSubmitted.value) return

        _isAnswerSubmitted.value = true
        val question = questions[index]
        val isCorrect = userAns == question.correctAnswer

        if (isCorrect) {
            _currentSessionCorrectCount.value++
        }

        viewModelScope.launch {
            val updatedQuestion = question.copy(
                timesPresented = question.timesPresented + 1,
                timesCorrect = question.timesCorrect + (if (isCorrect) 1 else 0),
                lastUserAnswer = userAns,
                isWrong = !isCorrect || question.isWrong // Active in wrong book if they answered incorrectly
            )
            repository.update(updatedQuestion)

            // Update local snapshot so the UI has immediate update in the practice session list
            val updatedList = questions.toMutableList()
            updatedList[index] = updatedQuestion
            _practiceQuestions.value = updatedList
        }
    }

    fun nextQuestion() {
        val size = _practiceQuestions.value.size
        val nextIdx = _currentQuestionIndex.value + 1
        if (nextIdx < size) {
            _currentQuestionIndex.value = nextIdx
            _selectedOption.value = null
            _isAnswerSubmitted.value = false
            _aiExplanation.value = AiExplanationState.Idle
        }
    }

    fun toggleFavorite(question: Question) {
        viewModelScope.launch {
            val updated = question.copy(isFavorite = !question.isFavorite)
            repository.update(updated)
            
            // Also update in current practice session if present
            val index = _practiceQuestions.value.indexOfFirst { it.id == question.id }
            if (index != -1) {
                val updatedList = _practiceQuestions.value.toMutableList()
                updatedList[index] = updated
                _practiceQuestions.value = updatedList
            }
        }
    }

    fun removeFromWrongBook(question: Question) {
        viewModelScope.launch {
            val updated = question.copy(isWrong = false)
            repository.update(updated)
        }
    }

    fun askAiTutor(question: Question) {
        val userAns = _selectedOption.value ?: question.lastUserAnswer ?: "无"
        _aiExplanation.value = AiExplanationState.Loading
        viewModelScope.launch {
            val resultText = GeminiService.explainQuestion(
                category = question.category,
                questionText = question.questionText,
                options = listOf(question.optionA, question.optionB, question.optionC, question.optionD),
                userAnswer = userAns,
                correctAnswer = question.correctAnswer,
                explanation = question.explanation
            )
            if (resultText == "API_KEY_NOT_CONFIGURED") {
                _aiExplanation.value = AiExplanationState.Error(
                    "💡 AI解析未激活:\n未检测到有效的 Gemini API Key。请在 AI Studio 侧边栏的 **Secrets 选项卡** 配置键名为 `GEMINI_API_KEY` 的密钥，然后重新编译，即可获得智能 AI 的深度解析辅导！"
                )
            } else if (resultText.startsWith("解析服务异常") || resultText.startsWith("网络请求失败")) {
                _aiExplanation.value = AiExplanationState.Error(resultText)
            } else {
                _aiExplanation.value = AiExplanationState.Success(resultText)
            }
        }
    }

    fun resetAiExplanation() {
        _aiExplanation.value = AiExplanationState.Idle
    }

    fun addCustomQuestion(
        category: String,
        text: String,
        a: String,
        b: String,
        c: String,
        d: String,
        correct: String,
        explain: String
    ) {
        viewModelScope.launch {
            val newQuestion = Question(
                category = category,
                questionText = text,
                optionA = a,
                optionB = b,
                optionC = c,
                optionD = d,
                correctAnswer = correct,
                explanation = explain,
                isWrong = false,
                isFavorite = false
            )
            repository.insert(newQuestion)
        }
    }

    fun addCustomQuestions(questions: List<Question>) {
        viewModelScope.launch {
            repository.insertAll(questions)
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            _selectedCategory.value = null
            _practiceQuestions.value = emptyList()
            _currentQuestionIndex.value = 0
            _selectedOption.value = null
            _isAnswerSubmitted.value = false
            _aiExplanation.value = AiExplanationState.Idle
        }
    }
}
