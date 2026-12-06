<div align="center">
  <img src="logo.png" width="144" height="144" alt="Open UI Messages" />
  <h1>Open UI Messages</h1>
  <p><b>A lightweight, private, open-source SMS client for Android.</b></p>
  <p>Inspired by the clarity of One UI — without Google services, telemetry or tracking.</p>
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

## ✨ What is this?

**Open UI Messages** is a clean SMS application built with Kotlin and Jetpack Compose. It is deliberately **SMS-only**: no MMS, no PDU parsing, no cloud, no hidden network calls.

The project is part of the **Open UI Project** family — open, telemetry-free alternatives to the default apps that ship with phones.

## 🔒 Privacy by design

- **No Google Play Services** and no proprietary SDKs.
- **No telemetry**, analytics, advertising or crash-reporting services.
- **No internet permissions**, no networking libraries in the app.
- **No cloud backup** of messages or drafts (`allowBackup=false`).
- SMS data stays in the system Telephony provider on your device.
- Contact preferences stay inside the app sandbox.

## 💬 Features

- Send and receive plain SMS through the standard Android APIs.
- Default SMS app support (`RoleManager.ROLE_SMS`).
- Conversation list, search and custom conversation groups.
- Built-in contacts screen: favourites, SIM/phone storage, trash, call history.
- Ghost Mode — read incoming SMS without marking them as read.
- SMS draft autosave.
- Two independent design styles:
  - **OpenUI Project Style** — compact, dark, One UI-inspired interface.
  - **Material 3 Expressive** — Material You with a built-in Monet engine.
- Custom app wallpaper (photo, GIF or video).
- Localised into English, Russian, Spanish, Turkish, Chinese, Ukrainian and Kazakh.

## 🧱 Tech stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Messages | `android.telephony`, `android.provider.Telephony` |
| Default role | `android.app.role.RoleManager` |
| Images | Coil |
| Build | Gradle, AGP, R8 |

No Room, Retrofit, OkHttp, Moshi or other networking/storage frameworks are bundled.

## 📱 Requirements

- Android 7.0 (API 24) or newer.
- SMS permissions for reading, receiving and sending messages.
- To store received messages in the system database, grant the app the **default SMS** role.

> MMS is intentionally not supported. A tiny placeholder receiver exists only because Android requires it for default-SMS eligibility.

## 🛠 Building

```bash
git clone https://github.com/Open-UI-Project/Messages.git
cd Messages

# Debug APK
gradle :app:assembleDebug

# Release APK (R8 enabled)
gradle :app:assembleRelease
```

Output:
- `app/build/outputs/apk/debug/app-debug.apk`
- `app/build/outputs/apk/release/app-release-unsigned.apk`

A signing keystore can be supplied through `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`.

## 🗂 Project structure

```
app/src/main/java/org/openui/sms/
├── MainActivity.kt          # app shell, navigation, role request
├── data/AppSettings.kt      # theme, Monet, wallpaper and privacy settings
├── sms/
│   ├── data/SmsRepository.kt    # Telephony read/write, sending, status results
│   ├── receiver/                # SMS delivery, send status, MMS placeholder
│   ├── service/                 # headless quick reply
│   └── ui/                      # conversation list, thread, settings, dialogs
├── contacts/                # local contacts, SIM, call history, trash
└── ui/theme/                # OpenUI theme, Monet engine, typography
```

## 🤝 Contributing

Bug reports and pull requests are welcome. Please keep the project:
- SMS-only;
- free of Google services and telemetry;
- lightweight (avoid unnecessary dependencies);
- accessible and localised.

## 📄 License

Open UI Project — open source under the **GPL-3.0** license. See the repository license file for details.

---

<p align="center"><sub>Made with care by the Open UI Project community.</sub></p>
