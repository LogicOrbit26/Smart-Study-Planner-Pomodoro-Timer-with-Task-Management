# Smart Study Planner – Pomodoro Timer and Task Management System

A complete, offline-first Java Swing desktop productivity application designed for students to organize academic tasks, run distraction-free Pomodoro study sessions, track study streaks, and analyze productivity trends.

## Key Features

- **Interactive Dashboard**: Live KPIs (Total/Completed/Pending tasks, Total Study Hours, Completed Pomodoros, Current Study Streak, Daily Study Goal progress), Today's Tasks list, 7-day productivity charts, and quick actions.
- **Task Management (Full CRUD)**: Create, edit, delete (with confirmation), search, filter by subject/priority/status, sort by due date, mark completed, and track Pomodoro progress bars (`(Completed / Estimated) * 100%`).
- **Thread-Safe Pomodoro Timer**: Backed by `ScheduledExecutorService` and monotonic `System.nanoTime()` timing so UI refresh delays never cause timer drift. Supports Start, Pause, Resume, Reset, Skip, custom durations, automatic Short/Long Break cycling, and optional sound notifications.
- **Study Session History**: Permanent log of completed sessions with task/subject/date filtering and detailed session inspection.
- **Dynamic Study Analytics**: Real-time calculation of total/daily/weekly/monthly study time, task completion %, most productive day, current & longest streaks, and 4 custom `Graphics2D` charts (Bar, Line, Donut/Pie, Task Progress).
- **Study Streak Tracking**: Automatic calendar-day streak tracking across consecutive study days, maintaining both current and longest streaks.
- **Settings & Themes**: Customizable focus/break durations, cycle length, daily study goal, sound notifications, Light & Dark theme switching, and Restore Defaults.
- **JSON Persistence**: UTF-8 storage via Gson in `data/tasks.json`, `data/sessions.json`, and `data/settings.json` with atomic-style writes and automatic recovery/backup for missing or corrupted files.

## Project Structure

```text
├── pom.xml
├── src/
│   ├── main/java/com/smartstudyplanner/
│   │   ├── Main.java
│   │   ├── backend/
│   │   │   ├── model/      (StudyTask, StudySessionLog, UserSettings)
│   │   │   ├── service/    (TaskService, SessionService, AnalyticsService, StreakService, SettingsService)
│   │   │   ├── storage/    (JsonStorageManager)
│   │   │   └── timer/      (PomodoroEngine, TimerListener, TimerState, SessionType)
│   │   ├── frontend/
│   │   │   ├── ui/         (MainFrame, DashboardPanel, TaskPanel, PomodoroPanel, AnalyticsPanel, HistoryPanel, SettingsPanel)
│   │   │   ├── components/ (RoundedCardPanel, StyledButton, CircularTimerView)
│   │   │   └── charts/     (BarChartPanel, LineChartPanel, PieChartPanel, TaskProgressChartPanel)
│   │   └── util/           (DateTimeUtils, ValidationUtils, ThemeManager)
│   └── test/java/com/smartstudyplanner/
│       ├── TaskServiceTest.java
│       ├── PomodoroEngineTest.java
│       ├── AnalyticsAndStreakTest.java
│       ├── JsonStorageRecoveryTest.java
│       └── MainFrameNavigationTest.java
├── data/                 (Auto-created at runtime)
└── README.md
```

## Prerequisites

- **Java 17 or later** (verified with Java 25 LTS)
- **Apache Maven 3.8+**

## Build, Test, and Run

### Build & Run Tests
```bash
mvn clean package
```

### Run the Application
```bash
mvn exec:java
```

### Run Tests Only
```bash
mvn test
```

## Running in Visual Studio Code

1. Open the project folder (`d:\smart study planner`) in **Visual Studio Code**.
2. Install the **Extension Pack for Java** (`vscjava.vscode-java-pack`) if not already installed.
3. Wait for VS Code's Java Language Server to import `pom.xml`.
4. Open `src/main/java/com/smartstudyplanner/Main.java` and click **Run** above `public static void main(String[] args)`, or press `F5`.

