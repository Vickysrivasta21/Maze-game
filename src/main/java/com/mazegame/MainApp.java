package com.mazegame;

import com.mazegame.config.GameConstants;
import com.mazegame.view.GameUI;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;

/**
 * Application entry point.
 * Creates the GameUI programmatically, fits the window to 85% of the screen,
 * and applies the dark theme CSS.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        GameUI gameUI = new GameUI();

        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        double windowWidth = screenBounds.getWidth() * GameConstants.WINDOW_SCREEN_RATIO;
        double windowHeight = screenBounds.getHeight() * GameConstants.WINDOW_SCREEN_RATIO;

        Scene scene = new Scene(gameUI.getRoot(), windowWidth, windowHeight);

        String css = getClass().getResource("styles/main.css").toExternalForm();
        scene.getStylesheets().add(css);

        primaryStage.setTitle(GameConstants.WINDOW_TITLE);
        primaryStage.setScene(scene);

        primaryStage.setX((screenBounds.getWidth() - windowWidth) / 2);
        primaryStage.setY((screenBounds.getHeight() - windowHeight) / 2);

        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
