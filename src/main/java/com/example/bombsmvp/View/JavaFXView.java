package com.example.BombsMVP.View;

import com.example.BombsMVP.Model.GameModel;
import com.example.BombsMVP.Presenter.GamePresenter;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.input.MouseButton;
import javafx.util.Duration;

public class JavaFXView implements GameView {
    private static final int CELL_SIZE = 40;

    private GridPane gridPane;
    private Button[][] buttons;
    private GameModel model;
    private GamePresenter presenter;
    private VBox root;
    private VBox messageOverlay;
    private boolean showingMessage = false;

    public JavaFXView(GameModel model, GamePresenter presenter) {
        this.model = model;
        this.presenter = presenter;

        createUI();
    }

    private void createUI() {
        root = new VBox(10);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #e0e0e0; -fx-padding: 20;");

        createGameGrid();
    }

    private void createGameGrid() {
        gridPane = new GridPane();
        gridPane.setAlignment(Pos.CENTER);
        gridPane.setHgap(0);
        gridPane.setVgap(0);

        buttons = new Button[model.getGridHeight()][model.getGridWidth()];

        for (int y = 0; y < model.getGridHeight(); y++) {
            for (int x = 0; x < model.getGridWidth(); x++) {
                Button btn = createCellButton(x, y);
                buttons[y][x] = btn;
                gridPane.add(btn, x, y);
            }
        }

        root.getChildren().add(gridPane);
    }

    private Button createCellButton(int x, int y) {
        Button btn = new Button();
        btn.setPrefSize(CELL_SIZE, CELL_SIZE);
        btn.setMinSize(CELL_SIZE, CELL_SIZE);
        btn.setMaxSize(CELL_SIZE, CELL_SIZE);

        btn.setStyle("-fx-background-color: #b0b0b0; -fx-border-color: #808080; -fx-border-width: 0.5;");

        btn.setOnMouseClicked(event -> {
            if (model.isGameOver() || showingMessage) return;

            if (event.getButton() == MouseButton.PRIMARY) {
                presenter.onLeftClick(x, y);
            } else if (event.getButton() == MouseButton.SECONDARY) {
                presenter.onRightClick(x, y);
            }
        });

        return btn;
    }

    private void updateCell(int x, int y) {
        Button btn = buttons[y][x];
        int state = model.getCellState(x, y);

        btn.setPrefSize(CELL_SIZE, CELL_SIZE);
        btn.setMinSize(CELL_SIZE, CELL_SIZE);
        btn.setMaxSize(CELL_SIZE, CELL_SIZE);

        if (state == GameModel.COVERED) {
            btn.setText("");
            btn.setStyle("-fx-background-color: #b0b0b0; -fx-border-color: #808080; -fx-border-width: 0.5;");
        } else if (state == GameModel.FLAGGED) {
            btn.setText("⚑");
            btn.setStyle("-fx-text-fill: red; -fx-font-size: 20; -fx-background-color: #b0b0b0; -fx-border-color: #808080; -fx-border-width: 0.5;");
        } else if (state == GameModel.REVEALED_BOMB) {
            btn.setText("💣");
            btn.setStyle("-fx-background-color: #ff4444; -fx-font-size: 18; -fx-border-color: #808080; -fx-border-width: 0.5;");
        } else if (state >= 0 && state <= 8) {
            if (state == 0) {
                btn.setText("");
                btn.setStyle("-fx-background-color: #d0d0d0; -fx-border-color: #808080; -fx-border-width: 0.5;");
            } else {
                btn.setText(String.valueOf(state));
                btn.setStyle(getNumberStyle(state) + " -fx-border-color: #808080; -fx-border-width: 0.5;");
            }
        }
    }

    private String getNumberStyle(int number) {
        String color;
        switch (number) {
            case 1: color = "#0000FF"; break;
            case 2: color = "#008000"; break;
            case 3: color = "#FF0000"; break;
            case 4: color = "#00008B"; break;
            case 5: color = "#8B0000"; break;
            case 6: color = "#008080"; break;
            case 7: color = "#000000"; break;
            case 8: color = "#808080"; break;
            default: color = "#000000";
        }
        return String.format("-fx-text-fill: %s; -fx-font-weight: bold; -fx-font-size: 16; " +
                "-fx-background-color: #d0d0d0;", color);
    }

