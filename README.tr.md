<div align="center">
  <img src="logo.png" width="144" height="144" alt="Open UI Messages" />
  <h1>Open UI Messages</h1>
  <p><b>Android için hafif, gizlilik odaklı ve açık kaynaklı SMS istemcisi.</b></p>
  <p>One UI’ın sadeliğinden ilham alır — Google servisleri, telemetri ve izleme yok.</p>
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

## Bu nedir?

**Open UI Messages**, Kotlin ve Jetpack Compose ile geliştirilmiş temiz bir SMS uygulamasıdır. Bilinçli olarak **yalnızca SMS** destekler: MMS yok, PDU yok, bulut yok, gizli ağ isteği yok.

**Open UI Project** ailesinin bir parçasıdır — telemetrisiz, açık sistem uygulaması alternatifleri.

## Gizlilik

- **Google Play Services** ve tescilli SDK yok.
- Telemetri, analiz, reklam ve çökme raporu yok.
- İnternet izni ve ağ kütüphanesi yok.
- Mesaj ve taslakların bulut yedeği yok (`allowBackup=false`).
- SMS’ler cihazdaki Telephony sağlayıcısında kalır.
- Kişi tercihleri uygulama korumalı alanından çıkmaz.

## Özellikler

- Android standart API’leriyle SMS gönderme ve alma.
- Varsayılan SMS uygulaması desteği (`RoleManager.ROLE_SMS`).
- Sohbet listesi, arama ve özel gruplar.
- Kişiler ekranı: favoriler, telefon/SIM depolama, çöp kutusu, arama geçmişi.
- **Hayalet Mod** — gelen SMS’leri okundu işaretlemeden okuma.
- Taslak otomatik kaydetme.
- İki arayüz stili:
  - **OpenUI Project Style** — One UI’dan ilham alan kompakt koyu arayüz.
  - **Material 3 Expressive** — yerleşik Monet motorlu Material You.
- Özel uygulama duvar kağıdı (fotoğraf, GIF veya video).
- İngilizce, Rusça, İspanyolca, Türkçe, Çince, Ukraynaca ve Kazakça desteği.

## Teknolojiler

Kotlin, Jetpack Compose, Material 3, `android.telephony`, `android.provider.Telephony`, `RoleManager`, Coil, Gradle/R8.

Room, Retrofit, OkHttp, Moshi veya benzeri ağ/depolama çatıları yok.

## Gereksinimler

- Android 7.0 (API 24) veya üzeri.
- SMS okuma, alma ve gönderme izinleri.
- Gelen SMS’leri sistem veritabanına kaydetmek için varsayılan SMS uygulaması rolü.

> MMS bilinçli olarak desteklenmez. Boş receiver yalnızca Android’in varsayılan SMS uygulaması şartı nedeniyle bulunur.

## Derleme

```bash
git clone https://github.com/Open-UI-Project/Messages.git
cd Messages

gradle :app:assembleDebug
gradle :app:assembleRelease
```

APK:
- `app/build/outputs/apk/debug/app-debug.apk`
- `app/build/outputs/apk/release/app-release-unsigned.apk`

İmzalama `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_ALIAS` ve `KEY_PASSWORD` ile ayarlanır.

## Katkı

Hata bildirimleri ve pull request’ler memnuniyetle karşılanır. Lütfen projeyi şu şekilde tutun:
- yalnızca SMS;
- Google servisleri ve telemetri olmadan;
- hafif (gereksiz bağımlılıklardan kaçının);
- erişilebilir ve yerelleştirilmiş.

## Lisans

Open UI Project — **GPL-3.0** lisansı altında açık kaynak.

---

<p align="center"><sub>Open UI Project topluluğu tarafından özenle yapıldı.</sub></p>
