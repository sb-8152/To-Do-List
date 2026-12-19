# To-Do-List

一个完整的 Android 待办事项清单（To-Do List）课程项目。应用已从单用户演示升级为本地多用户闭环：**注册 → 登录 → 自动登录 → 按账号隔离的待办管理 → 退出登录**；数据通过 Room 持久化，退出或重新打开应用后仍然保留。

> 基础技术方案：[技术方案.md](技术方案.md)  
> v1.1 账号体系与工程化闭环：[技术方案-工程化闭环.md](技术方案-工程化闭环.md)  
> v1.2 多视图、分类与统计分析（设计稿）：[技术方案-v1.2-多视图与统计分析.md](技术方案-v1.2-多视图与统计分析.md)  
> 当前版本：v1.1.0（versionCode 2）

## 界面预览

| 待办列表 | 新建待办 |
| :---: | :---: |
| <img src="docs/screenshots/main.jpg" width="300" alt="待办列表界面截图"> | <img src="docs/screenshots/add_todo.jpg" width="300" alt="新建待办界面截图"> |

> 以上为 v1.0 真机截图；v1.1 新增登录、注册页面以及主界面的用户名展示，最新截图将在真机验证后补充。

## 功能

### 账号与闭环

- 本地多用户账号：支持注册、登录、自动登录和退出登录。
- 用户名规则：2–20 位字母、数字、下划线或汉字；去首尾空白、统一转小写，大小写不敏感。
- 密码安全：密码经 PBKDF2WithHmacSHA1 + 16 字节随机盐哈希后保存，数据库不存明文。
- 登录态：SharedPreferences 只保存 `user_id` 和 `username`；重新打开应用自动进入列表，退出后清除。
- 数据隔离：待办的查询、更新、删除都带 `user_id` 条件，账号 A 无法访问账号 B 的数据。
- 旧数据迁移：从 v1.0 覆盖安装后，v1.0 的遗留待办会在首个新账号注册时自动归属该账号。
- 页面保护：`MainActivity`、注册页和子页面均不对外导出，未登录时自动回到登录页。

### 待办功能

- 待办列表：RecyclerView 展示当前账号的待办；未完成在前，同状态下新创建的在前。
- 新增待办：点击右下角 FAB 进入新建页，输入标题后保存；`AddTodoActivity` 通过 `setResult` 把标题放入 Intent 返回主界面。
- 标记完成：勾选列表项复选框即可完成或取消完成，已完成事项显示删除线。
- 删除待办：列表项删除按钮或详情页删除，均需二次确认。
- 查看 / 编辑：点击列表项进入详情页，可修改标题与完成状态。
- 持久化：Room 数据库保存数据，应用退出或进程被回收后重新打开仍然可见。
- 空状态、输入校验、旋屏状态保持、深色模式（跟随系统）。
- 无网络权限，数据仅保存在应用私有目录。

## 技术栈

| 层次 | 选型 |
| --- | --- |
| 语言 | Java 17 |
| 构建 | Gradle 8.9、Android Gradle Plugin 8.7.3 |
| 最低版本 | Android 7.0（API 24） |
| 目标版本 | Android 15（API 35） |
| 列表 | RecyclerView、ListAdapter、DiffUtil |
| 状态 | ViewModel、LiveData |
| 持久化 | Room 2.6.1（数据库 version 2） |
| 账号与安全 | users 表、PBKDF2WithHmacSHA1、SharedPreferences 会话 |
| 界面 | XML、Material 3、ViewBinding |
| 页面跳转 | 显式 Intent、Activity Result API |

## 页面与 Intent 协议

| 流程 | 方式 | 说明 |
| --- | --- | --- |
| 应用启动 | LoginActivity（LAUNCHER） | 已登录则自动进入 MainActivity |
| 注册 | LoginActivity → RegisterActivity | 成功后自动登录并清空任务栈进入主界面 |
| 登录 | LoginActivity → MainActivity | 成功后保存会话并清空任务栈 |
| 退出登录 | MainActivity 菜单 / 确认对话框 → LoginActivity | 清除会话，返回登录页 |
| 新增待办 | `Intent(this, AddTodoActivity.class)` | `MainActivity → AddTodoActivity` |
| 返回新增标题 | `setResult(RESULT_OK, data)`，Extra：`extra_title`（`AddTodoActivity.EXTRA_TITLE`） | `AddTodoActivity → MainActivity` |
| 查看 / 编辑详情 | `putExtra("extra_todo_id", todo.getId())`（`DetailActivity.EXTRA_TODO_ID`） | `MainActivity → DetailActivity` |
| 详情保存 / 删除 | 写入 Room 后结束页面，列表由 LiveData 自动刷新 | 详情页无需回传整条数据 |

## 工程结构

