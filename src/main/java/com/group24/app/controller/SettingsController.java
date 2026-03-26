package com.group24.app.controller;

import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import com.group24.app.service.MenuMusicPlayer;
import com.group24.app.service.PlayerSession;
import com.group24.app.service.ProgressSaveService;
import com.group24.app.view.SettingsView;

import javafx.stage.Stage;

/**
 * Controller for the Settings view.
 * <p>
 * Manages user interactions in the settings scene, including saving settings,
 * volume / mute for menu music, display options, and navigation back to other scenes.
 * </p>
 */
public class SettingsController {

    /** Matches {@link MenuMusicPlayer} default so 100% / 100% sliders ≈ previous loudness. */
    private static final double MENU_MUSIC_BASE = 0.6;

    private final SettingsView view;
    private final SceneNavigator navigator;
    private final PlayerSession playerSession;
    private final ProgressSaveService progressSaveService;
    private final MenuMusicPlayer menuMusicPlayer;

    /**
     * Creates a new SettingsController and binds view actions.
     *
     * @param view the Settings view to control
     * @param navigator the scene navigator for handling transitions
     * @param playerSession current user and stats snapshot for persistence
     * @param progressSaveService writes progress on logout / save
     * @param menuMusicPlayer menu background music whose volume follows audio settings
     */
    public SettingsController(SettingsView view, SceneNavigator navigator,
                              PlayerSession playerSession, ProgressSaveService progressSaveService,
                              MenuMusicPlayer menuMusicPlayer) {
        this.view = view;
        this.navigator = navigator;
        this.playerSession = playerSession;
        this.progressSaveService = progressSaveService;
        this.menuMusicPlayer = menuMusicPlayer;
        bindActions();
        bindVolumeListeners();
        applyMenuMusicVolumeFromControls();
    }

    /**
     * Call before navigating to Settings so the account field and on-screen values match the session.
     */
    public void prepareForShow() {
        String u = playerSession.getLoggedInUser();
        view.getUsernameField().setText(u != null && !u.isBlank() ? u : "");
        syncDisplayControlsFromStage();
        applyMenuMusicVolumeFromControls();
    }

    private void syncDisplayControlsFromStage() {
        Stage stage = navigator.getStage();
        if (stage == null) {
            return;
        }
        if (stage.isFullScreen()) {
            view.getScreenModeComboBox().getSelectionModel().select("Fullscreen");
            return;
        }
        view.getScreenModeComboBox().getSelectionModel().select("Windowed");
        int w = (int) Math.round(stage.getWidth());
        int h = (int) Math.round(stage.getHeight());
        String current = w + " x " + h;
        if (!view.getResolutionComboBox().getItems().contains(current)) {
            view.getResolutionComboBox().getItems().add(0, current);
        }
        view.getResolutionComboBox().getSelectionModel().select(current);
    }

    private void bindActions() {
        view.getSaveButton().setOnAction(event -> handleSave());
        view.getBackHomeButton().setOnAction(event -> navigator.goTo(SceneType.HOME));
        view.getCancelButton().setOnAction(event -> navigator.goBackOr(SceneType.HOME));
        view.getLogoutButton().setOnAction(event -> handleLogout());
        view.getResetDefaultsButton().setOnAction(event -> handleResetDefaults());
        view.getChangeUsernameButton().setOnAction(event -> handleChangeUsername());
        view.getChangePinButton().setOnAction(event -> handleChangePin());
        view.getViewActivityLogButton().setOnAction(event -> handleViewActivityLog());
    }

    private void bindVolumeListeners() {
        view.getVolumeSlider().valueProperty().addListener((obs, o, n) -> applyMenuMusicVolumeFromControls());
        view.getMusicVolumeSlider().valueProperty().addListener((obs, o, n) -> applyMenuMusicVolumeFromControls());
        view.getMuteAllCheckBox().selectedProperty().addListener((obs, o, n) -> applyMenuMusicVolumeFromControls());
    }

    private void applyMenuMusicVolumeFromControls() {
        if (view.getMuteAllCheckBox().isSelected()) {
            menuMusicPlayer.setVolume(0.0);
            return;
        }
        double master = view.getVolumeSlider().getValue() / 100.0;
        double music = view.getMusicVolumeSlider().getValue() / 100.0;
        menuMusicPlayer.setVolume(Math.max(0.0, Math.min(1.0, MENU_MUSIC_BASE * master * music)));
    }

    private void handleSave() {
        applyDisplaySettings();
        applyMenuMusicVolumeFromControls();
        progressSaveService.save(playerSession);
        view.showInfo("Settings saved. Display and audio options apply now; progress file updated.");
    }

    private void applyDisplaySettings() {
        Stage stage = navigator.getStage();
        if (stage == null) {
            return;
        }
        String mode = view.getScreenModeComboBox().getValue();
        if ("Fullscreen".equals(mode)) {
            stage.setFullScreen(true);
        } else {
            stage.setFullScreen(false);
            String res = view.getResolutionComboBox().getValue();
            if (res != null) {
                String[] parts = res.split(" x ");
                if (parts.length == 2) {
                    try {
                        int w = Integer.parseInt(parts[0].trim());
                        int h = Integer.parseInt(parts[1].trim());
                        stage.setWidth(w);
                        stage.setHeight(h);
                    } catch (NumberFormatException ignored) {
                        // keep current size
                    }
                }
            }
        }
    }

    private void handleResetDefaults() {
        String u = playerSession.getLoggedInUser();
        view.resetControlsToDefaults(u != null ? u : "");
        applyMenuMusicVolumeFromControls();
        view.showInfo("Controls reset to defaults.");
    }

    private void handleChangeUsername() {
        view.showNotice(
            "Username",
            "Your username is tied to your login account. To use a different name, log out from the home "
                + "menu and sign in with another account.");
    }

    private void handleChangePin() {
        view.showNotice(
            "PIN",
            "PIN and parental lock options are not enabled in this build.");
    }

    private void handleViewActivityLog() {
        String user = playerSession.getLoggedInUser();
        String who = user != null && !user.isBlank() ? user : "(not logged in)";
        String msg = String.format(
            "Account: %s%nLast WPM: %d%nLast score: %d%nLast level: %s%nHigh score: %d%nBest endless survival: %d s",
            who,
            playerSession.getLastWpm(),
            playerSession.getLastScore(),
            playerSession.getLastLevel(),
            playerSession.getLastHighScore(),
            playerSession.getBestSurvivalSeconds());
        view.showNotice("Activity summary", msg);
    }

    private void handleLogout() {
        progressSaveService.save(playerSession);
        playerSession.clearLoggedInUser();
        navigator.goTo(SceneType.LOGIN);
    }
}
