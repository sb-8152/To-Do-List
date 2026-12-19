# To-Do-List

一个经典的 Android 待办事项清单（To-Do List）课程项目：查看列表、新增待办、标记完成、删除，并在详情页查看和编辑。项目使用 **Java + XML + RecyclerView + Intent + Room** 实现，数据在应用重启后仍然保留。

> 完整的设计说明、架构图、需求分析和测试用例见 [技术方案.md](技术方案.md)。

## 界面预览

| 待办列表 | 新建待办 |
| :---: | :---: |
| <img src="docs/screenshots/main.jpg" width="300" alt="待办列表界面截图"> | <img src="docs/screenshots/add_todo.jpg" width="300" alt="新建待办界面截图"> |

> 以上为真机运行截图。

## 功能

- 待办列表：RecyclerView 展示全部待办；未完成在前，同状态下新创建的在前。
- 新增待办：点击右下角 FAB 进入新建页，输入标题后保存；`AddTodoActivity` 通过 `setResult` 把标题放入 Intent 返回给主界面。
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
| 持久化 | Room 2.6.1 |
| 界面 | XML、Material 3、ViewBinding |
| 页面跳转 | 显式 Intent、Activity Result API |

## 页面与 Intent 协议

| 流程 | Intent | 方向 / 结果 |
| --- | --- | --- |
| 新增待办 | `Intent(this, AddTodoActivity.class)` | `MainActivity → AddTodoActivity` |
| 返回新增标题 | `setResult(RESULT_OK, data)`，Extra：`extra_title`（`AddTodoActivity.EXTRA_TITLE`） | `AddTodoActivity → MainActivity` |
| 查看 / 编辑详情 | `putExtra("extra_todo_id", todo.getId())`（`DetailActivity.EXTRA_TODO_ID`） | `MainActivity → DetailActivity` |
| 详情保存 / 删除 | 写入 Room 后结束页面，列表由 LiveData 自动刷新 | 详情页无需回传整条数据 |

## 工程结构

```text
app/src/main/java/com/example/todolist
├── MainActivity.java            列表页
├── AddTodoActivity.java         新建页
├── DetailActivity.java          详情页
├── data
│   ├── Todo.java                Room Entity
│   ├── TodoDao.java             查询与增删改
│   ├── AppDatabase.java         数据库单例
│   └── TodoRepository.java      线程调度与统一数据入口
├── ui
│   ├── TodoViewModel.java       ViewModel
│   └── TodoAdapter.java         ListAdapter + DiffUtil
└── util
    ├── TodoValidator.java       标题校验
    └── WindowInsetsHelper.java  系统栏 / 输入法边距处理
```

主要布局：`activity_main.xml`、`activity_add_todo.xml`、`activity_detail.xml`、`item_todo.xml`。

## 架构

```text
UI（Activity / RecyclerView / Adapter）
  │ 观察 LiveData，发送用户操作
  ▼
ViewModel（TodoViewModel）
  ▼
Repository（TodoRepository，单线程写库）
  ▼
Room（TodoDao → SQLite）
```

Room 是唯一数据源：ListAdapter 只负责展示，写库成功后 LiveData 自动推送新列表；详情页通过 `EXTRA_TODO_ID` 读取最新数据，避免传递整个对象导致状态过期。

## 本地运行

环境要求：JDK 17、Android SDK（API 35）和 Android Studio（推荐使用最新稳定版）。

1. 使用 Android Studio 打开本项目根目录，等待 Gradle 同步完成。
2. 选择模拟器或真机，运行 `app` 配置。
3. 或在命令行执行：

```bash
# macOS / Linux
./gradlew assembleDebug
./gradlew testDebugUnitTest

# Windows PowerShell 或 CMD
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
```

生成的 APK 位于 `app/build/outputs/apk/debug/app-debug.apk`。

## 校验与测试

- 标题规则：去除首尾空白后长度为 1 到 100 个字符；全角空格同样视为空白。
- 单元测试：`TodoValidatorTest` 覆盖空值、空白、超长与边界长度。
- 手动测试用例（TC-01 至 TC-15）见 [技术方案.md](技术方案.md) 第 9 章。
- 模拟器/真机建议重点验证：新增后杀进程重启、勾选完成、删除确认、详情编辑、旋转屏幕、快速连续点击。

## 已知限制与后续方向

- 当前为单机单用户应用，不包含账号、云同步与提醒。
- 可在现有结构上扩展截止日期与提醒、分类/优先级、搜索排序、左滑删除与撤销、批量操作、导出导入（JSON/CSV）等，具体见技术方案第 12 章。
- 详情页的保存与删除在后台线程写库后立即结束页面；如对“点击后立刻强杀进程也不丢数据”有更严格的要求，可在 Repository 增加写入完成回调后再关闭页面。

## 仓库

- GitHub：<https://github.com/sb-8152/To-Do-List>
