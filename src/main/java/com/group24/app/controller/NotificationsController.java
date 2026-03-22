package com.group24.app.controller;

import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import com.group24.app.view.NotificationsView;

/**
 * Controller for the Notifications view.
 * <p>
 * Handles navigation back to home and marking notifications as read.
 * </p>
 *
 * @version 1.0
 */
public class NotificationsController {

    private final NotificationsView view;
    private final SceneNavigator navigator;

    /**
     * Creates a new NotificationsController and binds view actions.
     *
     * @param view the Notifications view to control
     * @param navigator the scene navigator for handling transitions
     */
    public NotificationsController(NotificationsView view, SceneNavigator navigator) {
        this.view = view;
        this.navigator = navigator;
        bindActions();
    }

    private void bindActions() {
        view.getBackHomeButton().setOnAction(event -> navigator.goTo(SceneType.HOME));
        view.getMarkAllReadButton().setOnAction(event -> view.showInfo("All transmissions marked as read."));
    }
}
