# Agy PowerShell Terminal — JetBrains Rider Plugin

Плагин добавляет кнопку на верхнюю панель инструментов JetBrains Rider (рядом с **Search Everywhere**), которая открывает **Windows Terminal (`wt.exe`)** с **PowerShell 7 (`pwsh.exe`)** и запускает `agy` в корневой директории текущего проекта/решения.

## Установка в Rider

1. Откройте **Settings** (`Ctrl+Alt+S`) → **Plugins**.
2. Нажмите на иконку шестерёнки ⚙️ → **Install Plugin from Disk...**
3. Выберите собранный архив `build/rider-agy-terminal.zip`.
4. Перезапустите Rider.

После перезапуска на правом тулбаре (перед иконкой поиска) появится синяя шестиугольная кнопка `>_` (**Open Agy in PowerShell 7**). Также действие доступно в меню **Tools → Open Agy in PowerShell 7**.

## Настройки

**Settings → Tools → Agy Terminal**:
- **Windows Terminal (`wt.exe`)** — путь к `wt.exe` (по умолчанию автопоиск).
- **PowerShell 7 (`pwsh.exe`)** — путь к `pwsh.exe` (по умолчанию автопоиск в `PATH`, `Program Files\PowerShell\7`, `WindowsApps`, `.dotnet\tools`, `scoop`, реестре `App Paths`).
- **Windows Terminal profile** — опциональное имя профиля Windows Terminal (например, `PowerShell`).
- **Command to run** — запускаемая команда (по умолчанию `agy`, можно указать например `agy -c`).
- **Open as a new tab in existing Windows Terminal window (`-w 0`)** — открывать как вкладку в текущем окне Windows Terminal вместо нового окна.
- **Keep PowerShell 7 open after agy exits (`-NoExit`)** — оставлять PowerShell открытым после выхода из `agy`.

## Пересборка

```powershell
powershell -ExecutionPolicy Bypass -File .\build.ps1
```

Скрипт использует встроенный `javac` и SDK из установленного JetBrains Rider и собирает `build\rider-agy-terminal.zip`.