```text
app/src/main/java/com/example/todolist
├── LoginActivity.java            登录页 / 自动登录入口
├── RegisterActivity.java         注册页
├── MainActivity.java             待办列表页（带登录守卫与退出菜单）
├── AddTodoActivity.java          新建页
├── DetailActivity.java           详情页
├── data
│   ├── User.java                 users 表实体
│   ├── UserDao.java              按用户名查询 / 插入用户
│   ├── AuthRepository.java       注册、登录、事务、旧待办认领
│   ├── SessionManager.java       登录态 SharedPreferences
│   ├── Todo.java                 todos 表实体（含 user_id）
│   ├── TodoDao.java              按用户范围的查询与增删改
│   ├── AppDatabase.java          数据库单例、version 2、Migration 1→2
│   └── TodoRepository.java       待办数据的线程调度与统一入口
├── ui
│   ├── AuthViewModel.java        登录/注册 loading 与结果
│   ├── TodoViewModel.java        当前用户待办状态与操作
│   └── TodoAdapter.java          ListAdapter + DiffUtil
└── util
    ├── AuthValidator.java        用户名与密码规则
    ├── PasswordHasher.java       随机盐、PBKDF2 哈希与校验
    ├── TodoValidator.java        标题校验
    └── WindowInsetsHelper.java   系统栏 / 输入法边距处理
```

主要布局：`activity_login.xml`、`activity_register.xml`、`activity_main.xml`、`activity_add_todo.xml`、`activity_detail.xml`、`item_todo.xml`。

## 架构

```text
LoginActivity / RegisterActivity
        │
        ▼
AuthViewModel → AuthRepository → UserDao / TodoDao ─┐
        │                                          ├─→ Room（todo.db v2）
        ▼                                          │
SessionManager（SharedPreferences）                 │
                                                   │
MainActivity → TodoViewModel → TodoRepository → TodoDao ─┘
        │
        ├─→ AddTodoActivity（Intent 结果回传）
        └─→ DetailActivity（EXTRA_TODO_ID）
```

Room 是待办数据的唯一数据源：ListAdapter 只负责展示，写库成功后 LiveData 自动推送新列表；详情页通过 `EXTRA_TODO_ID` 读取当前账号的待办，避免传递整个对象导致状态过期。

## 数据与迁移

- 数据库 `todo.db` 从 version 1 升到 version 2。
- 新增 `users` 表：`id`、`username`（唯一索引）、`password_hash`、`salt`、`created_at`。
- `todos` 表增加 `user_id` 列（默认 0，普通索引）；新待办的 `user_id` 为当前登录用户。
- 迁移由 `AppDatabase.MIGRATION_1_2` 显式执行，不使用 `fallbackToDestructiveMigration`。
- 迁移后 `user_id = 0` 的旧待办在首个账号注册事务中被认领；后续账号看不到这些旧数据。
- 会话文件 `todo_session` 只保存 `user_id` 与 `username`，不保存密码。

## 本地运行

环境要求：JDK 17、Android SDK（API 35）和 Android Studio（推荐使用最新稳定版）。

1. 使用 Android Studio 打开项目根目录，等待 Gradle 同步完成。
2. 选择模拟器或真机，运行 `app` 配置。
3. 首次启动会进入登录页，先注册一个账号；注册成功后会自动登录。
4. 如果手机上已安装 v1.0，**不要卸载**，直接覆盖安装 v1.1，再用新注册的首个账号登录，即可看到并认领旧待办。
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

生成的 APK 位于 `app/build/outputs/apk/debug/app-debug.apk`。

## 安全说明

- 数据库只保存密码哈希与盐；哈希在后台线程计算，界面有加载状态。
- 登录失败统一提示“用户名或密码错误”，不区分用户名不存在与密码错误。
- 所有待办 SQL 都带 `user_id` 条件，即使伪造其他账号的待办 id 也无法读写。
- `MainActivity` 与子页面 `exported=false`；退出登录会清空会话并清空任务栈。
- 当前未接入数据库加密、云端同步和密码找回；这些属于后续演进内容。

## 校验与测试

- 标题规则：去除首尾空白后长度为 1 到 100 个字符；全角空格同样视为空白。
- 用户名 / 密码规则：`AuthValidatorTest`（5 项）覆盖规范化、大小写、非法字符、边界长度、密码匹配。
- 密码哈希：`PasswordHasherTest`（4 项）覆盖随机盐、确定性、错误密码、不同盐。
- 标题校验：`TodoValidatorTest`（7 项）。
- 共 16 项单元测试，命令：`.\gradlew.bat testDebugUnitTest`。
- 迁移 SQL 已做脚本级校验（v1 数据 → v2 结构 → 首个用户认领 → 第二个用户隔离），见 v1.1 技术方案第 4、8 章。
- 模拟器 / 真机建议重点验证：注册、登录、错误密码、自动登录、退出、账号隔离、v1.0 覆盖安装认领、旋屏、连续点击。
- 工程化流程（CI、版本发布、迁移自动化测试等）的完整计划见 [技术方案-工程化闭环.md](技术方案-工程化闭环.md)。

## 已知限制与后续方向

- 当前为单机、本地多用户应用，不包含云同步、多设备同步、找回密码与第三方登录。
- 密码哈希使用 PBKDF2WithHmacSHA1 以兼容 minSdk 24；后续可评估升级到更强的 KDF 或引入数据库加密。
- 尚未接入 Android 模拟器自动化测试与完整的 GitHub Release 流程；相关设计已写入 v1.1 方案。
- 可在现有结构上扩展截止日期与提醒、分类/优先级、搜索排序、左滑删除与撤销、批量操作、导出导入（JSON/CSV）等。

## 仓库

- GitHub：<https://github.com/sb-8152/To-Do-List>
- 更新记录：[CHANGELOG.md](CHANGELOG.md)
