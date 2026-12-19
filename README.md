# To-Do-List

一个完整的 Android 待办事项清单（To-Do List）课程项目。v1.2 在 v1.1 账号闭环的基础上，升级为 **待办、时间轴、分类、统计、设置** 五个 Tab：支持按账号隔离的分类与待办、状态/分类/今天筛选、标题搜索、截止日期、完成时间轴、连续完成天数与统计分析。

> 基础技术方案：[技术方案.md](技术方案.md)  
> v1.1 账号体系与工程化闭环：[技术方案-工程化闭环.md](技术方案-工程化闭环.md)  
> v1.2 多视图与统计分析：[技术方案-v1.2-多视图与统计分析.md](技术方案-v1.2-多视图与统计分析.md)  
> 当前版本：v1.2.0（versionCode 3，数据库 version 3）

## 界面预览

| 待办列表 | 新建待办 |
| :---: | :---: |
| <img src="docs/screenshots/main.jpg" width="300" alt="待办列表界面截图"> | <img src="docs/screenshots/add_todo.jpg" width="300" alt="新建待办界面截图"> |

> 以上为较早版本（v1.0）的真机截图；v1.2 已改为五 Tab 界面（TODOLIST / 完成时间轴 / 分类管理 / 统计分析 / 设置），新的登录、五 Tab 与分类/统计截图将在真机验证后更新。

## 功能

### 账号与数据闭环

- 本地多用户账号：注册、登录、自动登录、退出登录。
- 密码使用 PBKDF2WithHmacSHA1 + 随机盐哈希，数据库不保存明文。
- 会话保存在 `todo_session` SharedPreferences，只保存 `user_id` 与 `username`。
- 所有待办、分类的查询与写入都带 `user_id`，账号之间不可见。
- 数据库从 version 2 升级到 version 3；旧的 v1.0/v1.1 数据自动迁移，已有待办归入兜底分类。

### 五个 Tab

- **待办**：概览卡（总计、进行中、已完成、完成率）；全部/未完成/已完成/今天筛选；分类筛选；搜索；待办列表；FAB 新增。
- **时间轴**：完成足迹（累计完成、连续天数、近 7 天完成）、近 7 天柱状图；近 7 天/近 30 天/全部与分类筛选；按日期分组的完成记录。
- **分类**：默认分类（工作、生活、学习、健康、其他）；支持添加、编辑、删除；每个分类显示待办数量；删除分类时待办迁移到兜底分类。
- **统计**：数据总览、本周/本月完成数、各分类的待办数与完成/进行中数量。
- **设置**：当前账号、退出登录、版本信息。

### 待办能力

- 新增/编辑待办支持标题、分类、截止日期（可选）、完成状态。
- 勾选完成会记录完成时间；取消完成会清空完成时间。
- 已完成事项显示删除线，删除/退出/删除分类均有二次确认。
- 无网络权限，数据仅保存在本机应用私有目录。

## 技术栈

| 层次 | 选型 |
| --- | --- |
| 语言 | Java 17 |
| 构建 | Gradle 8.9、Android Gradle Plugin 8.7.3 |
| 最低版本 | Android 7.0（API 24） |
| 目标版本 | Android 15（API 35） |
| 列表 | RecyclerView、ListAdapter、DiffUtil |
| 状态 | ViewModel、LiveData、Fragment 共享 ViewModel |
| 持久化 | Room 2.6.1（数据库 version 3） |
| 账号与安全 | users 表、PBKDF2、SharedPreferences 会话 |
| 时间 | `java.time` + core library desugaring |
| 界面 | XML、Material 3、ViewBinding、BottomNavigationView、MaterialDatePicker |

## 页面与 Intent 协议

| 流程 | 方式 | 说明 |
| --- | --- | --- |
| 应用启动 | LoginActivity（LAUNCHER） | 已登录则自动进入 MainActivity |
| 注册 / 登录 | LoginActivity ↔ RegisterActivity → MainActivity | 成功后保存会话并清空任务栈 |
| 退出登录 | 设置 Tab → LoginActivity | 清除会话，返回登录页 |
| 新增待办 | `Intent(this, AddTodoActivity.class)` | MainActivity 的 TodoFragment 发起 |
| 返回新增数据 | `setResult(RESULT_OK, data)`，Extra：`extra_title`、`extra_category_id`、`extra_due_date` | 回到待办页后写入 Room |
| 查看 / 编辑详情 | `putExtra("extra_todo_id", todo.getId())`（`DetailActivity.EXTRA_TODO_ID`） | 详情页按 id + userId 读取 |
| 详情保存 / 删除 | 写入 Room 后结束页面，列表由 LiveData 自动刷新 | 详情页不回传整条数据 |

## 工程结构

