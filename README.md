# Pomotimer

[Русский](#русский) | [English](#english)

| Таймер / Timer | Настройки / Settings |
|:---:|:---:|
| <img width="250" src="screenshots/timer.png" alt="Экран таймера / Timer screen" /> | <img width="250" src="screenshots/settings.png" alt="Экран настроек / Settings screen" /> |

---

## Русский

Android-приложение для работы по методу **Pomodoro**: интервалы работы чередуются с короткими перерывами, что помогает держать концентрацию и не переутомляться.

### Возможности

**Таймер**
- Крупный отсчёт времени с обозначением фазы: «Работа» или «Перерыв».
- Кнопки «Начать», «Пауза» и «Сброс».
- Автоматический переход между работой и перерывом, подсчёт пройденных циклов.
- После последнего цикла таймер останавливается и возвращается к началу.
- Короткий звуковой сигнал при смене фазы.

**Работа в фоне**
- Отсчёт продолжается при выключенном экране и свёрнутом приложении.
- Уведомление с обратным отсчётом и кнопками «Пауза», «Продолжить», «Сброс».

**Готовые режимы**

| Режим | Работа | Перерыв | Циклы |
|---|---|---|---|
| Короткий | 15 мин | 3 мин | 2 |
| Стандарт | 25 мин | 5 мин | 4 |
| Длинный | 45 мин | 15 мин | 3 |
| Глубокий фокус | 50 мин | 10 мин | 2 |

**Настройки**
- Своё время работы (1–180 мин), перерыва (1–60 мин) и число циклов (1–20).
- Проверка ввода: принимаются только числа из допустимого диапазона.
- Кнопка возврата к стандартным значениям 25 / 5 / 4.
- Настройки сохраняются после закрытия приложения.

**Интерфейс**
- Русский и английский языки с переключением внутри приложения.
- Тёмная тема и крупные кнопки.
- Поворот экрана не сбрасывает таймер.

### Установка
1. Скачайте APK из раздела [Releases](https://github.com/Danpl2006/Simple_Pomotimer/releases).
2. Откройте файл на телефоне и разрешите установку из этого источника.
3. При первом запуске разрешите уведомления.

Требуется Android 7.0 или новее. Если телефон останавливает таймер в фоне, разрешите приложению фоновую работу в настройках батареи.

### Сборка из исходников
```bash
git clone https://github.com/Danpl2006/Simple_Pomotimer.git
```
Откройте папку в Android Studio (Panda 2 или новее), дождитесь синхронизации Gradle и нажмите **Run**. Нужны JDK 21 и Android SDK 35.

### Авторы
Распопов Даниил, Ануфриев Артемий

---

## English

An Android app for the **Pomodoro** technique: work intervals alternate with short breaks to help you stay focused without burning out.

### Features

**Timer**
- Large countdown with the current phase: Work or Break.
- Start, Pause and Reset buttons.
- Automatic switching between work and break, with a cycle counter.
- After the last cycle the timer stops and returns to the beginning.
- A short bell sound when the phase changes.

**Background work**
- The countdown continues with the screen off or the app minimized.
- A notification with a live countdown and Pause, Resume and Reset buttons.

**Presets**

| Mode | Work | Break | Cycles |
|---|---|---|---|
| Short | 15 min | 3 min | 2 |
| Standard | 25 min | 5 min | 4 |
| Long | 45 min | 15 min | 3 |
| Deep focus | 50 min | 10 min | 2 |

**Settings**
- Custom work time (1–180 min), break time (1–60 min) and number of cycles (1–20).
- Input validation: only numbers within the allowed range are accepted.
- A button to restore the 25 / 5 / 4 defaults.
- Settings are kept after the app is closed.

**Interface**
- Russian and English, switchable inside the app.
- Dark theme and large buttons.
- Rotating the screen does not reset the timer.

### Installation
1. Download the APK from [Releases](https://github.com/Danpl2006/Simple_Pomotimer/releases).
2. Open it on your phone and allow installation from this source.
3. Allow notifications on first launch.

Requires Android 7.0 or newer. If your phone stops the timer in the background, allow background activity for the app in battery settings.

### Building from source
```bash
git clone https://github.com/Danpl2006/Simple_Pomotimer.git
```
Open the folder in Android Studio (Panda 2 or newer), wait for the Gradle sync and press **Run**. JDK 21 and Android SDK 35 are required.

### Authors
Daniil Raspopov, Artemy Anufriev

---

## Технологии / Tech stack

| | |
|---|---|
| Язык / Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Состояние / State | ViewModel, Compose State |
| Асинхронность / Async | Kotlin Coroutines |
| Хранение / Storage | DataStore Preferences, SharedPreferences |
| Фон / Background | Foreground Service, WakeLock, Notifications |
| Сборка / Build | Gradle (Kotlin DSL), Android Gradle Plugin 9.1.0 |
| minSdk / targetSdk | 24 (Android 7.0) / 35 (Android 15) |

## Структура проекта / Project structure

```
app/src/main/java/com/example/pomotimer/
├── MainActivity.kt
├── data/
│   ├── LocaleHelper.kt         # язык / language
│   └── SettingsRepository.kt   # настройки / settings
├── timer/
│   ├── TimerEngine.kt          # логика таймера / timer logic
│   └── TimerService.kt         # фон и уведомление / background, notification
└── ui/
    ├── PomodoroApp.kt          # навигация / navigation
    ├── settings/
    ├── theme/
    └── timer/
```
