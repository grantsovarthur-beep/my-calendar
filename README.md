# Хронос Календарь — Android APK Проект

Этот архив содержит полный проект нативного Android-приложения на **Kotlin + Jetpack Compose + Room SQLite**.

## Способ 1: Сборка APK в облаке без установки Android Studio (через GitHub Actions)
1. Создайте новый репозиторий на GitHub и загрузите туда содержимое папки `ChronosCalendar`.
2. Перейдите во вкладку **Actions** в вашем репозитории — сборка `Build Android APK` запустится автоматически.
3. Через 2 минуты скачайте готовый файл `app-debug.apk` в разделе **Artifacts** и установите его на телефон.

## Способ 2: Сборка в Android Studio
1. Откройте папку `ChronosCalendar` в Android Studio.
2. Дождитесь завершения Gradle Sync.
3. Выберите в верхнем меню **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
