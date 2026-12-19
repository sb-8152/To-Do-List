# Changelog

本文件记录用户可见的功能变化和重要的工程变更。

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
