# JavaFX Multi-Scene Skeleton

Starter JavaFX app with three scenes and button-based navigation:

- Home
- Settings
- About

## Requirements

- JDK 17+
- Maven 3.9+

## Run

Run from the project root (where pom.xml is):

```bash
mvn clean javafx:run
```

If using an IDE, set the working directory to the project root.

## Team Login

Use these credentials to log in:

- **Username:** group24
- **Email:** group24@gmail.com
- **Password:** group24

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
