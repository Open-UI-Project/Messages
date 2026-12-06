<div align="center">
  <img src="logo.png" width="144" height="144" alt="Open UI Messages" />
  <h1>Open UI Messages</h1>
  <p><b>Лёгкий, приватный SMS-клиент для Android с открытым кодом.</b></p>
  <p>Вдохновлён ясностью One UI — без сервисов Google, телеметрии и слежки.</p>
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

## Что это?

**Open UI Messages** — это чистый SMS-клиент на Kotlin и Jetpack Compose. Он намеренно **только для SMS**: без MMS, без PDU, без облака и скрытых сетевых запросов.

Проект входит в семейство **Open UI Project** — открытые альтернативы стандартным приложениям без телеметрии.

## Приватность

- Нет **Google Play Services** и проприетарных SDK.
- Нет телеметрии, аналитики, рекламы и сбора crash-логов.
- Нет интернет-разрешений и сетевых библиотек.
- Нет облачного бэкапа сообщений и черновиков (`allowBackup=false`).
- SMS хранятся в системном Telephony-провайдере на устройстве.
- Настройки контактов не покидают песочницу приложения.

## Возможности

- Отправка и приём обычных SMS через стандартные API Android.
- Поддержка роли SMS-приложения по умолчанию (`RoleManager.ROLE_SMS`).
- Список чатов, поиск и пользовательские группы.
- Экран контактов: избранное, память телефона/SIM, корзина, история звонков.
- **Режим призрака** — чтение входящих SMS без отметки «прочитано».
- Автосохранение черновиков.
- Два стиля интерфейса:
  - **OpenUI Project Style** — компактный тёмный интерфейс в духе One UI.
  - **Material 3 Expressive** — Material You со встроенным движком Monet.
- Свои обои приложения (фото, GIF или видео).
- Локализация: русский, английский, испанский, турецкий, китайский, украинский, казахский.

## Технологии

Kotlin, Jetpack Compose, Material 3, `android.telephony`, `android.provider.Telephony`, `RoleManager`, Coil, Gradle/R8.

Без Room, Retrofit, OkHttp, Moshi и прочих сетевых/ storage-фреймворков.

## Требования

- Android 7.0 (API 24) и новее.
- Разрешения на чтение, приём и отправку SMS.
- Для сохранения входящих в системную базу — роль SMS-приложения по умолчанию.

> MMS не поддерживаются осознанно. Пустой receiver остаётся только потому, что этого требует Android для роли SMS-приложения по умолчанию.

## Сборка

```bash
git clone https://github.com/Open-UI-Project/Messages.git
cd Messages

gradle :app:assembleDebug
gradle :app:assembleRelease
```

APK:
- `app/build/outputs/apk/debug/app-debug.apk`
- `app/build/outputs/apk/release/app-release-unsigned.apk`

Ключ подписи задаётся через `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

## Участие

Багрепорты и pull request’ы приветствуются. Пожалуйста, сохраняйте проект:
- только SMS;
- без сервисов Google и телеметрии;
- лёгким (без лишних зависимостей);
- доступным и локализованным.

## Лицензия

Open UI Project — открытый код под лицензией **GPL-3.0**.

---

<p align="center"><sub>Сделано с заботой сообществом Open UI Project.</sub></p>
