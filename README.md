# TG Compose — Material 3 Expressive / Miuix 双主题 Telegram 客户端

基于 **TDLib** 与 Jetpack Compose 从零编写的非官方客户端。按官方 Android 客户端的信息架构组织：认证 → 会话列表（侧边抽屉）→ 聊天页，设置独立成树。

> 不是官方 Telegram Android 的 fork：官方是纯 View/Java + 自研 `.attheme`，无法直接承载 MD3E / Miuix 两套 Compose 设计系统。

## 已实现

**账号与数据（真实 TDLib）**
- `io.github.tdlib-android:core:0.1.7`（内置 TdApi / Client 与 4 ABI `libtdjni.so`）+ `:ktx` 的 `TdClient`（suspend `send` / `SharedFlow<Update>`）
- 完整授权状态机：手机号 → 验证码 → 两步验证 → 其他设备确认 / 注册 → 就绪；`GetMe` 拉取账号信息；`LogOut`
- 会话列表：`GetChats(ChatListMain)` + `GetChat`，按 `positions.order` 排序；监听 `UpdateNewChat` / `UpdateChatLastMessage` / `UpdateChatPosition` / `UpdateChatReadInbox` / `UpdateChatTitle` 增量刷新
- 聊天页：`OpenChat` / `GetChatHistory` / `ViewMessages` / `CloseChat`，消息气泡与发送（`SendMessage` + `InputMessageText`），`UpdateNewMessage` / `UpdateMessageSendSucceeded` / `UpdateDeleteMessages` 实时更新
- 连接状态与错误流统一展示

**页面结构（对齐官方客户端）**
- 认证页（分步表单）
- 会话列表：侧边抽屉（账号、收藏的消息、外观、设置、深色模式）、搜索、未读数、时间、FAB
- 聊天页：消息气泡、发送框、返回、实时刷新
- 设置树：设置主页（账号 / 常规 / 外观 / 其他）→ 通用、通知和声音、隐私和安全、数据和存储、设备、语言、外观设置、关于
- 自写返回栈 + `BackHandler`，不再所有内容挤在一页

**外观**
- `TgUi` 抽象层：所有屏幕只写一遍，`M3eUi` 与 `MiuixUi` 两套实现，切换风格即时换整套组件
- MD3E：material3 1.5.0、Expressive 形状/排版、`LargeTopAppBar`、`ModalNavigationDrawer`、`FilterChip`
- Miuix：miuix 0.9.2 的 `Scaffold` / `SmallTopAppBar` / `Card` / `SwitchPreference` / `MiuixTheme`
- 莫奈取色：Android 12+ 壁纸动态色（MD3E `dynamicLight/DarkColorScheme`，Miuix `MonetSystem` + `keyColor=null`）；低版本回退内置配色
- 7 套预设配色：奶油蓝、樱花粉、抹茶绿、海盐蓝、橘子汽水、薰衣草、燕麦极简；Miuix 侧用预设主色作 `keyColor` 种子
- ColorBlender 风格调和算法 6 种（Classic / Analogue / Complementary / Triadic / SplitComplementary / Square）
- 深色模式（跟随系统 / 强制）、字号偏好，全部 DataStore 持久化
- 设置分区的本地开关（通知、隐私、数据、语言等）同样持久化

## 配置 API 凭据

从 https://my.telegram.org 获取自己的 `api_id` / `api_hash`，写入项目根目录 `local.properties`（已被 gitignore）：

```properties
sdk.dir=/path/to/Android/sdk
telegram.apiId=123456
telegram.apiHash=0123456789abcdef0123456789abcdef
```

未配置时应用进入**明确标注的演示模式**：可完整浏览多页面结构与双主题，聊天为本地示例数据，发送只写入本地。

## 构建

JDK 17、Android SDK 37（build-tools 36.0.0）、Gradle 9.4.1、AGP 9.1.1（内置 Kotlin）。

```bash
gradle :app:assembleDebug
```

APK：`app/build/outputs/apk/debug/app-debug.apk`。GitHub Actions 每次 push 自动构建并上传 APK 与日志，失败会把日志贴进 issue。

## 版本

| | |
|---|---|
| AGP / Gradle | 9.1.1 / 9.4.1 |
| Kotlin / Compose BOM | 2.3.20 / 2026.05.01 |
| material3 / miuix | 1.5.0 / 0.9.2 |
| TDLib (core / ktx) | 0.1.7（内含 TDLib 1.8.73） |
| compileSdk / minSdk | 37 / 26 |

## 当前边界

媒体下载与播放、语音/视频通话、群组管理、联系人、 Stories、机器人、插件等官方客户端的全部功能尚未实现；设置中的账号相关策略仍以服务端为准。这是可持续扩展的完整骨架，不是官方客户端的等价替代。

## 许可与声明

Apache-2.0。TDLib 为 Boost 1.0，miuix 为 Apache-2.0。非官方项目：使用自己的 `api_id`，不要冒用 Telegram 名称与纸飞机图标，并保持源码公开。
