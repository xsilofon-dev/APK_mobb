# APK_mobb

Найпростіший Android-застосунок для перевірки доступу до інтернету («пінг»).

## Що робить

- Один екран із кнопкою **«Перевірити інтернет»**.
- Спочатку робить ICMP-пінг (`/system/bin/ping`) до `8.8.8.8`, потім `1.1.1.1`.
- Якщо ping недоступний — HTTPS-перевірка (`clients3.google.com/generate_204`,
  фолбек `cloudflare.com/cdn-cgi/trace`) із виміром затримки.
- Показує **«Онлайн (ping|HTTP): N мс»** або **«Офлайн — немає доступу»**.
- Кнопка **«Показати IP та провайдера»** — визначає зовнішній IP та назву
  інтернет-провайдера (ISP): `ipinfo.io` із фолбеком на `ipwho.is`.

## Вимоги для збірки

- JDK 17
- Android SDK: `platforms;android-34`, `build-tools;34.0.0`
- Gradle 8.7 (wrapper вже в репозиторії)

## Збірка

```bash
echo "sdk.dir=/path/to/Android/Sdk" > local.properties
./gradlew assembleDebug
```

Готовий APK: `app/build/outputs/apk/debug/app-debug.apk`

## Встановлення

Скачати APK з розділу **Releases** або встановити через adb:

```bash
adb install -r app-debug.apk
```

## Параметри

- package: `com.xsilofon.apkmobb`
- minSdk: 24
- targetSdk: 34
- version: 1.0.1
