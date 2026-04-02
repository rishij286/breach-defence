# Breach Defense (Group 24)

**Breach Defense** is a desktop JavaFX application: a typing-based defense game where players neutralize incoming “hostiles” by typing the correct words. It includes login and registration (CSV-backed, no remote server), mission-style breach rounds, endless survival mode, a tutorial, a player dashboard with stats and achievements, configurable typing and audio settings, and optional **parent PIN** protection for sensitive settings.

---

## Required software and library versions

| Component | Version | Notes |
|-----------|---------|--------|
| **JDK** | **17** | Required by `maven.compiler.release` in `pom.xml`. |
| **Apache Maven** | **3.9+** recommended | Used to build and run. |
| **JavaFX** | **21.0.2** | Brought in via Maven: `javafx-controls`, `javafx-graphics`, `javafx-media`. |
| **JUnit Jupiter** | **5.11.3** | Test scope only (`mvn test`). |

**Maven plugins** (declared in `pom.xml`): `maven-compiler-plugin` 3.13.0, `javafx-maven-plugin` 0.0.8, `maven-surefire-plugin` 3.2.5.

Install **JDK 17** and **Maven** from your vendor’s distribution (e.g. [Adoptium Temurin](https://adoptium.net/), [Apache Maven](https://maven.apache.org/download.cgi)). Ensure `java -version` reports 17 and `mvn -version` works.

---

## Building from source

1. **Obtain the source**  
   Clone this repository or extract the submitted zip so the project root contains `pom.xml` and `src/`.

2. **Open a terminal** in the project root (the folder that contains `pom.xml`).

3. **Compile**  
   ```bash
   mvn clean compile
   ```

4. **Run tests** (optional but recommended before submission)  
   ```bash
   mvn test
   ```

5. **Package** (optional; produces output under `target/`)  
   ```bash
   mvn package
   ```

There is **no separate build** for parental controls—they are part of this same application.

---

## Running the built application

From the **project root** (directory containing `pom.xml`):

```bash
mvn javafx:run
```

This uses the `javafx-maven-plugin` with main class `com.group24.app.MainApp`.

**Important:** The app reads and writes `users.csv` in the **current working directory** (`user.dir`). Always run Maven from the project root so `users.csv` resolves correctly. The IDE should use the same working directory when running `MainApp`.

---

## User guide

### First launch

1. **Login** — Enter username and password, or use the demo account below.  
2. **Register** — New users can create an account from the registration screen; credentials are stored in `users.csv`.

### Main areas

- **Home** — Start missions, open endless mode, tutorial, dashboard, and settings.  
- **Gameplay** — Type words to clear hostiles before they reach the core; follow on-screen prompts for the active mode.  
- **Tutorial** — Walkthrough of typing rules and HUD.  
- **Player dashboard** — Stats, achievements, and progress summaries.  
- **Settings** — Typing options (e.g. mode, language, punctuation/numbers), audio/music, session time limits, display name, and **parent PIN** (see below).

### Tips for markers

- Progress is saved per user under `player_progress/<username>.json` (directory resolved from the project root when `pom.xml` is present).  
- If something fails to save, confirm the process has write permission to the project folder.

---

## Demo account (for teaching staff)

Use these credentials to log in without registering:

| Field | Value |
|--------|--------|
| **Email** | `group24@gmail.com` |
| **Username** | `group24` |
| **Password** | `group24` |
| **Parent PIN** | `1234` |

Passwords and PINs are stored in **plain text** in `users.csv` for this coursework setup—do not use real secrets.

---

## Parental controls (parent PIN)

Parental features are **built into the Settings screen**—not a separate program.

1. Log in, open **Settings** from the home flow.  
2. **Initialize / change PIN** — Use **CHANGE PIN** (or equivalent). The first time, you set a new parent PIN; afterward, the current PIN is required to change it.  
3. **Authorization** — Some actions (e.g. changing session time limits) may prompt for the parent PIN in a small overlay.  
4. **Lockout** — After several wrong PIN attempts, the app temporarily locks further PIN entry; wait for the countdown or restart if needed.

For marking, use the demo PIN **`1234`** above.

---

## Files teaching staff may inspect

| Path | Purpose |
|------|---------|
| `users.csv` | Login/register data: `email,username,password,pin`. Created or migrated on startup if missing. |
| `player_progress/*.json` | Per-user saved progress, settings snapshot, and stats. |
| `pom.xml` | Dependencies and JavaFX run configuration. |

---

## Troubleshooting

- **`users.csv` not found** — Run from the project root so the working directory contains `users.csv`, or ensure the file exists there after first run.  
- **JavaFX / module errors** — Use JDK 17 and the `mvn javafx:run` workflow from this repo; do not mix with an unrelated Spring Boot command (this project does not use Spring Boot).  
- **Tests fail** — Run `mvn test` from the project root with JDK 17.

---

## Project structure (overview)

```text
src/main/java/com/group24/app/
  MainApp.java              Application entry
  controller/               Login, register, home, settings, tutorial, etc.
  navigation/               SceneNavigator, SceneType
  view/                     JavaFX views (home, gameplay, settings, …)
  service/                  CsvAuthService, ProgressSaveService, PlayerSession, …
  game/                     Mode engines and game logic
  model/                    Gameplay models
src/test/java/              JUnit tests
player_progress/            Per-user JSON saves (generated at runtime)
users.csv                   Local credential store (project root)
```

---

## License / course

Developed for **Group 24** coursework submission. Include this `README.md` at the **root** of the repository and in any submitted zip archive.
