/**
 * ExoPlayer 短视频播放 - MVI 架构说明
 * 
 * ====================================
 * MVI（Model-View-Intent）架构概述
 * ====================================
 * 
 * MVI 是一种响应式的单向数据流架构，确保应用状态的可预测性。
 * 
 * 核心组件：
 * 1. Intent（意图）- 用户交互或系统事件
 * 2. Model（模型）- 业务逻辑和状态管理
 * 3. View（视图）- UI展示，监听状态变化
 * 
 * ====================================
 * 项目文件结构
 * ====================================
 * 
 * exoplayerTest/
 * ├── ExoPlayerDemoActivity.kt          # View层 - 处理UI展示和用户交互
 * ├── VideoAdapter.kt                   # RecyclerView 适配器
 * ├── VideoItem.kt                      # 视频数据模型
 * └── mvi/
 *     ├── ExoPlayerIntent.kt            # Intent 定义 - 所有用户意图
 *     ├── ExoPlayerState.kt             # State 定义 - UI状态
 *     ├── ExoPlayerViewModel.kt         # ViewModel - 业务逻辑处理
 *     └── ExoPlayerRepository.kt        # Repository - 数据层
 * 
 * ====================================
 * 单向数据流
 * ====================================
 * 
 * User Interaction (Activity)
 *         ↓
 *    processIntent()
 *         ↓
 *    ExoPlayerViewModel (when语句处理Intent)
 *         ↓
 *    更新 State (MutableStateFlow)
 *         ↓
 *    状态流向 View (lifecycleScope.collect)
 *         ↓
 *    Activity 更新UI
 * 
 * ====================================
 * 核心类说明
 * ====================================
 * 
 * 1. ExoPlayerIntent.kt (Intent定义)
 *    ├── InitializePlayer        # 初始化播放器
 *    ├── PlayVideo(position)     # 播放指定位置的视频
 *    ├── PageSelected(position)  # 页面被选中
 *    ├── PausePlayer            # 暂停播放
 *    ├── ResumePlayer           # 继续播放
 *    └── ReleasePlayer          # 释放播放器资源
 * 
 * 2. ExoPlayerState.kt (State定义)
 *    └── ExoPlayerState
 *        ├── videoList        # 视频列表
 *        ├── currentPosition  # 当前播放位置
 *        ├── isPlaying       # 是否正在播放
 *        ├── isLoading       # 是否加载中
 *        ├── error           # 错误信息
 *        └── currentUrl      # 当前播放URL
 * 
 * 3. ExoPlayerViewModel.kt (Model层 - 业务逻辑)
 *    ├── state: StateFlow<ExoPlayerState>  # 对外暴露状态
 *    ├── processIntent()                    # 处理Intent入口
 *    ├── initializePlayer()                 # 初始化逻辑
 *    ├── playVideo()                        # 播放逻辑
 *    ├── pausePlayer()                      # 暂停逻辑
 *    ├── resumePlayer()                     # 恢复逻辑
 *    └── releasePlayer()                    # 释放资源
 * 
 * 4. ExoPlayerRepository.kt (数据层)
 *    └── getVideoList()  # 获取视频列表（可扩展为网络请求）
 * 
 * 5. ExoPlayerDemoActivity.kt (View层)
 *    ├── setupViewPager()           # 初始化ViewPager2
 *    ├── observeState()             # 订阅状态变化
 *    ├── updateAdapter()            # 更新适配器
 *    └── attachPlayerViewToCurrentPage()  # 将播放器视图附加到当前页面
 * 
 * ====================================
 * 流程示例：用户向下滑动切换视频
 * ====================================
 * 
 * 1. User swipes down
 *        ↓
 * 2. ViewPager2.OnPageChangeCallback.onPageSelected(position)
 *        ↓
 * 3. viewModel.processIntent(ExoPlayerIntent.PageSelected(position))
 *        ↓
 * 4. ViewModel处理Intent -> handlePageSelected() -> playVideo(position)
 *        ↓
 * 5. ViewModel更新State：
 *    _state.value = state.copy(
 *        currentPosition = position,
 *        isPlaying = true,
 *        currentUrl = videoUrl
 *    )
 *        ↓
 * 6. Activity的observeState()收到新State
 *        ↓
 * 7. attachPlayerViewToCurrentPage()被调用
 *        ↓
 * 8. UI更新 - 播放新视频
 * 
 * ====================================
 * MVI 架构的优点
 * ====================================
 * 
 * 1. 单向数据流
 *    - 数据流向清晰，易于理解和维护
 *    - 减少意外的副作用
 * 
 * 2. 可预测的状态管理
 *    - 每次状态变化都有对应的Intent
 *    - 易于调试和追踪状态变化
 * 
 * 3. 易于测试
 *    - ViewModel可独立测试
 *    - State是不可变的，便于验证
 * 
 * 4. 易于扩展
 *    - 新增功能只需添加Intent和对应处理
 *    - 不影响现有逻辑
 * 
 * 5. 易于实现Undo/Redo
 *    - 所有状态变化都有记录
 *    - 可以轻松实现历史管理
 * 
 * ====================================
 * 与其他架构的比较
 * ====================================
 * 
 * MVC (Model-View-Controller)
 * - Controller直接修改Model
 * - 数据流可能混乱，难以追踪
 * 
 * MVP (Model-View-Presenter)
 * - Presenter持有View引用，容易造成内存泄漏
 * - 难以处理异步操作
 * 
 * MVVM (Model-View-ViewModel)
 * - ViewModel和View有双向绑定
 * - 可能出现难以预测的状态变化
 * 
 * MVI (Model-View-Intent) ✓
 * - 单向数据流，最好的可预测性
 * - ViewModel不持有View引用
 * - 最适合响应式编程
 * 
 * ====================================
 * 扩展功能建议
 * ====================================
 * 
 * 1. 添加网络层
 *    - 修改Repository，从网络获取视频列表
 *    - 处理加载中和错误状态
 * 
 * 2. 添加缓存机制
 *    - 在Repository中添加本地缓存
 *    - 优先使用缓存数据
 * 
 * 3. 添加播放进度保存
 *    - 记录每个视频的播放进度
 *    - 恢复时继续播放
 * 
 * 4. 添加点赞、评论功能
 *    - 新增Intent: LikeVideo, CommentVideo等
 *    - 扩展State以记录这些状态
 * 
 * 5. 添加分析追踪
 *    - 在processIntent中添加分析代码
 *    - 追踪用户行为
 * 
 * ====================================
 * 相关依赖
 * ====================================
 * 
 * - androidx.lifecycle:lifecycle-viewmodel-ktx
 * - androidx.lifecycle:lifecycle-runtime-ktx
 * - androidx.media3:media3-exoplayer
 * - androidx.media3:media3-ui
 * - androidx.viewpager2:viewpager2
 * 
 */