    @Override
    public void drawBoard() {
        for (int y = 0; y < model.getGridHeight(); y++) {
            for (int x = 0; x < model.getGridWidth(); x++) {
                updateCell(x, y);
            }
        }
        gridPane.layout();
    }

    private void showMessage(String title, String subtitle, Color titleColor) {
        if (showingMessage) return;
        showingMessage = true;

        // Отключаем все кнопки
        for (int y = 0; y < model.getGridHeight(); y++) {
            for (int x = 0; x < model.getGridWidth(); x++) {
                buttons[y][x].setDisable(true);
            }
        }

        // Создаем overlay для затемнения
        messageOverlay = new VBox();
        messageOverlay.setAlignment(Pos.CENTER);
        messageOverlay.setStyle("-fx-background-color: rgba(0,0,0,0.75);");
        messageOverlay.setPrefSize(
                model.getGridWidth() * CELL_SIZE,
                model.getGridHeight() * CELL_SIZE
        );

        // Создаем красивую карточку сообщения
        VBox messageCard = new VBox(20);
        messageCard.setAlignment(Pos.CENTER);
        messageCard.setStyle(
                "-fx-background-color: white; " +
                        "-fx-padding: 30 50 30 50; " +
                        "-fx-background-radius: 20; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 10);"
        );
        messageCard.setMaxWidth(400);

        // Заголовок
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        titleLabel.setTextFill(titleColor);
        titleLabel.setAlignment(Pos.CENTER);

        // Подзаголовок
        Label subtitleLabel = new Label(subtitle);
        subtitleLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 18));
        subtitleLabel.setTextFill(Color.GRAY);
        subtitleLabel.setAlignment(Pos.CENTER);

        // Кнопка выхода
        Button exitButton = new Button("Выйти");
        exitButton.setStyle(
                "-fx-background-color: " + (titleColor == Color.GREEN ? "#4CAF50" : "#f44336") + "; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-size: 14; " +
                        "-fx-font-weight: bold; " +
                        "-fx-padding: 8 20 8 20; " +
                        "-fx-background-radius: 25; " +
                        "-fx-cursor: hand;"
        );
        exitButton.setOnMouseClicked(e -> System.exit(0));
        exitButton.setOnMouseEntered(e -> exitButton.setStyle(
                "-fx-background-color: " + (titleColor == Color.GREEN ? "#45a049" : "#d32f2f") + "; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-size: 14; " +
                        "-fx-font-weight: bold; " +
                        "-fx-padding: 8 20 8 20; " +
                        "-fx-background-radius: 25; " +
                        "-fx-cursor: hand;"
        ));
        exitButton.setOnMouseExited(e -> exitButton.setStyle(
                "-fx-background-color: " + (titleColor == Color.GREEN ? "#4CAF50" : "#f44336") + "; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-size: 14; " +
                        "-fx-font-weight: bold; " +
                        "-fx-padding: 8 20 8 20; " +
                        "-fx-background-radius: 25; " +
                        "-fx-cursor: hand;"
        ));

        messageCard.getChildren().addAll(titleLabel, subtitleLabel, exitButton);
        messageOverlay.getChildren().add(messageCard);

        // Добавляем overlay в корневой контейнер
        root.getChildren().add(messageOverlay);

        // Анимация появления
        messageOverlay.setOpacity(0);
        javafx.animation.Timeline fadeIn = new javafx.animation.Timeline();
        fadeIn.getKeyFrames().add(
                new javafx.animation.KeyFrame(Duration.millis(300),
                        new javafx.animation.KeyValue(messageOverlay.opacityProperty(), 1))
        );
        fadeIn.play();
    }

    @Override
    public void showGameOverMessage() {
        showMessage("ИГРА ОКОНЧЕНА", "Вы проиграли", Color.RED);
    }

    @Override
    public void showWinMessage() {
        showMessage("ПОБЕДА!", "Вы выиграли", Color.GREEN);
    }

    @Override
    public int getCellSize() {
        return CELL_SIZE;
    }

    @Override
    public void setPresenter(GamePresenter presenter) {
        this.presenter = presenter;
    }

    public VBox getRoot() {
        return root;
    }
}