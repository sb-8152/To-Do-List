# Changelog

本文件记录用户可见的功能变化和重要的工程变更。

## [1.2.0] - 2026-12-19

### Added

- 五 Tab 主界面：待办、时间轴、分类、统计、设置（BottomNavigationView + 5 个 Fragment）。
- 待办页概览卡、状态/分类/今天筛选、标题搜索、分类与截止日期编辑。
- 分类管理：默认分类、分类增删改、待办数量、删除分类时迁移待办到兜底分类。
- 完成时间记录与时间轴：累计完成、连续天数、近 7 天完成、近 7 天柱状图、范围/分类筛选、按日期分组的记录。
- 统计分析：总览、本周/本月完成数、分类统计。
- 设置页：当前账号、版本信息、退出登录。
- `java.time` 日期计算与 core library desugaring。

### Changed

- Room 数据库升级到 version 3（`categories` 表、`todos.category_id / due_date / completed_at`）。
- 新增 `MIGRATION_2_3`；v1.0 → v3 采用 1→2→3 链式迁移，旧待办归入兜底分类。
- 版本号更新为 1.2.0（versionCode 3）。
- 主界面改为宿主 + Fragment；原工具栏退出入口移动到设置页。
- 新增 `TodoInsightsTest`，单元测试共 20 项。

## [1.1.0] - 2026-12-19

### Added

- 本地账号体系：注册、登录、自动登录与退出登录。
- 密码使用 PBKDF2WithHmacSHA1 + 16 字节随机盐哈希，数据库只保存盐与哈希。
- 多用户数据隔离：每条待办归属一个账号，查询、更新、删除均带 `user_id` 条件。
- 数据库 v1 → v2 迁移：新增 users 表、todos.user_id 列与索引；首个注册账号自动认领 v1.0 遗留待办。
- 会话管理：SharedPreferences 保存 `user_id` 与 `username`，退出时清除。
- AuthValidator、PasswordHasher 单元测试。
- 登录页、注册页和主界面退出确认对话框。

### Changed

- 应用入口改为 LoginActivity，MainActivity 与 AddTodoActivity、DetailActivity 不再对外导出。
- 主界面工具栏显示当前登录用户名，并增加“退出登录”菜单。
- 应用版本号更新为 1.1.0（versionCode 2）。
- 数据访问全部改为按用户范围执行。

## [1.0.0] - 2026-12-19

### Added

- 待办列表、新增、标记完成、删除、详情查看与编辑。
- RecyclerView + ListAdapter + DiffUtil 列表展示。
- Intent 页面跳转与 Activity Result API 结果回传。
- Room 持久化、ViewModel/LiveData、Repository 后台线程写库。
- 标题校验、空状态、旋屏状态保持、Android 15 edge-to-edge 适配。
- 技术方案、README 与真机截图。
