# Breach Defense

JavaFX typing-defense game: stop word “hostiles” before they reach the core. Includes a **story campaign** (10 missions), **endless survival**, CSV authentication, progress persistence, and an operator-style HUD.

## Requirements

- JDK 17+
- Maven 3.9+

## Run

```bash
mvn clean javafx:run
```

Main class: `com.group24.app.MainApp`.

Mission typing words load from the bundled resource `src/main/resources/com/group24/app/data/mission_words.json` (cybersecurity-themed pool).

## Project layout (main app)

```text
src/main/java/com/group24/app
  MainApp.java
  controller/     # login, home, gameplay hooks, settings, tutorial, dashboard
  game/           # missions, endless mode, mission word pool, achievements
  model/          # BreachGameplayEngine, GameplayState
  navigation/     # SceneNavigator, SceneType
  service/        # auth, progress JSON, music
  view/           # JavaFX views and HUD components
```

## Tests

```bash
mvn test
```
