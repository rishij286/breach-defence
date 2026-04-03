/**
 * Coordinates settings updates for account, session limit, and audio controls.
 *
 * Course: CS2212B Winter 2026
 * Project: Breach Defense
 * @author Meet Bramhbatt
 */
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
import com.group24.app.view.SettingsView.PinCommitHandler;

/**
 * Controller for the Settings view.
 * <p>
 * Manages user interactions in the settings scene, including saving settings,
 * volume / mute for menu music, display options, and navigation back to other scenes.
 * </p>
 */
public class SettingsController {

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
        applyAudioVolumesFromControls();
        baselineSettings = captureCurrentSettings();
    }

    /**
     * Binds all button actions in the settings screen.
     */
    private void bindActions() {
        view.getSaveButton().setOnAction(event -> handleSave());
        view.getBackHomeButton().setOnAction(event -> navigateToHomeWithRefresh());
        view.getCancelButton().setOnAction(event -> navigateBackOrHomeWithRefresh());
        view.getLogoutButton().setOnAction(event -> handleLogout());
        view.getResetDefaultsButton().setOnAction(event -> handleResetDefaults());
        view.getChangeUsernameButton().setOnAction(event -> handleChangeUsername());
        view.getChangePinButton().setOnAction(event -> handleChangePin());
    }

    /**
     * Binds live listeners for master, music, SFX, and mute controls.
     */
    private void bindVolumeListeners() {
        view.getVolumeSlider().valueProperty().addListener((obs, o, n) -> applyAudioVolumesFromControls());
        view.getMusicVolumeSlider().valueProperty().addListener((obs, o, n) -> applyAudioVolumesFromControls());
        view.getSfxVolumeSlider().valueProperty().addListener((obs, o, n) -> applyAudioVolumesFromControls());
        view.getMuteAllCheckBox().selectedProperty().addListener((obs, o, n) -> applyAudioVolumesFromControls());
    }

    /**
     * Loads persisted audio values and applies them to controls and runtime state.
     */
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

    /**
     * Applies current slider and mute control values to runtime audio players.
     */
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

    /**
     * Persists current audio control values to settings storage.
     */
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

    /**
     * Saves current settings, including optional PIN verification for session limit changes.
     *
      * "This method was implemented with assistance from Claude Haiku 4.5."
     */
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

    /**
     * Resets visible controls to default values.
     */
    private void handleResetDefaults() {
        String u = playerSession.getLoggedInUser();
        view.resetControlsToDefaults(u != null ? u : "");
        applyAudioVolumesFromControls();
        view.showInfo("Controls reset to defaults.");
    }

    /**
     * Attempts to rename the current user in both CSV auth data and progress storage.
     *
      * "This method was implemented with assistance from Claude Haiku 4.5."
     */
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

    /**
     * Shows PIN create or update flow and commits the new value if validation succeeds.
     */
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

    /**
     * Checks whether PIN attempts are currently locked out.
     *
     * @return true when lockout is still active
     */
    private boolean isPinLockedOut() {
        return System.currentTimeMillis() < pinLockoutUntilEpochMs;
    }

    /**
     * Builds the lockout message shown to the user.
     *
     * @return lockout message including remaining seconds
     */
    private String pinLockoutMessage() {
        long sec = (pinLockoutUntilEpochMs - System.currentTimeMillis() + 999) / 1000;
        return "Too many incorrect PIN attempts. Try again in " + sec + " second(s).";
    }

    /**
     * Records a failed PIN attempt and applies lockout when the threshold is reached.
     */
    private void recordPinFailure() {
        consecutivePinFailures++;
        if (consecutivePinFailures >= MAX_PIN_FAILURES) {
            pinLockoutUntilEpochMs = System.currentTimeMillis() + PIN_LOCKOUT_MS;
            consecutivePinFailures = 0;
        }
    }

    /**
     * Resets failed PIN attempt tracking after successful verification.
     */
    private void recordPinSuccess() {
        consecutivePinFailures = 0;
    }

    /**
     * Saves progress, clears session identity, and returns to the login screen.
     */
    private void handleLogout() {
        progressSaveService.save(playerSession);
        playerSession.clearLoggedInUser();
        navigator.stopSessionTimer();
        navigator.goTo(SceneType.LOGIN);
    }

    /**
     * Captures current settings values from the view controls.
     *
     * @return immutable snapshot of current settings control values
     */
    private SettingsSnapshot captureCurrentSettings() {
        return new SettingsSnapshot(
            (int) Math.round(view.getVolumeSlider().getValue()),
            (int) Math.round(view.getMusicVolumeSlider().getValue()),
            (int) Math.round(view.getSfxVolumeSlider().getValue()),
            view.getMuteAllCheckBox().isSelected(),
            view.getSessionTimeLimitComboBox().getValue()
        );
    }

    /**
     * Checks whether current settings differ from the baseline snapshot.
     *
     * @return true when unsaved changes are present
     */
    private boolean hasSettingsChanges() {
        SettingsSnapshot baseline = baselineSettings;
        SettingsSnapshot current = captureCurrentSettings();
        return baseline == null || !Objects.equals(baseline, current);
    }

    /**
     * Registers a callback used to refresh home data when leaving settings.
     *
     * @param homePrepareForShow callback that prepares the Home scene before display
     */
    public void setHomePrepareForShow(Runnable homePrepareForShow) {
        this.homePrepareForShow = homePrepareForShow;
    }

    /**
     * Refreshes home state and navigates to the Home scene.
     */
    private void navigateToHomeWithRefresh() {
        refreshHomeIfAvailable();
        navigator.goTo(SceneType.HOME);
    }

    /**
     * Refreshes home state and navigates back, falling back to Home when needed.
     */
    private void navigateBackOrHomeWithRefresh() {
        refreshHomeIfAvailable();
        navigator.goBackOr(SceneType.HOME);
    }

    /**
     * Runs the registered Home refresh callback when available.
     */
    private void refreshHomeIfAvailable() {
        if (homePrepareForShow != null) {
            homePrepareForShow.run();
        }
    }
}
