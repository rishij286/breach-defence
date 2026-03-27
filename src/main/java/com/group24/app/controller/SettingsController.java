package com.group24.app.controller;

import java.util.Objects;

import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import com.group24.app.service.MenuMusicPlayer;
import com.group24.app.service.PlayerSession;
import com.group24.app.service.ProgressSaveService;
import com.group24.app.service.UiSettingsService;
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
    private final UiSettingsService uiSettingsService;
    private final MenuMusicPlayer menuMusicPlayer;
    private Runnable homePrepareForShow;
    private SettingsSnapshot baselineSettings;

    private record SettingsSnapshot(
        String difficulty,
        boolean powerUpsEnabled,
        boolean showAttackProgress,
        String screenMode,
        String resolution,
        int volume,
        int musicVolume,
        int sfxVolume,
        boolean muteAll,
        String sessionTimeLimit,
        boolean requireBreaks,
        boolean progressReports,
        boolean soundOnKeypress,
        String powerUpKey1,
        String powerUpKey2,
        String powerUpKey3
    ) { }

    /**
     * Creates a new SettingsController and binds view actions.
     *
     * @param view the Settings view to control
     * @param navigator the scene navigator for handling transitions
     * @param playerSession current user and stats snapshot for persistence
     * @param progressSaveService writes progress on logout / save
     * @param menuMusicPlayer menu background music whose volume follows audio settings
     * @param uiSettingsService persists audio/gameplay/display preferences per user
     */
    public SettingsController(SettingsView view, SceneNavigator navigator,
                              PlayerSession playerSession, ProgressSaveService progressSaveService,
                              MenuMusicPlayer menuMusicPlayer, UiSettingsService uiSettingsService) {
        this.view = view;
        this.navigator = navigator;
        this.playerSession = playerSession;
        this.progressSaveService = progressSaveService;
        this.menuMusicPlayer = menuMusicPlayer;
        this.uiSettingsService = uiSettingsService;
        bindActions();
        bindVolumeListeners();
        applyMenuMusicVolumeFromControls();
        baselineSettings = captureCurrentSettings();
    }

    /**
     * Call before navigating to Settings so the account field and on-screen values match the session.
     */
    public void prepareForShow() {
        String u = playerSession.getLoggedInUser();
        view.getUsernameField().setText(u != null && !u.isBlank() ? u : "");
        if (u != null && !u.isBlank()) {
            view.applyUiSettings(uiSettingsService.load(u));
        } else {
            syncDisplayControlsFromStage();
        }
        applyDisplaySettings();
        applyMenuMusicVolumeFromControls();
        baselineSettings = captureCurrentSettings();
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
        view.getBackHomeButton().setOnAction(event -> navigateToHomeWithRefresh());
        view.getCancelButton().setOnAction(event -> navigateBackOrHomeWithRefresh());
        view.getLogoutButton().setOnAction(event -> handleLogout());
        view.getResetDefaultsButton().setOnAction(event -> handleResetDefaults());
        view.getChangeUsernameButton().setOnAction(event -> handleChangeUsername());
        view.getResetAccountButton().setOnAction(event -> handleResetAccount());
        view.getChangePinButton().setOnAction(event -> handleChangePin());
        view.getViewActivityLogButton().setOnAction(event -> handleViewActivityLog());
        view.setEscapeAction(this::navigateBackOrHomeWithRefresh);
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
        if (!hasSettingsChanges()) {
            navigateBackOrHomeWithRefresh();
            return;
        }
        applyDisplaySettings();
        applyMenuMusicVolumeFromControls();
        progressSaveService.save(playerSession);
        persistUiSettingsIfLoggedIn();
        baselineSettings = captureCurrentSettings();
        view.showInfo("Settings saved");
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
        persistUiSettingsIfLoggedIn();
        baselineSettings = captureCurrentSettings();
        view.showInfo("Controls reset to defaults.");
    }

    private void handleChangeUsername() {
        view.showNotice(
            "Username",
            "Your username is tied to your login account. To use a different name, log out from the home "
                + "menu and sign in with another account.");
    }

    private void handleResetAccount() {
        String user = playerSession.getLoggedInUser();
        if (user == null || user.isBlank()) {
            view.showNotice("Reset account", "No logged-in account to reset.");
            return;
        }

        view.showConfirm(
            "Reset account",
            "This will erase all saved progress for this account, including typing stats, mission progress, and last saved values. Continue?",
            "RESET ALL",
            () -> {
                boolean reset = progressSaveService.resetProgress(user);
                uiSettingsService.delete(user);
                playerSession.setLoggedInUser(user);
                view.resetControlsToDefaults(user);
                applyMenuMusicVolumeFromControls();
                baselineSettings = captureCurrentSettings();
                refreshHomeIfAvailable();

                if (reset) {
                    view.showNotice("Reset account", "All saved progress and stats were reset for this account.");
                } else {
                    view.showNotice("Reset account", "Unable to reset account data right now. Please try again.");
                }
            }
        );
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
        persistUiSettingsIfLoggedIn();
        playerSession.clearLoggedInUser();
        navigator.goTo(SceneType.LOGIN);
    }

    private void persistUiSettingsIfLoggedIn() {
        String u = playerSession.getLoggedInUser();
        if (u == null || u.isBlank()) {
            return;
        }
        uiSettingsService.save(u, captureUiSettings());
    }

    private UiSettingsService.UiSettings captureUiSettings() {
        String difficulty = view.getDifficultyComboBox().getValue();
        String screen = view.getScreenModeComboBox().getValue();
        String resolution = view.getResolutionComboBox().getValue();
        String sessionLimit = view.getSessionTimeLimitComboBox().getValue();
        return new UiSettingsService.UiSettings(
            difficulty != null ? difficulty : "Normal",
            view.getWordSpeedSlider().getValue(),
            view.getPowerUpsEnabledCheckBox().isSelected(),
            view.getShowAttackProgressCheckBox().isSelected(),
            screen != null ? screen : "Fullscreen",
            resolution != null ? resolution : "1920 x 1080",
            (int) Math.round(view.getVolumeSlider().getValue()),
            (int) Math.round(view.getMusicVolumeSlider().getValue()),
            (int) Math.round(view.getSfxVolumeSlider().getValue()),
            view.getMuteAllCheckBox().isSelected(),
            sessionLimit != null ? sessionLimit : "30 minutes",
            view.getRequireBreaksCheckBox().isSelected(),
            view.getProgressReportsCheckBox().isSelected(),
            view.getSoundOnKeypressCheckBox().isSelected(),
            view.getUsePowerUp1Field().getText(),
            view.getUsePowerUp2Field().getText(),
            view.getUsePowerUp3Field().getText()
        );
    }

    private SettingsSnapshot captureCurrentSettings() {
        return new SettingsSnapshot(
            view.getDifficultyComboBox().getValue(),
            view.getPowerUpsEnabledCheckBox().isSelected(),
            view.getShowAttackProgressCheckBox().isSelected(),
            view.getScreenModeComboBox().getValue(),
            view.getResolutionComboBox().getValue(),
            (int) Math.round(view.getVolumeSlider().getValue()),
            (int) Math.round(view.getMusicVolumeSlider().getValue()),
            (int) Math.round(view.getSfxVolumeSlider().getValue()),
            view.getMuteAllCheckBox().isSelected(),
            view.getSessionTimeLimitComboBox().getValue(),
            view.getRequireBreaksCheckBox().isSelected(),
            view.getProgressReportsCheckBox().isSelected(),
            view.getSoundOnKeypressCheckBox().isSelected(),
            view.getUsePowerUp1Field().getText(),
            view.getUsePowerUp2Field().getText(),
            view.getUsePowerUp3Field().getText()
        );
    }

    private boolean hasSettingsChanges() {
        SettingsSnapshot baseline = baselineSettings;
        SettingsSnapshot current = captureCurrentSettings();
        return baseline == null || !Objects.equals(baseline, current);
    }

    public void setHomePrepareForShow(Runnable homePrepareForShow) {
        this.homePrepareForShow = homePrepareForShow;
    }

    private void navigateToHomeWithRefresh() {
        refreshHomeIfAvailable();
        navigator.goTo(SceneType.HOME);
    }

    private void navigateBackOrHomeWithRefresh() {
        refreshHomeIfAvailable();
        navigator.goBackOr(SceneType.HOME);
    }

    private void refreshHomeIfAvailable() {
        if (homePrepareForShow != null) {
            homePrepareForShow.run();
        }
    }
}
