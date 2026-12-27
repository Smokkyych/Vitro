# Vitro

> **100% офлайн просмотрщик, редактор и PDF-студия для Android**  
> *Offline-first document viewer, editor, PDF studio & converter built with Kotlin and Jetpack Compose.*

[![GitHub Release](https://img.shields.io/github/v/release/Smokkyych/Vitro?include_prereleases&label=Release)](https://github.com/Smokkyych/Vitro/releases)
[![Android](https://img.shields.io/badge/Android-10%2B%20(arm64--v8a)-38BDF8?logo=android&logoColor=white)](#скачать)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white)](#архитектура)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

**Vitro** *(от лат. vitrum — стекло)* открывает, редактирует, аннотирует и конвертирует офисные, PDF и текстовые документы **полностью локально на устройстве** — без облачных серверов, аккаунтов, подписок и трекинга. Приложение поддерживает живое переключение языка (**Русский / English**) и 5 адаптивных дизайн-систем интерфейса во главе с фирменным **Vitro Liquid Glass**.

---

## Скриншоты

| Библиотека *(Vitro Liquid Glass)* | Избранное *(Vitro Liquid Glass)* | Студия *(Material 3 Expressive)* | Настройки *(Fluent 2 Acrylic)* |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/library.jpg" width="210" alt="Vitro — Библиотека (Vitro Liquid Glass)" /> | <img src="docs/screenshots/favorites.jpg" width="210" alt="Vitro — Избранное (Vitro Liquid Glass)" /> | <img src="docs/screenshots/studio.jpg" width="210" alt="Vitro — Студия PDF и конвертер (Material 3 Expressive)" /> | <img src="docs/screenshots/settings.jpg" width="210" alt="Vitro — Настройки (Fluent 2 Acrylic)" /> |

---

## Скачать

Актуальный APK доступен на странице **[GitHub Releases](https://github.com/Smokkyych/Vitro/releases)**:

| Файл | Устройства |
| :--- | :--- |
| **`Vitro-v1.0.0-alpha-arm64-v8a.apk`** | Современные 64-битные Android-смартфоны и планшеты (Android 10+, `arm64-v8a`) |

---

## Возможности

- **Просмотр и редактирование Office (офлайн):** `DOC`, `DOCX`, `ODT`, `RTF`, `XLS`, `XLSX`, `ODS`, `PPT`, `PPTX`, `ODP` — на базе изолированного процесса `:doc_engine` (LibreOfficeKit), с зумом до 1000% (hi-res тайлы), вкладками листов, режимом презентации и поддержкой файлов с паролем.
- **Просмотр и аннотирование PDF:** рендеринг через PDFium, векторный hi-res зум, поиск по тексту, оглавление (TOC), выделение текста, маркер, рисование от руки (Ink), заметки и работа с зашифрованными PDF (PDFBox-Android).
- **Текст, Markdown и код:** `TXT`, `MD`, `CSV`, `JSON`, `XML`, `LOG`, `PY`, `KT`, `YAML` и др. — редактирование с Undo/Redo, поиск с подсветкой, потоковое чтение больших файлов (>512 КБ) по чанкам и перенос/горизонтальный скролл строк.
- **PDF-студия и конвертер (100% офлайн):**
  - `Фото → PDF`, `PDF → Изображения` (PNG/JPG + сохранение в Галерею), `Слияние PDF`, `Разделение PDF`, **`Сжать PDF`** (без потерь / оптимальное / максимальное), **`Страницы PDF`** (поворот, удаление и перестановка с живыми миниатюрами), `PDF → DOCX`.
  - Конвертация между Office-форматами, экспорт в PDF и умный переход в Студию прямо из меню любого файла.
- **Надёжность и приватность:**
  - Автосохранение черновиков при сворачивании/повороте экрана (`SafeWorkspaceManager`), атомарная запись и «Сохранить как» для файлов только для чтения.
  - Без доступа к сети при работе с документами (сеть используется только по ручному нажатию «Проверить обновления» через GitHub Releases).
- **Интерфейс и кастомизация:**
  - 5 стилей интерфейса: **Vitro Liquid Glass**, **Material 3 Expressive**, **Fluent 2**, **AMOLED Minimal**, **Classic Lite**.
  - Режимы чтения страниц: Светлая, Умная тёмная, Сепия.
  - Одноручный режим, печать любых документов, 8 сменных иконок Vitro (включая прозрачные стеклянные и монохром Material You), импорт собственных шрифтов `.ttf`/`.otf`.

---

## Архитектура

Проект разделён на 5 Gradle-модулей:

| Модуль | Назначение |
| :--- | :--- |
| `:app` | Экраны Jetpack Compose (библиотека, инструменты, вьювер, онбординг, настройки), печать, смена иконок, проверка обновлений |
| `:core:ui` | Темизация Vitro Glacier, 5 дизайн-систем, шейдеры AGSL / Kyant0 Backdrop, `LiquidBottomBar`, `AdaptiveDialog`, менеджер шрифтов, локализация |
| `:core:files` | SQLite-хранилище недавних/избранного/черновиков, дедупликация библиотеки, SAF, `SafeWorkspaceManager`, валидация путей и URI |
| `:engine:office` | Изолированный Android-сервис `:doc_engine`, AIDL IPC + `SharedMemory` тайлы поверх LibreOfficeKit |
| `:engine:pdf` | Сессия рендеринга/поиска PDFium, превью страниц, редактор аннотаций и офлайн-утилиты PDFBox (`PdfToolkit`) |

---

## Сборка из исходников

**Требования:** JDK 17, Android SDK (`compileSdk 37`, `minSdk 29`, `targetSdk 35`, ABI `arm64-v8a`).

```bash
# Unit-тесты и Android Lint
./gradlew testDebugUnitTest lintDebug

# Сборка debug APK
./gradlew assembleDebug
```

> **Примечание о LibreOfficeKit:** крупные `.so`-библиотеки (`engine/office/src/main/jniLibs/arm64-v8a/`) исключены из Git. Без них проект полностью собирается и работают PDF, текст, код и PDF-инструменты; для полной поддержки Office поместите нативные библиотеки LibreOfficeKit `arm64-v8a` в `engine/office/src/main/jniLibs/arm64-v8a/`.

---

## Открытые библиотеки и лицензии

Исходный код Vitro распространяется по лицензии [MIT](LICENSE).  
В приложении используются открытые компоненты:

- **Kyant0/AndroidLiquidGlass (`backdrop`)** — Apache License 2.0
- **LibreOfficeKit 26.2** — Mozilla Public License 2.0 (MPL-2.0)
- **PDFium (`io.legere:pdfiumandroid`)** — BSD-3-Clause / Apache License 2.0
- **PDFBox-Android** — Apache License 2.0
- **AndroidX Jetpack Compose & Material 3** — Apache License 2.0
- **Шрифты Liberation / Carlito / Caladea** — SIL OFL 1.1
