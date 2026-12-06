<div align="center">
  <img src="logo.png" width="144" height="144" alt="Open UI Messages" />
  <h1>Open UI Messages</h1>
  <p><b>Cliente SMS ligero, privado y de código abierto para Android.</b></p>
  <p>Inspirado en la claridad de One UI — sin servicios de Google, telemetría ni rastreo.</p>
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

## ¿Qué es?

**Open UI Messages** es una aplicación SMS limpia creada con Kotlin y Jetpack Compose. Es deliberadamente **solo SMS**: sin MMS, sin PDU, sin nube y sin peticiones de red ocultas.

Forma parte de **Open UI Project**, una familia de alternativas abiertas y sin telemetría a las apps del sistema.

## Privacidad

- Sin **Google Play Services** ni SDK propietarios.
- Sin telemetría, analítica, publicidad ni informes de fallos.
- Sin permiso de internet ni bibliotecas de red.
- Sin copia de seguridad en la nube de mensajes o borradores (`allowBackup=false`).
- Los SMS se guardan en el proveedor Telephony del dispositivo.
- Las preferencias de contactos permanecen en el sandbox de la app.

## Funciones

- Envío y recepción de SMS con las API estándar de Android.
- Compatible con la función de app SMS predeterminada (`RoleManager.ROLE_SMS`).
- Lista de conversaciones, búsqueda y grupos personalizados.
- Pantalla de contactos: favoritos, almacenamiento en teléfono/SIM, papelera e historial.
- **Modo fantasma** — leer SMS sin marcarlos como leídos.
- Guardado automático de borradores.
- Dos estilos de interfaz:
  - **OpenUI Project Style** — interfaz oscura y compacta inspirada en One UI.
  - **Material 3 Expressive** — Material You con motor Monet integrado.
- Fondo de aplicación personalizado (foto, GIF o vídeo).
- Traducido a inglés, ruso, español, turco, chino, ucraniano y kazajo.

## Tecnologías

Kotlin, Jetpack Compose, Material 3, `android.telephony`, `android.provider.Telephony`, `RoleManager`, Coil, Gradle/R8.

Sin Room, Retrofit, OkHttp, Moshi ni otros frameworks de red/almacenamiento.

## Requisitos

- Android 7.0 (API 24) o superior.
- Permisos para leer, recibir y enviar SMS.
- Para guardar los SMS recibidos en la base del sistema, concede el rol de app SMS predeterminada.

> MMS no está soportado a propósito. El receptor vacío existe solo porque Android lo exige para la elegibilidad como app SMS predeterminada.

## Compilar

```bash
git clone https://github.com/Open-UI-Project/Messages.git
cd Messages

gradle :app:assembleDebug
gradle :app:assembleRelease
```

APK:
- `app/build/outputs/apk/debug/app-debug.apk`
- `app/build/outputs/apk/release/app-release-unsigned.apk`

La firma se configura con `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_ALIAS` y `KEY_PASSWORD`.

## Contribuir

Se aceptan informes de errores y pull requests. Mantén el proyecto:
- solo SMS;
- sin servicios de Google ni telemetría;
- ligero (evita dependencias innecesarias);
- accesible y localizado.

## Licencia

Open UI Project — código abierto bajo licencia **GPL-3.0**.

---

<p align="center"><sub>Hecho con cariño por la comunidad de Open UI Project.</sub></p>
