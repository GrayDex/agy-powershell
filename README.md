# Agy PowerShell Terminal — JetBrains Rider Plugin

[![Latest Release](https://img.shields.io/github/v/release/GrayDex/agy-powershell)](https://github.com/GrayDex/agy-powershell/releases/latest)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![JetBrains Rider](https://img.shields.io/badge/JetBrains%20Rider-2024.1%2B-000000?logo=rider)](https://www.jetbrains.com/rider/)

Плагин для **JetBrains Rider**, добавляющий кнопку на верхнюю панель инструментов (рядом с **Search Everywhere**), которая в один клик открывает **Windows Terminal (`wt.exe`)** с **PowerShell 7 (`pwsh.exe`)** и запускает `agy` в корневой директории текущего проекта/решения.

## Скачать готовый архив

- **[Скачать последний релиз (`rider-agy-terminal.zip`)](https://github.com/GrayDex/agy-powershell/releases/latest/download/rider-agy-terminal.zip)**
- [Все релизы](https://github.com/GrayDex/agy-powershell/releases)

## Возможности

- Кнопка `>_` (**Open Agy in PowerShell 7**) на основном тулбаре Rider и пункт в меню **Tools → Open Agy in PowerShell 7**.
- Автоматический поиск `wt.exe` и `pwsh.exe` (включая `PATH`, `Program Files\PowerShell\7`, `WindowsApps`, `.dotnet\tools`, `scoop` и реестр `App Paths`).
- Запуск сразу в корневой папке открытого проекта/решения с заголовком вкладки `agy - <ProjectName>`.
- Гибкие настройки профиля Windows Terminal, кастомной команды запуска, режима новой вкладки (`-w 0`) и сохранения сессии PowerShell (`-NoExit`).

## Требования

- Windows 10 / 11
- JetBrains Rider 2024.1+ (`since-build="241"`)
- [Windows Terminal](https://apps.microsoft.com/detail/9n0dx20hk701) (`wt.exe`)
- [PowerShell 7](https://github.com/PowerShell/PowerShell) (`pwsh.exe`, например `winget install Microsoft.PowerShell`)
- Установленный `agy` в `PATH` (или указанный в настройках плагина)

## Установка в Rider

1. Скачайте [`rider-agy-terminal.zip`](https://github.com/GrayDex/agy-powershell/releases/latest/download/rider-agy-terminal.zip) из раздела [Releases](https://github.com/GrayDex/agy-powershell/releases).
2. В Rider откройте **Settings** (`Ctrl+Alt+S`) → **Plugins**.
3. Нажмите на иконку шестерёнки ⚙️ → **Install Plugin from Disk...**
4. Выберите скачанный архив `rider-agy-terminal.zip`.
5. Перезапустите Rider.

После перезапуска на правом тулбаре (перед иконкой поиска) появится синяя шестиугольная кнопка `>_` (**Open Agy in PowerShell 7**).

## Настройки

**Settings → Tools → Agy Terminal**:

- **Windows Terminal (`wt.exe`)** — путь к `wt.exe` (по умолчанию автопоиск).
- **PowerShell 7 (`pwsh.exe`)** — путь к `pwsh.exe` (по умолчанию автопоиск).
- **Windows Terminal profile** — опциональное имя профиля Windows Terminal (например, `PowerShell`).
- **Command to run** — запускаемая команда (по умолчанию `agy`, можно указать, например, `agy -c`).
- **Open as a new tab in existing Windows Terminal window (`-w 0`)** — открывать как вкладку в текущем окне Windows Terminal вместо нового окна.
- **Keep PowerShell 7 open after agy exits (`-NoExit`)** — оставлять PowerShell открытым после выхода из `agy`.

## Сборка из исходников

Скрипт использует встроенный `javac` и SDK из установленного JetBrains Rider (без Gradle/Maven):

```powershell
pwsh -ExecutionPolicy Bypass -File .\build.ps1
```

Если нужно указать конкретную установку Rider вручную:

```powershell
pwsh -ExecutionPolicy Bypass -File .\build.ps1 -RiderPath "C:\Program Files\JetBrains\Rider"
```

Готовый архив собирается в `build\rider-agy-terminal.zip`.

## Структура проекта

```text
├── build.ps1                          # Скрипт компиляции и упаковки плагина в ZIP
├── src/main/java/com/agy/rider/
│   ├── OpenAgyTerminalAction.java     # Действие на тулбаре и в меню Tools
│   ├── AgyTerminalLauncher.java       # Поиск wt.exe/pwsh.exe и запуск процесса
│   ├── AgyTerminalSettings.java       # Хранение настроек плагина
│   └── AgyTerminalConfigurable.java   # UI настроек в Settings → Tools → Agy Terminal
└── src/main/resources/
    ├── META-INF/plugin.xml            # Дескриптор плагина
    ├── META-INF/pluginIcon.svg        # Иконка плагина
    └── icons/                         # Иконки кнопки для светлой и тёмной тем
```

## Лицензия

[MIT](LICENSE)
