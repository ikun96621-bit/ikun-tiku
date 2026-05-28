package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Question

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WrongBookScreen(
    viewModel: QuizViewModel,
    onNavigateBack: () -> Unit,
    onStartPractice: () -> Unit
) {
    val wrongQuestions by viewModel.wrongQuestions.collectAsState()
    val aiExplanationState by viewModel.aiExplanation.collectAsState()

    var activeExpandedQuestionId by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("智能错题本", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("wrong_back_button")
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    if (wrongQuestions.isNotEmpty()) {
                        Button(
                            onClick = {
                                viewModel.startPracticeSession(wrongQuestions)
                                onStartPractice()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.padding(end = 8.dp).testTag("practice_all_wrongs")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("错题重练 (${wrongQuestions.size})")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        if (wrongQuestions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .background(Color(0xFFE8F5E9), shape = CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color(0xFF4CAF50),
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "暂无错题，全对通关！",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "你的每次错误选择都会被收录在此。\n保持零错题是一项伟大的编程技术标签！",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "做错也是一种财富。这里汇聚了您平时容易踩雷的考点。反复记忆或点击“重读AI详解”，即可彻底攻克：",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                items(wrongQuestions, key = { it.id }) { question ->
                    val isExpanded = activeExpandedQuestionId == question.id

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wrong_item_${question.id}"),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier
                                .clickable {
                                    if (isExpanded) {
                                        activeExpandedQuestionId = null
                                        viewModel.resetAiExplanation()
                                    } else {
                                        activeExpandedQuestionId = question.id
                                        viewModel.resetAiExplanation()
                                    }
                                }
                                .padding(16.dp)
                        ) {
                            // Category Tag & Action Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .background(
                                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(4.dp)
                                        )
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = question.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.error,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isExpanded) "收起" else "查看详情",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Question Title text
                            Text(
                                text = question.questionText,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            // Show quick summary of missed status
                            if (!isExpanded) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Feedback,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "您的历史选择: ${question.lastUserAnswer ?: "无"} | 正确答案: ${question.correctAnswer}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }

                            // Expanded details section
                            AnimatedVisibility(
                                visible = isExpanded,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 14.dp)
                                ) {
                                    Divider()
                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Display absolute list options
                                    OptionIndicator(letter = "A", text = question.optionA, isCorrect = question.correctAnswer == "A", isChosen = question.lastUserAnswer == "A")
                                    OptionIndicator(letter = "B", text = question.optionB, isCorrect = question.correctAnswer == "B", isChosen = question.lastUserAnswer == "B")
                                    OptionIndicator(letter = "C", text = question.optionC, isCorrect = question.correctAnswer == "C", isChosen = question.lastUserAnswer == "C")
                                    OptionIndicator(letter = "D", text = question.optionD, isCorrect = question.correctAnswer == "D", isChosen = question.lastUserAnswer == "D")

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Local Explanation
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Lightbulb, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("正解讲评:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = question.explanation,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    // Single Question Action Row
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // Ask AI
                                        OutlinedButton(
                                            onClick = { viewModel.askAiTutor(question) },
                                            modifier = Modifier.weight(1f).testTag("ask_ai_wrong_item"),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.tertiary)
                                        ) {
                                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("重读 AI 详解", fontSize = 12.sp)
                                        }

                                        // Re-Challenge Simple
                                        Button(
                                            onClick = {
                                                viewModel.startPracticeSession(listOf(question))
                                                onStartPractice()
                                            },
                                            modifier = Modifier.weight(1f).testTag("re_challenge_item"),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("重新挑战", fontSize = 12.sp)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    // Remove Wrong
                                    TextButton(
                                        onClick = { viewModel.removeFromWrongBook(question) },
                                        modifier = Modifier.fillMaxWidth().testTag("remove_wrong_item"),
                                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF4CAF50))
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("我已彻底掌握，移出此本", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }

                                    // Live Streaming AI Output View inside card
                                    AnimatedVisibility(visible = isExpanded && aiExplanationState !is AiExplanationState.Idle) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 12.dp)
                                        ) {
                                            Divider(color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f))
                                            Spacer(modifier = Modifier.height(10.dp))

                                            when (val state = aiExplanationState) {
                                                is AiExplanationState.Loading -> {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                                                        horizontalArrangement = Arrangement.Center,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        CircularProgressIndicator(color = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
                                                        Spacer(modifier = Modifier.width(8.dp))
                                                        Text("AI 导师正在针对本题定制讲义...", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                                                    }
                                                }
                                                is AiExplanationState.Error -> {
                                                    Text(state.message, fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                                                }
                                                is AiExplanationState.Success -> {
                                                    Card(
                                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.2f)),
                                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f))
                                                    ) {
                                                        Column(modifier = Modifier.padding(12.dp)) {
                                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                                                                Spacer(modifier = Modifier.width(6.dp))
                                                                Text("AI 导师定制解答", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiaryContainer)
                                                            }
                                                            Spacer(modifier = Modifier.height(8.dp))
                                                            AiMarkdownRenderer(state.markdown)
                                                        }
                                                    }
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

                item {
                    Spacer(modifier = Modifier.height(48.dp))
                }
            }
        }
    }
}

@Composable
fun OptionIndicator(
    letter: String,
    text: String,
    isCorrect: Boolean,
    isChosen: Boolean
) {
    val outlineColor = when {
        isCorrect -> Color(0xFF4CAF50)
        isChosen -> Color(0xFFEF5350)
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    val containerColor = when {
        isCorrect -> Color(0xFFE8F5E9)
        isChosen -> Color(0xFFFFEBEE)
        else -> Color.Transparent
    }

    Row(
         modifier = Modifier
             .fillMaxWidth()
             .padding(vertical = 4.dp)
             .background(containerColor, shape = RoundedCornerShape(12.dp))
             .border(1.dp, outlineColor, shape = RoundedCornerShape(12.dp))
             .padding(horizontal = 10.dp, vertical = 8.dp),
         verticalAlignment = Alignment.CenterVertically
     ) {
        // Icon indicative or Letter
        Box(
            modifier = Modifier
                .size(22.dp)
                .background(outlineColor.copy(alpha = 0.15f), shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(letter, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isCorrect) Color(0xFF2E7D32) else if (isChosen) Color(0xFFC62828) else MaterialTheme.colorScheme.onSurface)
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            fontSize = 12.sp,
            color = if (isCorrect) Color(0xFF2E7D32) else if (isChosen) Color(0xFFC62828) else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (isCorrect) {
            Icon(Icons.Default.Check, contentDescription = "正确答案", tint = Color(0xFF4CAF50), modifier = Modifier.size(14.dp))
        } else if (isChosen) {
            Icon(Icons.Default.Close, contentDescription = "您的选择", tint = Color(0xFFEF5350), modifier = Modifier.size(14.dp))
        }
    }
}
