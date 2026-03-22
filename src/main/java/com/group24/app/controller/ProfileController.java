package com.group24.app.controller;

import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import com.group24.app.view.ProfileView;

/**
 * Controller for the Profile view.
 * <p>
 * Handles navigation from the profile screen back to the home dashboard.
 * </p>
 *
 * @version 1.0
 */
public class ProfileController {

    private final ProfileView view;
    private final SceneNavigator navigator;

    /**
     * Creates a new ProfileController and binds view actions.
     *
     * @param view the Profile view to control
     * @param navigator the scene navigator for handling transitions
     */
    public ProfileController(ProfileView view, SceneNavigator navigator) {
        this.view = view;
        this.navigator = navigator;
        bindActions();
    }

    private void bindActions() {
        view.getBackHomeButton().setOnAction(event -> navigator.goTo(SceneType.HOME));
    }
}
