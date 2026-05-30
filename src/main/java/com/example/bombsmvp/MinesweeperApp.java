package com.example.BombsMVP;

import com.example.BombsMVP.Model.GameModel;
import com.example.BombsMVP.Presenter.GamePresenter;
import com.example.BombsMVP.View.CanvasView;
import com.example.BombsMVP.View.JavaFXView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MinesweeperApp extends Application {
    private static final boolean USE_JAVAFX_VIEW = true; // true = JavaFX, false = Canvas

    // Настройки игры
    private static final int GRID_WIDTH = 6;
    private static final int GRID_HEIGHT = 6;
    private static final int BOMB_COUNT = 4;

    @Override
    public void start(Stage primaryStage) {
        GameModel model = new GameModel(GRID_WIDTH, GRID_HEIGHT, BOMB_COUNT);

        if (USE_JAVAFX_VIEW) {
            JavaFXView view = new JavaFXView(model, null);
            GamePresenter presenter = new GamePresenter(model, view);
            view.setPresenter(presenter);

            Scene scene = new Scene(view.getRoot(),
                    GRID_WIDTH * view.getCellSize() + 40,
                    GRID_HEIGHT * view.getCellSize() + 60);
            primaryStage.setTitle("Сапер - JavaFX View");
            primaryStage.setScene(scene);
        } else {
            CanvasView view = new CanvasView(model, null);
            GamePresenter presenter = new GamePresenter(model, view);
            view.setPresenter(presenter);

            Scene scene = new Scene(view.getRoot(),
                    GRID_WIDTH * view.getCellSize(),
                    GRID_HEIGHT * view.getCellSize());
            primaryStage.setTitle("Сапер - Canvas View");
            primaryStage.setScene(scene);
        }

        primaryStage.setResizable(false);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
