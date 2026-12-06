<div align="center">
  <img src="logo.png" width="144" height="144" alt="Open UI Messages" />
  <h1>Open UI Messages</h1>
  <p><b>Android үшін жеңіл, құпиялыққа бағытталған, ашық кодты SMS-клиент.</b></p>
  <p>One UI айқындығынан шабыттанған — Google қызметтері, телеметрия және бақылаусыз.</p>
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

## Бұл не?

**Open UI Messages** — Kotlin және Jetpack Compose-пен жасалған таза SMS қолданбасы. Ол әдейі **тек SMS**: MMS жоқ, PDU жоқ, бұлт жоқ, жасырын желілік сұраныстар жоқ.

**Open UI Project** отбасының бөлігі — телеметриясыз, ашық жүйелік қолданба баламалары.

## Құпиялылық

- **Google Play Services** және меншікті SDK жоқ.
- Телеметрия, аналитика, жарнама және қате есептері жоқ.
- Интернет рұқсаты және желілік кітапханалар жоқ.
- Хабарламалар мен жобалардың бұлттық сақтық көшірмесі жоқ (`allowBackup=false`).
- SMS құрылғыдағы Telephony провайдерінде сақталады.
- Контакті параметрлері қолданба сэндбоксынан шықпайды.

## Мүмкіндіктер

- Android стандартты API арқылы қарапайым SMS жіберу және қабылдау.
- Әдепкі SMS қолданбасының рөлін қолдау (`RoleManager.ROLE_SMS`).
- Чаттар тізімі, іздеу және пайдаланушы топтары.
- Контактылар экраны: таңдаулылар, телефон/SIM жады, себет, қоңырау тарихы.
- **Елес режимі** — кіріс SMS-терді оқылды деп белгілемей оқу.
- Жобаларды автоматты сақтау.
- Екі интерфейс стилі:
  - **OpenUI Project Style** — One UI рухындағы ықшам қараңғы интерфейс.
  - **Material 3 Expressive** — кіріктірілген Monet қозғалтқышы бар Material You.
- Қолданбаның жеке тұсқағазы (фото, GIF немесе видео).
- Ағылшын, орыс, испан, түрік, қытай, украин және қазақ тілдерінде.

## Технологиялар

Kotlin, Jetpack Compose, Material 3, `android.telephony`, `android.provider.Telephony`, `RoleManager`, Coil, Gradle/R8.

Room, Retrofit, OkHttp, Moshi сияқты желілік/сақтау фреймворктары жоқ.

## Талаптар

- Android 7.0 (API 24) немесе жаңарақ.
- SMS оқу, қабылдау және жіберу рұқсаттары.
- Кіріс SMS-терді жүйелік дерекқорға сақтау үшін әдепкі SMS қолданбасы рөлі.

> MMS әдейі қолданылмайды. Бос receiver тек Android-тің әдепкі SMS қолданбасы талабы үшін бар.

## Құрастыру

```bash
git clone https://github.com/Open-UI-Project/Messages.git
cd Messages

gradle :app:assembleDebug
gradle :app:assembleRelease
```

APK:
- `app/build/outputs/apk/debug/app-debug.apk`
- `app/build/outputs/apk/release/app-release-unsigned.apk`

Қолтаңба `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` арқылы беріледі.

## Үлес қосу

Қателер туралы есептер мен pull request-тер қабылданады. Жобаны сақтаңыз:
- тек SMS;
- Google қызметтері мен телеметриясыз;
- жеңіл (қажетсіз тәуелділіктерсіз);
- қолжетімді және локализацияланған.

## Лицензия

Open UI Project — **GPL-3.0** лицензиясы бойынша ашық код.

---

<p align="center"><sub>Open UI Project қауымдастығы мұқият жасаған.</sub></p>
