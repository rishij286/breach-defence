# JavaFX Multi-Scene Skeleton

Starter JavaFX app with three scenes and button-based navigation:

- Home
- Settings
- About

## Requirements

- JDK 17+
- Maven 3.9+

## Run

```bash
mvn clean javafx:run
```

```backend
mvn spring-boot:run "-Dspring-boot.run.main-class=com.group24.server.ServerApplication"
```

## Project Structure

```text
src/main/java/com/group24/app
  MainApp.java
  navigation/
    SceneNavigator.java
    SceneType.java
  view/
    HomeView.java
    SettingsView.java
    AboutView.java
```

## Extend It

- Add a new value in `SceneType`.
- Create a new `...View` class.
- Register it in `MainApp`.
- Add navigation buttons/actions to reach it.
