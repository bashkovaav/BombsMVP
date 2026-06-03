package com.example.bombsmvp;

import com.example.bombsmvp.Model.GameModel;
import com.example.bombsmvp.Presenter.GamePresenter;
import com.example.bombsmvp.View.CanvasView;
import com.example.bombsmvp.View.GameView;
import com.example.bombsmvp.View.JavaFXView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MinesweeperApp extends Application {
    // Измените на false для Canvas
    private static final boolean USE_JAVAFX_VIEW = false;

    private static final int GRID_WIDTH = 20;
    private static final int GRID_HEIGHT = 16;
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

            // ВАЖНО: правильный размер сцены
            Scene scene = new Scene(view.getRoot(),
                    GRID_WIDTH * view.getCellSize(),
                    GRID_HEIGHT * view.getCellSize());
            primaryStage.setTitle("Сапер - Canvas View");
            primaryStage.setScene(scene);
        }

        primaryStage.setResizable(false);
        primaryStage.show();

        // Принудительно вызываем отрисовку
        if (!USE_JAVAFX_VIEW) {
            model.initializeGame();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}