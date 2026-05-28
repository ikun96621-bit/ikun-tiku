package com.example.ui

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Question

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionCreatorScreen(
    viewModel: QuizViewModel,
    onNavigateBack: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0 = 单题录入, 1 = 批量文本导入

    // Single creation state fields
    var category by remember { mutableStateOf("") }
    var questionText by remember { mutableStateOf("") }
    var optionA by remember { mutableStateOf("") }
    var optionB by remember { mutableStateOf("") }
    var optionC by remember { mutableStateOf("") }
    var optionD by remember { mutableStateOf("") }
    var correctAnswer by remember { mutableStateOf("A") }
    var explanation by remember { mutableStateOf("") }

    // Batch input text body
    var batchText by remember { mutableStateOf("") }

    val context = LocalContext.current

    // Dynamically update parsed questions on the fly
    val parsedQuestions = remember(batchText) {
        parseWrongOrCustomFormatText(batchText)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("录入专属新题", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("creator_back_button")
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // High fidelity Tab Segmented Control
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                contentColor = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("单题手动录入", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("tab_single_import")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("文本批量导入", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.List, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("tab_batch_import")
                )
            }

            if (selectedTab == 0) {
                // Manual Form Mode
                Text(
                    text = "您可以手动将自己在开发实践、面试或者网课中遇到的优秀好题录入至本软件，支持分类及AI导师深度讲解，打造您专属的刷题宝库！",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline,
                    lineHeight = 18.sp
                )

                // Category
                FilledTextFieldWithHeader(
                    header = "题目分类:",
                    placeholder = "例如: Android 核心、数据结构、Git...",
                    value = category,
                    onValueChange = { category = it },
                    modifier = Modifier.testTag("input_category")
                )

                // Question Text
                FilledTextFieldWithHeader(
                    header = "题目内容 (题干):",
                    placeholder = "请输入详细题干...",
                    value = questionText,
                    onValueChange = { questionText = it },
                    singleLine = false,
                    minHeight = 100.dp,
                    modifier = Modifier.testTag("input_question_text")
                )

                // Options Title
                Text(
                    text = "备选答案设置:",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp)
                )

                // Option A
                FilledTextFieldWithHeader(
                    header = "选项 A:",
                    placeholder = "备选答案 A 内容",
                    value = optionA,
                    onValueChange = { optionA = it },
                    modifier = Modifier.testTag("input_option_a")
                )

                // Option B
                FilledTextFieldWithHeader(
                    header = "选项 B:",
                    placeholder = "备选答案 B 内容",
                    value = optionB,
                    onValueChange = { optionB = it },
                    modifier = Modifier.testTag("input_option_b")
                )

                // Option C
                FilledTextFieldWithHeader(
                    header = "选项 C:",
                    placeholder = "备选答案 C 内容",
                    value = optionC,
                    onValueChange = { optionC = it },
                    modifier = Modifier.testTag("input_option_c")
                )

                // Option D
                FilledTextFieldWithHeader(
                    header = "选项 D:",
                    placeholder = "备选答案 D 内容",
                    value = optionD,
                    onValueChange = { optionD = it },
                    modifier = Modifier.testTag("input_option_d")
                )

                // Correct Answer selector (Segmented Row)
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "正确答案选项:",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp)),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("A", "B", "C", "D").forEach { letter ->
                            val active = correctAnswer == letter
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(if (active) MaterialTheme.colorScheme.primary else Color.Transparent)
                                    .clickable { correctAnswer = letter }
                                    .testTag("select_correct_$letter"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "选项 $letter",
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Explanation
                FilledTextFieldWithHeader(
                    header = "默认简短解析:",
                    placeholder = "输入该题目的解析要点，AI导师也会参考该要点进行深度解密哦...",
                    value = explanation,
                    onValueChange = { explanation = it },
                    singleLine = false,
                    minHeight = 84.dp,
                    modifier = Modifier.testTag("input_explanation")
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Save Button
                Button(
                    onClick = {
                        if (category.isBlank() || questionText.isBlank() || optionA.isBlank() || optionB.isBlank() || optionC.isBlank() || optionD.isBlank() || explanation.isBlank()) {
                            Toast.makeText(context, "请完整填空每一个项！", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.addCustomQuestion(
                                category = category.trim(),
                                text = questionText.trim(),
                                a = optionA.trim(),
                                b = optionB.trim(),
                                c = optionC.trim(),
                                d = optionD.trim(),
                                correct = correctAnswer,
                                explain = explanation.trim()
                            )
                            Toast.makeText(context, "题目上传 Room 数据库成功！", Toast.LENGTH_SHORT).show()
                            onNavigateBack()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("create_question_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("上传至我的专属题库", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            } else {
                // Batch Import Mode
                Text(
                    text = "支持通过批量纯文本快速录入多道题目。每一道题用“---”分割。可参考下方示例形式，或直接点击“载入示例模板”一键尝试体验结构化导入！",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                    lineHeight = 18.sp
                )

                // Template preset buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            batchText = """
分类: Jetpack Compose
题干: Jetpack Compose 是用来干什么的？
A. 用于构建 Android 原生 UI 的现代工具包
B. 用于打包 APK 的脚本工具
C. 一个后台数据库框架
D. 一种用来进行跨平台编译的虚拟机
答案: A
解析: Jetpack Compose 是 Android 的现代原生 UI 开发工具包，采用声明式编程。
---
分类: Android 性能优化
题干: 如下关于 ANR (Application Not Responding) 的描述，哪个是错误的？
A. 在主线程执行耗时操作容易倒致 ANR
B. 默认情况下，Activity 对 Key 或 Touch 事件在 5 秒内无响应会触发 ANR
C. BroadcastReceiver 在 10 秒内未执行完会触发 ANR
D. 遇到 ANR 时，应该把所有底层复杂的数据库写操作移动到主UI线程中进行
答案: D
解析: 主线程必须保持畅通，耗时写操作应放入 IO 线程或协程中执行，才能彻底防御 ANR 的产生。
---
分类: Kotlin 协程
题干: 在 Kotlin 协程中，启动一个新协程且不需要返回结果，推荐使用哪个建设性 Builder 启动函数？
A. launch
B. async
C. runBlocking
D. withContext
答案: A
解析: launch 用于启动无返回值不阻塞的新协程；async 用于启动需要通过 await 获取返回结果的并行任务。
                            """.trimIndent()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("load_batch_template_btn"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Book, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("载入示例模板", fontSize = 13.sp)
                    }

                    OutlinedButton(
                        onClick = { batchText = "" },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("clear_batch_text_btn"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                    ) {
                        Text("清空文本区", fontSize = 13.sp)
                    }
                }

                // Input field
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "批量文本录入区:",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    TextField(
                        value = batchText,
                        onValueChange = { batchText = it },
                        placeholder = {
                            Text(
                                "请严格按照如下的标准格式在此输入多道题目:\n\n" +
                                "分类: [分类名称]\n" +
                                "题干: [详细题干内容]\n" +
                                "A. [选项 A]\n" +
                                "B. [选项 B]\n" +
                                "C. [选项 C]\n" +
                                "D. [选项 D]\n" +
                                "答案: [A/B/C/D]\n" +
                                "解析: [题目解析文字]\n" +
                                "---\n" +
                                "分类: [下一道分类]\n" +
                                "题干: ...",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 240.dp),
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )
                }

                // Parser Status Banner
                val parsedCount = parsedQuestions.size
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (parsedCount > 0) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f)
                    ),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (parsedCount > 0) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f) else MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (parsedCount > 0) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else MaterialTheme.colorScheme.error.copy(alpha = 0.1f),
                                    shape = CircleShape
                                )
                                .padding(8.dp)
                        ) {
                            Icon(
                                imageVector = if (parsedCount > 0) Icons.Default.Check else Icons.Default.Info,
                                contentDescription = null,
                                tint = if (parsedCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "实时解析检测",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (parsedCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (parsedCount > 0) "格式正确！已为您实时解析出 $parsedCount 道结构化题库项目。" else "暂无符合正规结构化标准格式的题目。请参照指南添加或试用示例模板。",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Live Preview of parsed items
                if (parsedQuestions.isNotEmpty()) {
                    Text(
                        text = "解析结果实时预览 (最多显示前3条):",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        parsedQuestions.take(3).forEachIndexed { index, q ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f),
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = q.category,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }

                                        Text(
                                            text = "第 ${index + 1} 题",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    Text(
                                        text = q.questionText,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(start = 4.dp)
                                    ) {
                                        Text("A. ${q.optionA}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("B. ${q.optionB}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        if (q.optionC.isNotBlank() && q.optionC != "无") {
                                            Text("C. ${q.optionC}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        if (q.optionD.isNotBlank() && q.optionD != "无") {
                                            Text("D. ${q.optionD}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text("预置参考正解:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .background(MaterialTheme.colorScheme.primary, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = q.correctAnswer,
                                                color = MaterialTheme.colorScheme.onPrimary,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "解析: ${q.explanation}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Import trigger button
                Button(
                    onClick = {
                        if (parsedQuestions.isEmpty()) {
                            Toast.makeText(context, "实时解析暂无有效题目，请按照规范格式输入！", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.addCustomQuestions(parsedQuestions)
                            Toast.makeText(context, "成功导入了 $parsedCount 道大题至本地数据库！", Toast.LENGTH_SHORT).show()
                            onNavigateBack()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("apply_batch_import_btn"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (parsedCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Icon(Icons.Default.CloudUpload, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("立即一键导入 Room 数据库", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
fun FilledTextFieldWithHeader(
    header: String,
    placeholder: String,
    value: String,
    onValueChange: (String) -> Unit,
    singleLine: Boolean = true,
    minHeight: androidx.compose.ui.unit.Dp = androidx.compose.ui.unit.Dp.Unspecified,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = header,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.bodyMedium
        )

        TextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, fontSize = 14.sp) },
            singleLine = singleLine,
            modifier = Modifier
                .fillMaxWidth()
                .then(if (minHeight != androidx.compose.ui.unit.Dp.Unspecified) Modifier.heightIn(min = minHeight) else Modifier),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
                focusedIndicatorColor = MaterialTheme.colorScheme.primary,
                unfocusedIndicatorColor = Color.Transparent
            ),
            shape = RoundedCornerShape(12.dp)
        )
    }
}

/**
 * Parses and maps a raw text string containing multiple questions into structured entities.
 * Supports split boundaries by '---' and is highly resilient against spacing, casing, 
 * and fallback parameters.
 */
fun parseWrongOrCustomFormatText(inputText: String): List<Question> {
    val questions = mutableListOf<Question>()
    if (inputText.isBlank()) return questions

    val blocks = if (inputText.contains("---")) {
        inputText.split("---")
    } else {
        inputText.split(Regex("\\n\\s*\\n"))
    }

    for (block in blocks) {
        val trimmedBlock = block.trim()
        if (trimmedBlock.isBlank()) continue

        var category = ""
        var questionText = ""
        var optionA = ""
        var optionB = ""
        var optionC = ""
        var optionD = ""
        var correctAnswer = "A"
        var explanation = ""

        val lines = trimmedBlock.lines().map { it.trim() }.filter { it.isNotEmpty() }

        for (line in lines) {
            when {
                line.startsWith("分类:") || line.startsWith("分类：") -> {
                    category = line.substringAfter(":").substringAfter("：").trim()
                }
                line.startsWith("Category:") || line.startsWith("category:") -> {
                    category = line.substringAfter(":").trim()
                }

                line.startsWith("题干:") || line.startsWith("题干：") || line.startsWith("题目:") || line.startsWith("题目：") -> {
                    questionText = line.substringAfter(":").substringAfter("：").trim()
                }
                line.startsWith("Question:") || line.startsWith("question:") || line.startsWith("Q:") || line.startsWith("q:") -> {
                    questionText = line.substringAfter(":").trim()
                }

                line.startsWith("A.") || line.startsWith("A：") || line.startsWith("A:") || line.startsWith("a.") || line.startsWith("a:") -> {
                    optionA = line.substring(2).trim()
                }
                line.startsWith("B.") || line.startsWith("B：") || line.startsWith("B:") || line.startsWith("b.") || line.startsWith("b:") -> {
                    optionB = line.substring(2).trim()
                }
                line.startsWith("C.") || line.startsWith("C：") || line.startsWith("C:") || line.startsWith("c.") || line.startsWith("c:") -> {
                    optionC = line.substring(2).trim()
                }
                line.startsWith("D.") || line.startsWith("D：") || line.startsWith("D:") || line.startsWith("d.") || line.startsWith("d:") -> {
                    optionD = line.substring(2).trim()
                }

                line.startsWith("答案:") || line.startsWith("答案：") -> {
                    val ans = line.substringAfter(":").substringAfter("：").trim().uppercase()
                    if (ans in listOf("A", "B", "C", "D")) {
                        correctAnswer = ans
                    }
                }
                line.startsWith("Answer:") || line.startsWith("answer:") -> {
                    val ans = line.substringAfter(":").trim().uppercase()
                    if (ans in listOf("A", "B", "C", "D")) {
                        correctAnswer = ans
                    }
                }

                line.startsWith("解析:") || line.startsWith("解析：") -> {
                    explanation = line.substringAfter(":").substringAfter("：").trim()
                }
                line.startsWith("Explanation:") || line.startsWith("explanation:") -> {
                    explanation = line.substringAfter(":").trim()
                }

                else -> {
                    // Fallback append line
                    if (optionA.isEmpty() && questionText.isNotEmpty()) {
                        questionText += "\n" + line
                    } else if (optionD.isNotEmpty() && explanation.isNotEmpty()) {
                        explanation += "\n" + line
                    }
                }
            }
        }

        if (questionText.isNotEmpty() && optionA.isNotEmpty() && optionB.isNotEmpty()) {
            questions.add(
                Question(
                    category = category.ifBlank { "默认导入" },
                    questionText = questionText,
                    optionA = optionA,
                    optionB = optionB,
                    optionC = optionC.ifBlank { "无" },
                    optionD = optionD.ifBlank { "无" },
                    correctAnswer = correctAnswer,
                    explanation = explanation.ifBlank { "暂无默认解析。点击AI解析即可获得定制化讲解！" }
                )
            )
        }
    }

    return questions
}
