<div align="center">
  <img src="logo.png" width="144" height="144" alt="Open UI Messages" />
  <h1>Open UI Messages</h1>
  <p><b>Легкий, приватний SMS-клієнт для Android з відкритим кодом.</b></p>
  <p>Натхненний ясністю One UI — без сервісів Google, телеметрії та стеження.</p>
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

## Що це?

**Open UI Messages** — чистий SMS-застосунок на Kotlin і Jetpack Compose. Він навмисно **лише для SMS**: без MMS, без PDU, без хмари та прихованих мережевих запитів.

Частина родини **Open UI Project** — відкритих альтернатив системним застосункам без телеметрії.

## Приватність

- Без **Google Play Services** і пропрієтарних SDK.
- Без телеметрії, аналітики, реклами та звітів про збої.
- Без дозволу на інтернет і мережевих бібліотек.
- Без хмарного резервного копіювання повідомлень і чернеток (`allowBackup=false`).
- SMS зберігаються в системному Telephony-провайдері на пристрої.
- Налаштування контактів залишаються в пісочниці застосунку.

## Можливості

- Надсилання й отримання звичайних SMS через стандартні API Android.
- Підтримка ролі SMS-застосунку за замовчуванням (`RoleManager.ROLE_SMS`).
- Список чатів, пошук і власні групи.
- Екран контактів: обрані, пам’ять телефона/SIM, кошик, історія дзвінків.
- **Режим привида** — читання вхідних SMS без позначки «прочитано».
- Автозбереження чернеток.
- Два стилі інтерфейсу:
  - **OpenUI Project Style** — компактний темний інтерфейс у стилі One UI.
  - **Material 3 Expressive** — Material You з вбудованим движком Monet.
- Власні обої застосунку (фото, GIF або відео).
- Локалізація: українська, англійська, російська, іспанська, турецька, китайська, казахська.

## Технології

Kotlin, Jetpack Compose, Material 3, `android.telephony`, `android.provider.Telephony`, `RoleManager`, Coil, Gradle/R8.

Без Room, Retrofit, OkHttp, Moshi та інших мережевих/сховищних фреймворків.

## Вимоги

- Android 7.0 (API 24) або новіше.
- Дозволи на читання, отримання й надсилання SMS.
- Для збереження вхідних у системну базу — роль SMS-застосунку за замовчуванням.

> MMS навмисно не підтримуються. Порожній receiver існує лише тому, що цього вимагає Android для ролі SMS-застосунку.

## Збірка

```bash
git clone https://github.com/Open-UI-Project/Messages.git
cd Messages

gradle :app:assembleDebug
gradle :app:assembleRelease
```

APK:
- `app/build/outputs/apk/debug/app-debug.apk`
- `app/build/outputs/apk/release/app-release-unsigned.apk`

Підпис задається через `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

## Участь

Звіти про помилки та pull request’и вітаються. Будь ласка, зберігайте проєкт:
- лише SMS;
- без сервісів Google і телеметрії;
- легким (без зайвих залежностей);
- доступним і локалізованим.

## Ліцензія

Open UI Project — відкритий код під ліцензією **GPL-3.0**.

---

<p align="center"><sub>Зроблено з турботою спільнотою Open UI Project.</sub></p>
