package com.example.data

object SampleQuestions {
    val list = listOf(
        // Category: Kotlin Basics
        Question(
            category = "Kotlin Basics",
            questionText = "在 Kotlin 中，被声明为 'val' 的变量与 'var' 有什么主要区别？",
            optionA = "val 是只读的（不可变引用），而 var 是可变的可重复赋值的",
            optionB = "val 是局部变量，而 var 是全局成员变量",
            optionC = "val 只在编译期分配内存，var 在运行期分配",
            optionD = "val 只能用于存储数字，var 只能存储字符串",
            correctAnswer = "A",
            explanation = "在 Kotlin 中，val 声明一个只读属性/局部变量，代表不可变引用（类似于 Java 中的 final），一旦赋值就不能再次赋值。而 var 声明一个普通的可变变量，可以被多次赋值。"
        ),
        Question(
            category = "Kotlin Basics",
            questionText = "Kotlin 中的“空安全”（Null Safety）主要是通过什么机制保证的？",
            optionA = "在运行期自动忽略所有 NullPointerException 并将其替换为空白",
            optionB = "在编译期通过类型系统显式区分可空类型（Type?）和非空类型（Type）",
            optionC = "通过强制在所有方法开头加 try-catch 块",
            optionD = "要求所有对象都必须在初始化时注入默认实例",
            correctAnswer = "B",
            explanation = "Kotlin 的空安全是静态类型的强保障。编译器会在编译期检查对象是否可能为空，并将可空类型（如 String?）与非空类型（如 String）做严格区分。如果必须要对可空类型调用方法，需要使用安全调用操作符 '?.' 或非空断言 '!!'."
        ),
        Question(
            category = "Kotlin Basics",
            questionText = "以下关于 Kotlin 协程中 'suspend' 关键字的描述，哪一项是正确的？",
            optionA = "suspend 挂起函数会阻塞当前所在线程的所有后续代码运行，直至它返回",
            optionB = "suspend 关键字必须在所有标准类和对象初始化块中使用",
            optionC = "suspend 函数只能在协程作用域或其他挂起函数中被调用，它不会阻塞底层线程，而是挂起当前协程并让出线程",
            optionD = "使用 suspend 修饰的方法可以在任意普通类中像常规静态方法一样被不加限制地调用",
            correctAnswer = "C",
            explanation = "suspend 关键字用于声明一个挂起函数。挂起函数只能在另一个挂起函数或协程构建器中调用。它的核心魅力是“挂起不阻塞，非阻塞式异步编程”：当执行到耗时操作时，协程挂起并释放当前绑定的线程用作其他计算，等挂起操作完成后再从暂停处恢复。"
        ),
        Question(
            category = "Kotlin Basics",
            questionText = "Kotlin 中双冒号操作符 '::' 的作用是什么？",
            optionA = "用于访问该类的成员或进行方法引用、类引用",
            optionB = "用于进行 null 值比较",
            optionC = "它是专门用来给两个变量进行值相加的操作符",
            optionD = "用于声明静态变量的缩写",
            correctAnswer = "A",
            explanation = "双冒号 '::' 操作符在 Kotlin 中主要用于创建方法引用或类引用。例如 'String::length'、'this::myMethod' 或者是 'MyClass::class' 以获取 KClass 实例。"
        ),
        Question(
            category = "Kotlin Basics",
            questionText = "在 Kotlin 中，'let', 'run', 'with', 'apply', 'also' 被统称为什么？",
            optionA = "控制流关键字",
            optionB = "作用域函数 (Scope Functions)",
            optionC = "高阶泛型委托器",
            optionD = "异步执行上下文注入函数",
            correctAnswer = "B",
            explanation = "它们是 Kotlin 标准库提供的一组“作用域函数（Scope Functions）”。其唯一目的是在对象的上下文中执行一个代码块，并根据需要返回计算结果或该对象本身。区别在于上下文对象的引用方式（this 或 it）以及返回值类型。"
        ),

        // Category: Android & Compose
        Question(
            category = "Android & Compose",
            questionText = "Jetpack Compose 中控制组件重组（Recomposition）并记住状态的最核心 Composable 函数是哪一个？",
            optionA = "stateOf()",
            optionB = "mutableStateOf() 与 remember",
            optionC = "rememberCoroutineScope()",
            optionD = "LaunchedEffect()",
            correctAnswer = "B",
            explanation = "在 Jetpack Compose 中，为了能让界面对数据变化做出响应，我们需要将变量存储在 MutableState 中，并使用 remember 在多次重组之间记住这个状态。'val state = remember { mutableStateOf(defaultValue) }' 或 'by remember { mutableStateOf(...) }' 是 Compose 中最经典的状态定义形式。"
        ),
        Question(
            category = "Android & Compose",
            questionText = "在 Jetpack Compose 中，如果想在 Composable 的生命周期内运行一次性异步初始化任务（附带协程作用域），应该首选哪个副作用 API？",
            optionA = "DisposableEffect",
            optionB = "rememberUpdatedState",
            optionC = "LaunchedEffect",
            optionD = "SideEffect",
            correctAnswer = "C",
            explanation = "LaunchedEffect 可以在独立的协程作用域内安全地运行挂起函数。当 LaunchedEffect 首次进入组合树或其 key 发生变化时，它会启动一个协程。如果它离开组合树，协程将被自动取消。对于一次性初始化任务，可以将 key 设置为 Unit。"
        ),
        Question(
            category = "Android & Compose",
            questionText = "关于 Android 中的 ViewModel，下列哪项说法是错误的？",
            optionA = "ViewModel 在配置更改（如屏幕旋转）后依然能够存活并保留其承载的数据",
            optionB = "ViewModel 应该在内部持有 Activity 或 Context 的强引用，以便直接更新 UI 组件",
            optionC = "ViewModel 应当通过 Flow (如 StateFlow) 或者是 LiveData 向 UI 暴露可观察的数据状态",
            optionD = "ViewModel 适合作为 UI 界面（Activity/Fragment）与底层领域/数据层（Repository）的桥梁",
            correctAnswer = "B",
            explanation = "ViewModel 的生存周期比 Activity 或 Fragment 长。如果 ViewModel 内部持有 Activity 或任意 View/Context 的强引用，在屏幕旋转或 Activity 销毁重建时，会导致严重的内存泄漏（Memory Leak）。如果必须获取 Context，应当使用 AndroidViewModel 并调用 context.applicationContext。"
        ),
        Question(
            category = "Android & Compose",
            questionText = "Android 系统的生命周期中，当一个半透明、非全屏的 Activity 弹窗覆盖在当前 Activity 之上时，当前 Activity 会回调哪一个生命周期方法？",
            optionA = "onStop()",
            optionB = "onDestroy()",
            optionC = "onPause()",
            optionD = "onRestart()",
            correctAnswer = "C",
            explanation = "当一个 Activity 依然可见，但失去用户输入焦点时（即被半透明、不全屏的 Activity 覆盖），它会进入 Paused 状态，并触发 onPause()。如果该 Activity 完全被遮挡不可见，才会调用 onStop()。"
        ),
        Question(
            category = "Android & Compose",
            questionText = "在 Jetpack Compose 的 Modifier 中，如果需要设置组件占用父布局所有剩余空间的比例分配（常用于 Row 或 Column 内部），该使用哪个 modifier？",
            optionA = "fillMaxWidth()",
            optionB = "weight()",
            optionC = "size()",
            optionD = "padding()",
            correctAnswer = "B",
            explanation = "在 RowScope 或 ColumnScope 中，可以使用 Modifier.weight() 来声明当前子元素在总分配空间中所占的权重比例，例如 weight(1f) 可以让其占满剩余的所有空白区域。"
        ),

        // Category: Algorithms & structures
        Question(
            category = "Algorithms & structures",
            questionText = "快速排序（Quick Sort）在最坏情况下的时间复杂度是多少？",
            optionA = "O(N log N)",
            optionB = "O(N^2)",
            optionC = "O(N)",
            optionD = "O(1)",
            correctAnswer = "B",
            explanation = "快速排序最坏情况下的时间复杂度是 O(N^2)。这通常发生在分区极度不均衡的时候，例如数组已经排好序并且每次都选择第一个或最后一个元素作为基准值（Pivot）。它的平均时间复杂度为 O(N log N)。"
        ),
        Question(
            category = "Algorithms & structures",
            questionText = "在常见的数据结构中，关于‘栈’（Stack）和‘队列’（Queue）的存取原则，最准确的描述是：",
            optionA = "栈是先进先出 (FIFO)，队列是后进先出 (LIFO)",
            optionB = "栈是后进先出 (LIFO)，队列是先进先出 (FIFO)",
            optionC = "它们都是随机存取没有任何先后限制",
            optionD = "栈是由根节点开始广度优先，队列是由根节点开始深度优先",
            correctAnswer = "B",
            explanation = "栈（Stack）由于只能在一端进行插入和删除，遵循“后进先出，即 LIFO (Last In First Out)”原则；而队列（Queue）在一端进，另一端出，遵循“先进先出，即 FIFO (First In First Out)”原则。"
        ),
        Question(
            category = "Algorithms & structures",
            questionText = "哈希表（Hash Table）能够以近似 O(1) 的时间复杂度完成查找操作，其背后的主要核心是什么？",
            optionA = "将所有数据保持严格的树状排序从而进行折半查找",
            optionB = "通过散列函数（Hash Function）将键（Key）映射为具体的数组下标索引",
            optionC = "后台线程不断排序",
            optionD = "通过双指针遍历冲突解决表",
            correctAnswer = "B",
            explanation = "哈希表的原理是利用散列函数，把 Key 转换为一个固定的整数，再折算成数组的索引下标，从而可以用一维数组的 O(1) 随机访问特性来进行极速定位。即便有哈希冲突，也可以通过链地址法等策略快速解决。"
        ),
        Question(
            category = "Algorithms & structures",
            questionText = "二叉搜索树（Binary Search Tree - BST）中，如果要按从小到大的顺序遍历并输出所有节点的值，应该采用哪种遍历方式？",
            optionA = "前序遍历 (Pre-order)",
            optionB = "中序遍历 (In-order)",
            optionC = "后序遍历 (Post-order)",
            optionD = "层序遍历 (Level-order)",
            correctAnswer = "B",
            explanation = "二叉搜索树满足的性质是：左子树的所有节点值都小于根节点，右子树的所有节点值都大于根节点。所以，按照“左 -> 根 -> 右”的中序遍历方式（In-order Traversal），恰好可以按照单调递增的顺序输出所有元素。"
        ),
        Question(
            category = "Algorithms & structures",
            questionText = "用于检测单链表中是否存在环路（Cycle Detection）的著名算法被称为：",
            optionA = "迪杰斯特拉算法 (Dijkstra's Algorithm)",
            optionB = "弗洛伊德判圈算法 / 快慢指针法 (Floyd's Cycle-Finding)",
            optionC = "深度优先搜索 (Depth-First Search)",
            optionD = "最大流量网络流算法",
            correctAnswer = "B",
            explanation = "弗洛伊德判圈算法，俗称“快慢指针法（Tortoise and Hare）”，使用两个速度不同的指针在链表上向前走，如果链表存在环，则快指针一定会赶上慢指针并与之重合；若快指针走到 null，则链表无环。"
        ),

        // Category: AI & Tech Basics
        Question(
            category = "AI & Tech Basics",
            questionText = "在大语言模型（LLM）中，控制模型输出‘创造力与随机性’的关键超参数是什么？",
            optionA = "Context Length (上下文长度)",
            optionB = "Temperature (采样温度)",
            optionC = "Epochs (训练轮数)",
            optionD = "Learning Rate (学习率)",
            correctAnswer = "B",
            explanation = "Temperature（温度）是推理计算时控制输出随机度的参数。温度高（如 0.9 或更高）时，模型输出的选择分布会更扁平独立，创造力和多变性更强，但容易胡言乱语；温度低（如 0.1 或 0）时，输出则极其确定、生硬且保守。"
        ),
        Question(
            category = "AI & Tech Basics",
            questionText = "在目前主流大模型技术领域，'RAG' 是什么技术的简称？",
            optionA = "随机对抗网络生成器 (Random Adversarial Generator)",
            optionB = "检索增强生成 (Retrieval-Augmented Generation)",
            optionC = "递归关联语法模型 (Recursive Associated Grammar)",
            optionD = "实时音频压缩技术",
            correctAnswer = "B",
            explanation = "RAG（Retrieval-Augmented Generation，检索增强生成）是指模型在生成文本前，先从本地知识库或搜索引擎中检索相关参考文档，然后把这些事实性的参考文档加入 Prompt 一起发给大模型。它能有效缓解大语言模型的幻觉问题，让回答有时效性且更加准确。"
        ),
        Question(
            category = "AI & Tech Basics",
            questionText = "著名的 Transformer 架构在 2017 年发表的原始经典论文名称是：",
            optionA = "Attention Is All You Need",
            optionB = "Deep Residual Learning for Image Recognition",
            optionC = "ImageNet Classification with Deep CNN",
            optionD = "A New Way of Sequence Modeling",
            correctAnswer = "A",
            explanation = "Transformer 模型的开创性论文是《Attention Is All You Need》（发布于 2017 年）。它摒弃了传统的循环神经网络（RNN）和卷积神经网络（CNN），纯粹依靠自注意力（Self-Attention）机制构建，如今成为了几乎所有大语言模型的核心基础架构。"
        ),
        Question(
            category = "AI & Tech Basics",
            questionText = "什么是 AI 幻觉（AI Hallucination）？",
            optionA = "AI 能够自动产生自我意识和情感，对人类产生幻想",
            optionB = "大语言模型生成看似极其自信、合理，但在事实或逻辑上是完全捏造、错误的信息",
            optionC = "大模型在推理过程中因计算溢出而闪退报错",
            optionD = "模型输出的代码运行速度过快从而造成的性能错觉",
            correctAnswer = "B",
            explanation = "AI 幻觉是指生成式人工智能输出不属于任意已知参考内容的，在客观事实上存在拼凑、虚假、不合常理却写得极其有条理、非常自信的现象。它是由于概率式生成机制导致的，目前通过 RAG 或微调能有所改善。"
        ),
        Question(
            category = "AI & Tech Basics",
            questionText = "关于人工智能中的‘微调’（Fine-tuning），最精确的描述是：",
            optionA = "清除模型已学的所有常识，让它只能处理某个单一任务",
            optionB = "在已有的大预训练底座模型基础上，使用特定领域的较小规模高质量对齐数据集进行二次增量训练的过程",
            optionC = "通过每天修改一次系统内置提示词（System Prompt）以限制其回答",
            optionD = "对模型电脑硬件的散热和超频进行物理调节",
            correctAnswer = "B",
            explanation = "微调是指在经过海量语料预训练的模型底座（如 Llama / Gemini / GPT 等）基础之上，输入数千到数百万条专业质量的数据，进行局部的增量参数训练，使其更加适应特定的行业、任务要求或者是更强地对齐特定的行为模式。"
        )
    )
}
