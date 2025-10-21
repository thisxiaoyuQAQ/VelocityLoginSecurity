# VelocityLoginSecurity

VelocityLoginSecurity是一个基于Velocity代理服务器的Minecraft插件，用于控制玩家在完成登录验证之前的操作权限，提供增强的服务器安全管理功能。

## 功能特性

- **登录限制管理**：玩家连接时自动进入限制状态，需要通过验证后才能获得完整权限
- **权限控制**：限制状态下玩家无法聊天、执行非登录命令、切换服务器
- **服务器重定向**：自动将新连接的受限玩家重定向到临时服务器
- **管理员命令**：提供命令让管理员可以手动控制玩家的登录状态
- **消息发送**：支持向指定玩家或所有玩家发送格式化消息
- **标题显示**：支持向玩家显示格式化的标题和副标题

## 安装方法

1. 确保你的Minecraft服务器已经安装了Velocity代理服务器
2. 将编译好的VelocityLoginSecurity.jar文件放入Velocity服务器的`plugins`目录中
3. 重启Velocity服务器，插件将自动加载

## 命令说明

### 登录管理命令

- **/endlogin <玩家名>** 或 **/finishlogin <玩家名>**
  - 解除指定玩家的登录限制
  - 权限需求：`loginhelper.use`
  - 使用示例：`/endlogin Steve`

- **/forcelogin <玩家名>** 或 **/restrictlogin <玩家名>**
  - 强制限制指定玩家的登录状态
  - 权限需求：`loginhelper.use`
  - 使用示例：`/forcelogin Alex`

### 消息和标题命令

- **/vtell <玩家名> <消息>**
  - 向指定玩家发送格式化消息
  - 使用`all`或`@a`作为玩家名可以向所有玩家发送消息
  - 支持使用`&`符号进行消息格式化（如`&c红色消息`）
  - 权限需求：`loginhelper.use`
  - 使用示例：`/vtell Steve &a欢迎回来！` 或 `/vtell all &6服务器即将重启，请做好准备`

- **/vtitle <玩家名> <标题> [副标题]**
  - 向指定玩家显示格式化标题和可选的副标题
  - 使用`all`或`@a`作为玩家名可以向所有玩家显示标题
  - 支持使用`&`符号进行文本格式化
  - 权限需求：`loginhelper.use`
  - 使用示例：`/vtitle Alex &b欢迎! &7感谢您的到来`

## 工作流程

1. 玩家连接到Velocity代理服务器
2. 插件自动将玩家添加到限制列表中
3. 玩家被重定向到配置中的第一个服务器（通常是登录服务器）
4. 在限制状态下，玩家无法：
   - 发送聊天消息
   - 执行除登录/注册外的命令
   - 切换到其他服务器
5. 管理员可以使用`/endlogin`命令解除玩家限制，玩家获得完整权限
6. 解除限制后，玩家可以正常聊天、执行命令和切换服务器

## 配置说明

VelocityLoginSecurity使用Velocity的服务器连接顺序配置来确定临时服务器和目标服务器：
- 第一个配置的服务器作为临时登录服务器
- 第二个配置的服务器作为登录成功后应去的服务器

在Velocity的`velocity.toml`配置文件中，可以通过以下方式设置服务器连接顺序：

```toml
attempt_connection_order = ["login-server", "lobby-server", "survival-server"]
```

## 权限节点

- **loginhelper.use**
  - 允许使用插件的所有命令功能
  - 建议只分配给管理员组

## 开发信息

### 技术栈

- Java
- Velocity API
- Adventure API（用于文本格式化）

### 项目结构

```
com.xiaoyu/
├── LoginHelper.java          # 主插件类
├── commands/
│   ├── EndLoginCommand.java  # 解除登录限制命令
│   ├── ForceLoginCommand.java # 强制登录限制命令
│   ├── VTellCommand.java     # 消息发送命令
│   └── VTitleCommand.java    # 标题显示命令
├── listeners/
│   └── PlayerListener.java   # 玩家事件监听器
└── managers/
    └── LoginManager.java     # 登录管理器
```

## 构建项目

使用Gradle构建项目：

```bash
./gradlew build
```

编译后的JAR文件将位于`build/libs/`目录中。

## 版本信息

- 当前版本：1.0.0
- 开发者：Yu
- 描述：Enhanced player login security for Velocity proxy servers

## 许可证

[MIT License](LICENSE)