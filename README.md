# KazeFZ

KazeFZ 是一个面向 Paper/Spigot 1.21.x 的权限分支执行插件，用来按照玩家权限节点或权限组，静默执行不同的命令分支。

## 功能概览

- 支持创建、删除、查看、编辑分支组。
- 每个分支组可以配置多条命令，并为每条命令设置所需权限。
- 支持两类权限判断：
  - 标准权限节点，例如 `example.permission`
  - `PermissionGroup` 插件中的权限组
- 支持三种执行方式：
  - 玩家自身权限执行
  - 临时 OP 执行
  - 控制台执行
- 提供 GUI 编辑器与聊天输入流程，方便在游戏内维护分支规则。
- 支持 `{player}`、`(player)`、`%player%` 占位符替换。
- 分支数据会持久化到插件数据目录中的 `branches.yml`。

## 命令

- `/fz create <名称>` 创建分支组
- `/fz edit <名称>` 打开分支组编辑 GUI
- `/fz delete <名称>` 删除分支组
- `/fz add <分支组> <权限> <命令>` 直接添加命令规则
- `/fz remove <分支组> <索引>` 删除命令规则
- `/fz info <分支组>` 查看分支详情
- `/fz open <玩家> <分支组>` 按匹配结果为目标玩家执行分支命令
- `/fz list` 列出所有分支组
- `/fz reload` 热重载

## 权限

- `kazefz.use`
- `kazefz.admin`

## 项目结构

- `src/main/java/com/kazemar/kazefz/KazeFZ.java` 插件入口
- `src/main/java/com/kazemar/kazefz/manager` 分支、输入、执行管理
- `src/main/java/com/kazemar/kazefz/gui` 游戏内编辑界面
- `src/main/java/com/kazemar/kazefz/listener` GUI 与聊天输入监听
- `src/main/resources/plugin.yml` 插件声明
- `src/main/resources/config.yml` 消息与基础配置

## 构建

需要 JDK 21 和 Maven：

```bash
mvn clean package
```

## 兼容性

- Minecraft / API：1.21.x
- Java：21
- 可选联动：`PermissionGroup`