```text
app/src/main/java/com/example/todolist
├── LoginActivity.java / RegisterActivity.java
├── MainActivity.java             主宿主：顶部渐变标题栏 + 底部导航 + 5 个 Fragment
├── TodoFragment.java             待办列表、概览、筛选、搜索、FAB
├── TimelineFragment.java         完成时间轴与 7 天图表
├── CategoriesFragment.java       分类管理
├── StatsFragment.java            统计分析
├── SettingsFragment.java         账号、版本、退出登录
├── AddTodoActivity.java          新建待办：标题、分类、截止日期
├── DetailActivity.java           详情编辑：标题、分类、截止日期、完成状态
├── data
│   ├── User / UserDao / AuthRepository
│   ├── SessionManager
│   ├── Category / CategoryDao / CategoryDefaults / CategoryRepository
│   ├── Todo / TodoDao / TodoRepository
│   └── AppDatabase.java          数据库 version 3，MIGRATION_1_2 + MIGRATION_2_3
├── ui
│   ├── TodoViewModel.java        共享待办/分类状态与筛选条件
│   ├── AuthViewModel.java
│   ├── TodoAdapter.java
│   ├── TodoItemUi.java
│   └── BarChartView.java         自定义近 7 天柱状图
└── util
    ├── DateUtils.java
    ├── TodoInsights.java         过滤、统计、时间轴纯函数
    ├── TodoValidator.java / AuthValidator.java / PasswordHasher.java
    └── WindowInsetsHelper.java
```

## 架构

```text
LoginActivity / RegisterActivity
        │
        ▼
AuthViewModel → AuthRepository → UserDao / TodoDao / CategoryDao → Room
        │
        ▼
SessionManager（SharedPreferences）

MainActivity（宿主 + BottomNavigationView）
  ├── TodoFragment ──┐
  ├── TimelineFragment ├─ 共享 TodoViewModel（Activity 作用域）
  ├── CategoriesFragment ─────→ TodoRepository / CategoryRepository → Room（version 3）
  ├── StatsFragment ──┘          （过滤/统计/时间轴由 TodoInsights 纯函数计算）
  └── SettingsFragment
```

- Room 是唯一数据源：新增/完成/删除/分类变更后，所有 Tab 通过 LiveData 自动刷新；
- 筛选条件保存在共享 `TodoViewModel` 中，切换 Tab 不丢失；
- `TodoInsights` 负责过滤、统计、连续天数、时间轴分组等纯计算，可在 JVM 上单元测试；
- 分类删除在事务中先迁移待办再删除分类，兜底分类不可删除。

## 数据库与迁移

- Room 数据库：`todo.db`，version 3。
- 表：`users`、`categories`、`todos`。
- `todos` 新增 `category_id`（默认 0）、`due_date`（yyyy-MM-dd，可空）、`completed_at`（毫秒时间戳，可空）。
- `categories` 字段：`id`、`user_id`、`name`、`icon`、`color`、`sort_order`、`is_fallback`、`created_at`。
- v1.0 → v1.2 依次执行 `MIGRATION_1_2` 与 `MIGRATION_2_3`；v1.1 → v1.2 执行 `MIGRATION_2_3`。
- v1.1 已有用户的待办在迁移时归入各自账号的“其他”分类；v1.0 遗留待办在首个账号注册时被认领并归入其“其他”分类。
- v1.1 已完成待办回填 `completed_at = created_at`；新完成的时间由操作时的当前时间写入。
- 不使用 `fallbackToDestructiveMigration()`。

## 本地运行

环境要求：JDK 17、Android SDK（API 35）和 Android Studio（推荐使用最新稳定版）。

1. 使用 Android Studio 打开项目根目录，等待 Gradle 同步。
2. 选择模拟器或真机，运行 `app` 配置。
3. 首次启动进入登录页，先注册账号（自动登录）。
4. 如果手机已有旧版，**不要卸载**，直接覆盖安装新 APK；旧数据走数据库迁移，首个注册账号可认领 v1.0 遗留待办。
5. 或在命令行执行：

```bash
# macOS / Linux
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew lintDebug

# Windows PowerShell 或 CMD
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lintDebug
```

APK 位于 `app/build/outputs/apk/debug/app-debug.apk`。

## 校验与测试

- 单元测试：`AuthValidatorTest`（5）、`PasswordHasherTest`（4）、`TodoValidatorTest`（7）、`TodoInsightsTest`（4），共 20 项。
- 构建、单元测试与 Lint 均在本地通过。
- v1.1→v1.2 数据库迁移 SQL 已通过 SQLite 脚本级校验（users 表、categories 表、todos 新列、索引、默认分类与旧待办归属）。
- 设备端运行验证与 GUI 回归（登录、五 Tab、分类删除迁移、完成时间、跨周/跨月统计）仍需要在真机或模拟器上完成；当前开发环境没有模拟器。
- 工程化流程（CI、Release、迁移自动化测试等）的后续计划见 [技术方案-工程化闭环.md](技术方案-工程化闭环.md) 与 v1.2 方案。

## 已知限制与后续方向

- 单机、本地多用户；不包含云同步、找回密码、第三方登录。
- 时间轴与统计基于当前已完成待办，取消完成或删除待办后统计会相应减少；旧版本完成时间用创建时间回填。
- 尚未接入 Android 模拟器自动化测试与完整的 GitHub Release 流程；v1.2 的新界面截图待真机补充。
- 可继续扩展：截止日期提醒、完成事件历史、分类排序拖拽、导出导入、数据备份与云端同步。

## 仓库

- GitHub：<https://github.com/sb-8152/To-Do-List>
- 更新记录：[CHANGELOG.md](CHANGELOG.md)
