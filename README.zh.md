<div align="center">
  <img src="logo.png" width="144" height="144" alt="Open UI Messages" />
  <h1>Open UI Messages</h1>
  <p><b>轻量、隐私优先的开源 Android 短信客户端。</b></p>
  <p>借鉴 One UI 的清晰设计，不含 Google 服务、遥测或跟踪。</p>
</div>

<p align="center">
  <a href="README.md"><img alt="English" src="https://img.shields.io/badge/English-EN-2ea44f?style=for-the-badge"></a>
  <a href="README.ru.md"><img alt="Русский" src="https://img.shields.io/badge/Русский-RU-3b82f6?style=for-the-badge"></a>
  <a href="README.zh.md"><img alt="中文" src="https://img.shields.io/badge/中文-ZH-e11d48?style=for-the-badge"></a>
  <a href="README.es.md"><img alt="Español" src="https://img.shields.io/badge/Español-ES-f59e0b?style=for-the-badge"></a>
  <a href="README.tr.md"><img alt="Türkçe" src="https://img.shields.io/badge/Türkçe-TR-14b8a6?style=for-the-badge"></a>
  <a href="README.uk.md"><img alt="Українська" src="https://img.shields.io/badge/Українська-UA-6366f1?style=for-the-badge"></a>
  <a href="README.kk.md"><img alt="Қазақша" src="https://img.shields.io/badge/Қазақша-KK-0ea5e9?style=for-the-badge"></a>
</p>

---

## 这是什么？

**Open UI Messages** 是一款使用 Kotlin 和 Jetpack Compose 开发的简洁短信应用。它**只支持 SMS**：没有 MMS、没有 PDU 解析、没有云服务、没有隐藏的网络请求。

本项目属于 **Open UI Project** 家族——无遥测、开源的系统应用替代品。

## 隐私设计

- 不使用 **Google Play Services** 或专有 SDK。
- 无遥测、分析、广告或崩溃上报。
- 不申请网络权限，也不包含网络库。
- 不进行消息或草稿的云备份（`allowBackup=false`）。
- 短信保存在系统的 Telephony 数据库中。
- 联系人偏好仅保存在应用沙箱内。

## 功能

- 通过 Android 标准 API 发送和接收普通 SMS。
- 支持设为默认短信应用（`RoleManager.ROLE_SMS`）。
- 会话列表、搜索和自定义分组。
- 联系人页面：收藏、手机/SIM 存储、回收站、通话记录。
- **幽灵模式**——阅读收到的短信但不标记为已读。
- 草稿自动保存。
- 两种界面风格：
  - **OpenUI Project Style**——借鉴 One UI 的紧凑深色界面。
  - **Material 3 Expressive**——内置 Monet 引擎的 Material You。
- 自定义应用壁纸（照片、GIF 或视频）。
- 支持英语、俄语、西班牙语、土耳其语、中文、乌克兰语、哈萨克语。

## 技术栈

Kotlin、Jetpack Compose、Material 3、`android.telephony`、`android.provider.Telephony`、`RoleManager`、Coil、Gradle/R8。

不包含 Room、Retrofit、OkHttp、Moshi 等网络或存储框架。

## 要求

- Android 7.0（API 24）或更高版本。
- 读取、接收和发送短信的权限。
- 若要将收到的短信写入系统数据库，请授予默认短信应用角色。

> 本项目有意不支持 MMS。保留一个空的 receiver 仅因为 Android 要求默认短信应用声明它。

## 构建

```bash
git clone https://github.com/Open-UI-Project/Messages.git
cd Messages

gradle :app:assembleDebug
gradle :app:assembleRelease
```

APK 输出：
- `app/build/outputs/apk/debug/app-debug.apk`
- `app/build/outputs/apk/release/app-release-unsigned.apk`

签名信息可通过 `KEYSTORE_PATH`、`STORE_PASSWORD`、`KEY_ALIAS`、`KEY_PASSWORD` 提供。

## 参与贡献

欢迎提交 Issue 和 Pull Request。请保持项目：
- 仅支持 SMS；
- 不含 Google 服务和遥测；
- 轻量（避免不必要的依赖）；
- 可访问并完成本地化。

## 许可证

Open UI Project — 基于 **GPL-3.0** 的开源项目。

---

<p align="center"><sub>由 Open UI Project 社区用心制作。</sub></p>
