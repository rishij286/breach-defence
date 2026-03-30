package com.group24.app.controller;

import java.util.Objects;
import java.util.Optional;

import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import com.group24.app.service.AudioSettingsPersistenceService;
import com.group24.app.service.CsvAuthService;
import com.group24.app.service.MenuMusicPlayer;
import com.group24.app.service.PlayerSession;
import com.group24.app.service.PowerUpSfxPlayer;
import com.group24.app.service.ProgressSaveService;
import com.group24.app.service.RuntimeAudioSettings;
import com.group24.app.view.SettingsView;

import javafx.stage.Stage;

import com.group24.app.view.SettingsView.PinCommitHandler;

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

    private static final int MAX_PIN_FAILURES = 5;
    private static final long PIN_LOCKOUT_MS = 120_000L;

    private final SettingsView view;
    private final SceneNavigator navigator;
    private final PlayerSession playerSession;
    private final ProgressSaveService progressSaveService;
    private final MenuMusicPlayer menuMusicPlayer;
    private final RuntimeAudioSettings runtimeAudioSettings;
    private final AudioSettingsPersistenceService audioSettingsPersistenceService;
    private final PowerUpSfxPlayer powerUpSfxPlayer;
    private final CsvAuthService authService;
    private Runnable homePrepareForShow;
    private SettingsSnapshot baselineSettings;
    private boolean suppressAudioListenerUpdates;

    private int consecutivePinFailures;
    private long pinLockoutUntilEpochMs;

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
        String sessionTimeLimit
    ) { }

    /**
     * Creates a new SettingsController and binds view actions.
     *
     * @param view the Settings view to control
     * @param navigator the scene navigator for handling transitions
     * @param playerSession current user and stats snapshot for persistence
     * @param progressSaveService writes progress on logout / save
     * @param menuMusicPlayer menu background music whose volume follows audio settings
     * @param runtimeAudioSettings shared runtime audio settings values
     * @param audioSettingsPersistenceService persistent store for audio settings
     * @param powerUpSfxPlayer one-shot SFX player for gameplay power-up activations
     * @param authService CSV auth for parent PIN read/write
     */
    public SettingsController(SettingsView view, SceneNavigator navigator,
                              PlayerSession playerSession, ProgressSaveService progressSaveService,
                              MenuMusicPlayer menuMusicPlayer,
                              RuntimeAudioSettings runtimeAudioSettings,
                              AudioSettingsPersistenceService audioSettingsPersistenceService,
                              PowerUpSfxPlayer powerUpSfxPlayer,
                              CsvAuthService authService) {
        this.view = view;
        this.navigator = navigator;
        this.playerSession = playerSession;
        this.progressSaveService = progressSaveService;
        this.menuMusicPlayer = menuMusicPlayer;
        this.runtimeAudioSettings = runtimeAudioSettings;
        this.audioSettingsPersistenceService = audioSettingsPersistenceService;
        this.powerUpSfxPlayer = powerUpSfxPlayer;
        this.authService = authService;
        bindActions();
        bindVolumeListeners();
        loadPersistedAudioSettings();
        baselineSettings = captureCurrentSettings();
    }

    /**
     * Call before navigating to Settings so the account field and on-screen values match the session.
     */
    public void prepareForShow() {
        String u = playerSession.getLoggedInUser();
        view.getUsernameField().setText(u != null && !u.isBlank() ? u : "");
        String limit = playerSession.getSessionTimeLimit();
        var combo = view.getSessionTimeLimitComboBox();
        if (limit != null && combo.getItems().contains(limit)) {
            combo.getSelectionModel().select(limit);
        } else {
            combo.getSelectionModel().selectFirst();
        }
        syncDisplayControlsFromStage();
        applyAudioVolumesFromControls();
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
        view.getChangePinButton().setOnAction(event -> handleChangePin());
    }

    private void bindVolumeListeners() {
        view.getVolumeSlider().valueProperty().addListener((obs, o, n) -> applyAudioVolumesFromControls());
        view.getMusicVolumeSlider().valueProperty().addListener((obs, o, n) -> applyAudioVolumesFromControls());
        view.getSfxVolumeSlider().valueProperty().addListener((obs, o, n) -> applyAudioVolumesFromControls());
        view.getMuteAllCheckBox().selectedProperty().addListener((obs, o, n) -> applyAudioVolumesFromControls());
    }

    private void loadPersistedAudioSettings() {
        AudioSettingsPersistenceService.AudioSettingsSnapshot saved = audioSettingsPersistenceService.loadOrDefault();
        suppressAudioListenerUpdates = true;
        try {
            view.getVolumeSlider().setValue(saved.masterPercent());
            view.getMusicVolumeSlider().setValue(saved.musicPercent());
            view.getSfxVolumeSlider().setValue(saved.sfxPercent());
            view.getMuteAllCheckBox().setSelected(saved.muteAll());
        } finally {
            suppressAudioListenerUpdates = false;
        }
        applyAudioVolumesFromControls();
    }

    private void applyAudioVolumesFromControls() {
        if (suppressAudioListenerUpdates) {
            return;
        }

        int master = (int) Math.round(view.getVolumeSlider().getValue());
        int music = (int) Math.round(view.getMusicVolumeSlider().getValue());
        int sfx = (int) Math.round(view.getSfxVolumeSlider().getValue());
        boolean mute = view.getMuteAllCheckBox().isSelected();

        runtimeAudioSettings.apply(master, music, sfx, mute);
        menuMusicPlayer.setVolume(runtimeAudioSettings.effectiveMenuMusicVolume());
        powerUpSfxPlayer.setVolume(runtimeAudioSettings.effectiveSfxVolume());
    }

    private void persistAudioSettingsFromControls() {
        AudioSettingsPersistenceService.AudioSettingsSnapshot snapshot =
            new AudioSettingsPersistenceService.AudioSettingsSnapshot(
                (int) Math.round(view.getVolumeSlider().getValue()),
                (int) Math.round(view.getMusicVolumeSlider().getValue()),
                (int) Math.round(view.getSfxVolumeSlider().getValue()),
                view.getMuteAllCheckBox().isSelected(),
                System.currentTimeMillis(),
                1
            );
        audioSettingsPersistenceService.save(snapshot);
    }

    private void handleSave() {
        if (!hasSettingsChanges()) {
            navigateBackOrHomeWithRefresh();
            return;
        }
        SettingsSnapshot baseline = baselineSettings;
        SettingsSnapshot pending = captureCurrentSettings();
        String user = playerSession.getLoggedInUser();

        Runnable completeSave = () -> {
            playerSession.setSessionTimeLimit(view.getSessionTimeLimitComboBox().getValue());
            applyDisplaySettings();
            applyAudioVolumesFromControls();
            persistAudioSettingsFromControls();
            progressSaveService.save(playerSession);
            baselineSettings = captureCurrentSettings();
            view.showInfo("Settings saved");
        };

        if (user != null && !user.isBlank() && baseline != null
            && !Objects.equals(pending.sessionTimeLimit(), baseline.sessionTimeLimit())) {
            String storedPin = authService.getStoredPin(user);
            if (storedPin != null && !storedPin.isBlank()) {
                if (isPinLockedOut()) {
                    view.showNotice("Locked", pinLockoutMessage());
                    view.getSessionTimeLimitComboBox().getSelectionModel().select(baseline.sessionTimeLimit());
                    return;
                }
                view.showPinVerifyPanel(
                    "AUTHORIZE SESSION LIMIT",
                    pin -> {
                        if (pin == null || pin.isBlank()) {
                            return "Enter your PIN.";
                        }
                        if (!storedPin.equals(pin.trim())) {
                            recordPinFailure();
                            return "Incorrect PIN.";
                        }
                        recordPinSuccess();
                        return null;
                    },
                    completeSave,
                    () -> view.getSessionTimeLimitComboBox().getSelectionModel().select(baseline.sessionTimeLimit())
                );
                return;
            }
        }
        completeSave.run();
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
        applyAudioVolumesFromControls();
        view.showInfo("Controls reset to defaults.");
    }

    private void handleChangeUsername() {
        String current = playerSession.getLoggedInUser();
        if (current == null || current.isBlank()) {
            view.showNotice("Username", "Log in to change your username.");
            return;
        }
        String desired = view.getUsernameField().getText().trim();
        if (desired.isEmpty()) {
            view.showNotice("Username", "Username cannot be empty.");
            return;
        }
        if (desired.equalsIgnoreCase(current)) {
            view.showInfo("Username unchanged.");
            return;
        }

        Optional<String> csvError = authService.renameUsername(current, desired);
        if (csvError.isPresent()) {
            view.showNotice("Username", csvError.get());
            return;
        }

        if (!progressSaveService.renameProgressUsername(current, desired)) {
            Optional<String> rollback = authService.renameUsername(desired, current);
            if (rollback.isPresent()) {
                view.showNotice("Username", "Could not move saved progress and could not fully undo. Check users.csv.");
            } else {
                view.showNotice("Username", "Could not move saved progress. Username was reverted.");
            }
            return;
        }

        playerSession.replaceLoggedInUsername(desired);
        progressSaveService.save(playerSession);
        view.getUsernameField().setText(desired);
        baselineSettings = captureCurrentSettings();
        refreshHomeIfAvailable();
        view.showInfo("Username updated in users.csv.");
    }

    private void handleChangePin() {
        String user = playerSession.getLoggedInUser();
        if (user == null || user.isBlank()) {
            view.showNotice("PIN", "Log in to set or change the parent PIN.");
            return;
        }
        if (isPinLockedOut()) {
            view.showNotice("Locked", pinLockoutMessage());
            return;
        }
        boolean hasPin = !authService.getStoredPin(user).isEmpty();
        PinCommitHandler handler = (oldPin, newPin, confirmPin) -> {
            String n = newPin == null ? "" : newPin.trim();
            String c = confirmPin == null ? "" : confirmPin.trim();
            if (n.isEmpty()) {
                return "PIN cannot be empty.";
            }
            if (!n.equals(c)) {
                return "New PIN and confirm do not match.";
            }
            if (!hasPin) {
                if (authService.updateStoredPin(user, "", n)) {
                    recordPinSuccess();
                    view.showInfo("PIN saved.");
                    return null;
                }
                return "Could not save PIN.";
            }
            String old = oldPin == null ? "" : oldPin.trim();
            if (old.isEmpty()) {
                return "Enter your current PIN.";
            }
            if (authService.updateStoredPin(user, old, n)) {
                recordPinSuccess();
                view.showInfo("PIN updated.");
                return null;
            }
            recordPinFailure();
            return "Incorrect current PIN or could not save.";
        };
        view.showPinCommitPanel(hasPin, handler);
    }

    private boolean isPinLockedOut() {
        return System.currentTimeMillis() < pinLockoutUntilEpochMs;
    }

    private String pinLockoutMessage() {
        long sec = (pinLockoutUntilEpochMs - System.currentTimeMillis() + 999) / 1000;
        return "Too many incorrect PIN attempts. Try again in " + sec + " second(s).";
    }

    private void recordPinFailure() {
        consecutivePinFailures++;
        if (consecutivePinFailures >= MAX_PIN_FAILURES) {
            pinLockoutUntilEpochMs = System.currentTimeMillis() + PIN_LOCKOUT_MS;
            consecutivePinFailures = 0;
        }
    }

    private void recordPinSuccess() {
        consecutivePinFailures = 0;
    }

    private void handleLogout() {
        progressSaveService.save(playerSession);
        playerSession.clearLoggedInUser();
        navigator.stopSessionTimer();
        navigator.goTo(SceneType.LOGIN);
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
            view.getSessionTimeLimitComboBox().getValue()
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
