package com.group24.app.controller;

import com.group24.app.navigation.SceneNavigator;
import com.group24.app.navigation.SceneType;
import com.group24.app.view.TutorialView;

/**
 * Controller for the multi-page tutorial scene: page navigation and return to main menu.
 */
public class TutorialController {

    private final TutorialView view;
    private final SceneNavigator navigator;
    private int pageIndex;

    public TutorialController(TutorialView view, SceneNavigator navigator) {
        this.view = view;
        this.navigator = navigator;
        this.pageIndex = 0;
        bindActions();
    }

    private void bindActions() {
        view.getBackButton().setOnAction(event -> navigator.goTo(SceneType.HOME));
        view.getPrevButton().setOnAction(event -> {
            if (pageIndex > 0) {
                pageIndex--;
                view.showPage(pageIndex);
            }
        });
        view.getNextButton().setOnAction(event -> {
            if (pageIndex < view.getPageCount() - 1) {
                pageIndex++;
                view.showPage(pageIndex);
            }
        });
    }
}
