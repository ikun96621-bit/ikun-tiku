package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Question

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeScreen(
    viewModel: QuizViewModel,
    onNavigateBack: () -> Unit
) {
    val questions by viewModel.practiceQuestions.collectAsState()
    val currentIndex by viewModel.currentQuestionIndex.collectAsState()
    val selectedOption by viewModel.selectedOption.collectAsState()
    val isAnswerSubmitted by viewModel.isAnswerSubmitted.collectAsState()
    val aiExplanationState by viewModel.aiExplanation.collectAsState()
    val practiceMode by viewModel.practiceMode.collectAsState()
    val sessionCorrectCount by viewModel.currentSessionCorrectCount.collectAsState()

    val totalQuestions = questions.size

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (questions.isNotEmpty()) questions[0].category else "专题练习",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("practice_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "返回"
                        )
                    }
                },
                actions = {
                    if (questions.isNotEmpty() && currentIndex < totalQuestions) {
                        val currentQuestion = questions[currentIndex]
                        IconButton(
                            onClick = { viewModel.toggleFavorite(currentQuestion) },
                            modifier = Modifier.testTag("favorite_toggle")
                        ) {
                            Icon(
                                imageVector = if (currentQuestion.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "收藏",
                                tint = if (currentQuestion.isFavorite) Color.Red else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        if (questions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Inbox,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "没有可练习的题目",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = onNavigateBack) {
                        Text("返回首页")
                    }
                }
            }
        } else if (currentIndex >= totalQuestions) {
            // Summary State Screen
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .background(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "练习已完成！",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onBackground
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "太棒了，你已经完成当前专题的所有练习题！",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Stats Summary Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$totalQuestions",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text("总练习题", style = MaterialTheme.typography.bodySmall)
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$sessionCorrectCount",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color(0xFF4CAF50)
                                )
                                Text("答对题数", style = MaterialTheme.typography.bodySmall)
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                val accuracyPercent = if (totalQuestions > 0) (sessionCorrectCount.toFloat() / totalQuestions * 100).toInt() else 0
                                Text(
                                    text = "$accuracyPercent%",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                                Text("当前正确率", style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        Spacer(modifier = Modifier.height(30.dp))

                        Button(
                            onClick = onNavigateBack,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("返回首页", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            // Main Practice Interface
            val currentQuestion = questions[currentIndex]
            val isExplainsVisible = isAnswerSubmitted || (practiceMode == "practice" && currentQuestion.timesPresented > 0)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // Question Card & Index Tracker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "单选题",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "进度: ${currentIndex + 1} / $totalQuestions",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.outline
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Question Text
                Text(
                    text = currentQuestion.questionText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 26.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Options List
                val options = listOf(
                    "A" to currentQuestion.optionA,
                    "B" to currentQuestion.optionB,
                    "C" to currentQuestion.optionC,
                    "D" to currentQuestion.optionD
                )

                options.forEach { (optionCode, optionText) ->
                    val isSelected = selectedOption == optionCode
                    val isCorrect = currentQuestion.correctAnswer == optionCode

                    // Determine the card colors in different states (not submitted vs submitted)
                    val cardColor = when {
                        !isAnswerSubmitted -> {
                            if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                        }
                        else -> { // After submission
                            if (isCorrect) {
                                Color(0xFFE8F5E9) // soft green for correct answer
                            } else if (isSelected) {
                                Color(0xFFFFEBEE) // soft red for wrong user choices
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        }
                    }

                    val outlineColor = when {
                        !isAnswerSubmitted -> {
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        }
                        else -> {
                            if (isCorrect) {
                                Color(0xFF4CAF50)
                            } else if (isSelected) {
                                Color(0xFFEF5350)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            }
                        }
                    }

                    OptionCard(
                        modifier = Modifier
                            .padding(vertical = 6.dp)
                            .testTag("option_$optionCode"),
                        optionCode = optionCode,
                        optionText = optionText,
                        cardColor = cardColor,
                        outlineColor = outlineColor,
                        textColor = when {
                            !isAnswerSubmitted && isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                            isAnswerSubmitted && isCorrect -> Color(0xFF2E7D32)
                            isAnswerSubmitted && isSelected -> Color(0xFFC62828)
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                        trailingIcon = {
                            if (isAnswerSubmitted) {
                                if (isCorrect) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = "正确", tint = Color(0xFF4CAF50))
                                } else if (isSelected) {
                                    Icon(Icons.Default.Cancel, contentDescription = "错误", tint = Color(0xFFEF5350))
                                }
                            }
                        },
                        onClick = {
                            if (!isAnswerSubmitted) {
                                viewModel.selectOption(optionCode)
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Answer submission buttons
                AnimatedContent(targetState = isAnswerSubmitted) { submitted ->
                    if (!submitted) {
                        Button(
                            onClick = { viewModel.submitAnswer() },
                            enabled = selectedOption != null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("submit_answer_button"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("确认答案", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    } else {
                        Button(
                            onClick = { viewModel.nextQuestion() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("next_question_button"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                        ) {
                            val btnText = if (currentIndex + 1 < totalQuestions) "下一题 ➔" else "查看测试报告 ➔"
                            Text(btnText, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }

                // Explanations Section
                AnimatedVisibility(
                    visible = isExplainsVisible,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 28.dp)
                    ) {
                        // Title
                        Text(
                            text = "参考讲评与解析",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Local Explanation Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Lightbulb,
                                        contentDescription = null,
                                        tint = Color(0xFFFFB300),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "正确答案: ${currentQuestion.correctAnswer}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = currentQuestion.explanation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    lineHeight = 22.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // AI Tutor Banner / Trigger Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .background(
                                                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f),
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Psychology,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.tertiary
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "AI 导师智能深度辅导",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "感觉解析不够过瘾？没关系，AI 导师能针对你的回答漏洞进行深度原理解剖与实践开发排雷！",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.82f)
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                Button(
                                    onClick = { viewModel.askAiTutor(currentQuestion) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.tertiary
                                    ),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("ask_ai_tutor_button")
                                ) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("一键请求 AI 深度点评")
                                }

                                // AI Response View inside practice
                                AnimatedVisibility(visible = aiExplanationState !is AiExplanationState.Idle) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                             .padding(top = 16.dp)
                                    ) {
                                        Divider(color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f))
                                        Spacer(modifier = Modifier.height(12.dp))

                                        when (val state = aiExplanationState) {
                                            is AiExplanationState.Loading -> {
                                                Column(
                                                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center
                                                ) {
                                                    CircularProgressIndicator(
                                                        color = MaterialTheme.colorScheme.tertiary,
                                                        modifier = Modifier.size(28.dp)
                                                    )
                                                    Spacer(modifier = Modifier.height(8.dp))
                                                    Text(
                                                        text = "AI 导师正提笔写解答...\n(预计耗时5-10秒)",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f),
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            }
                                            is AiExplanationState.Error -> {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(
                                                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f),
                                                            shape = RoundedCornerShape(8.dp)
                                                        )
                                                        .padding(12.dp)
                                                ) {
                                                    Text(
                                                        text = state.message,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onErrorContainer
                                                    )
                                                }
                                            }
                                            is AiExplanationState.Success -> {
                                                AiMarkdownRenderer(
                                                    markdownText = state.markdown
                                                )
                                            }
                                            else -> {}
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OptionCard(
    modifier: Modifier = Modifier,
    optionCode: String,
    optionText: String,
    cardColor: Color,
    outlineColor: Color,
    textColor: Color,
    trailingIcon: @Composable () -> Unit = {},
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        shape = RoundedCornerShape(10.dp),
        color = cardColor,
        border = BorderStroke(1.dp, outlineColor)
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Option Letter Ring
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(
                        color = outlineColor.copy(alpha = 0.15f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = optionCode,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = textColor
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = optionText,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = textColor,
                modifier = Modifier.weight(1f)
            )

            trailingIcon()
        }
    }
}

/**
 * Basic, rich UI formatter for Gemini prompt outputs
 */
@Composable
fun AiMarkdownRenderer(
    markdownText: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Clean line items
        val lines = markdownText.split("\n")
        lines.forEach { line ->
            if (line.trim().startsWith("#")) {
                val headerLevel = line.takeWhile { it == '#' }.length
                val cleanText = line.drop(headerLevel).trim()
                Text(
                    text = cleanText,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (headerLevel == 1) 18.sp else 16.sp,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                )
            } else if (line.trim().startsWith("-") || line.trim().startsWith("*")) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text("• ", fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.tertiary)
                    Text(
                        text = line.trim().drop(1).trim(),
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            } else if (line.trim().isNotEmpty()) {
                Text(
                    text = line.trim(),
                    style = MaterialTheme.typography.bodySmall,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
