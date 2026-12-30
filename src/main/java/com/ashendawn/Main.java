package com.ashendawn;

import javafx.application.Application;

/** JavaFX entry point for the Phase 1 foundation. */
public final class Main extends Application {
    @Override
    public void start(javafx.stage.Stage stage) {
        new Game().start(stage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
