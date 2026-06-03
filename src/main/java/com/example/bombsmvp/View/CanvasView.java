package com.example.bombsmvp.View;

import com.example.bombsmvp.Model.GameModel;
import com.example.bombsmvp.Presenter.GamePresenter;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.layout.Pane;
import javafx.scene.text.TextAlignment;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

public class CanvasView implements GameView {
    private static final int CELL_SIZE = 30;

    private Canvas canvas;
    private GraphicsContext gc;
    private GameModel model;
    private GamePresenter presenter;
    private Pane root;
    private boolean showingMessage = false;
    private StackPane messageOverlay;

    public CanvasView(GameModel model, GamePresenter presenter) {
        this.model = model;
        this.presenter = presenter;

        canvas = new Canvas(model.getGridWidth() * CELL_SIZE,
                model.getGridHeight() * CELL_SIZE);
        gc = canvas.getGraphicsContext2D();
        root = new Pane(canvas);

        root.setStyle("-fx-background-color: #e0e0e0;");

        setupMouseHandlers();
        drawBoard();
    }

    private void setupMouseHandlers() {
        canvas.setOnMouseClicked(event -> {
            if (model.isGameOver() || showingMessage) return;

            int x = (int) (event.getX() / CELL_SIZE);
            int y = (int) (event.getY() / CELL_SIZE);

            if (x < 0 || x >= model.getGridWidth() ||
                    y < 0 || y >= model.getGridHeight()) return;

            if (event.getButton().toString().equals("PRIMARY")) {
                presenter.onLeftClick(x, y);
            } else if (event.getButton().toString().equals("SECONDARY")) {
                presenter.onRightClick(x, y);
            }
        });
    }

    @Override
    public void drawBoard() {
        if (showingMessage) return;

        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        for (int y = 0; y < model.getGridHeight(); y++) {
            for (int x = 0; x < model.getGridWidth(); x++) {
                drawCellBackground(x, y);
            }
        }

        for (int y = 0; y < model.getGridHeight(); y++) {
            for (int x = 0; x < model.getGridWidth(); x++) {
                drawCellContent(x, y);
            }
        }

        drawGridLines();
    }

    private void drawCellBackground(int x, int y) {
        double pixelX = x * CELL_SIZE;
        double pixelY = y * CELL_SIZE;
        int state = model.getCellState(x, y);

        if (state == GameModel.COVERED || state == GameModel.FLAGGED) {
            gc.setFill(Color.DARKGRAY);
            gc.fillRect(pixelX, pixelY, CELL_SIZE, CELL_SIZE);
        } else if (state == GameModel.REVEALED_BOMB) {
            gc.setFill(Color.RED);
            gc.fillRect(pixelX, pixelY, CELL_SIZE, CELL_SIZE);
        } else {
            gc.setFill(Color.LIGHTGRAY);
            gc.fillRect(pixelX, pixelY, CELL_SIZE, CELL_SIZE);
        }
    }

    private void drawCellContent(int x, int y) {
        double pixelX = x * CELL_SIZE;
        double pixelY = y * CELL_SIZE;
        int state = model.getCellState(x, y);

        if (state == GameModel.COVERED) {
            drawCoveredEffect(pixelX, pixelY);
        } else if (state == GameModel.FLAGGED) {
            drawFlag(pixelX, pixelY);
        } else if (state == GameModel.REVEALED_BOMB) {
            drawBomb(pixelX, pixelY);
        } else if (state > 0 && state < 9) {
            drawNumber(pixelX, pixelY, state);
        }
    }

    private void drawCoveredEffect(double x, double y) {
        gc.setStroke(Color.LIGHTGRAY);
        gc.setLineWidth(1.5);
        gc.strokeLine(x, y, x + CELL_SIZE, y);
        gc.strokeLine(x, y, x, y + CELL_SIZE);
        gc.setStroke(Color.GRAY);
        gc.strokeLine(x + CELL_SIZE, y, x + CELL_SIZE, y + CELL_SIZE);
        gc.strokeLine(x, y + CELL_SIZE, x + CELL_SIZE, y + CELL_SIZE);
    }

    private void drawFlag(double x, double y) {
        drawCoveredEffect(x, y);
        gc.setFill(Color.RED);
        gc.fillRect(x + 6, y + 6, CELL_SIZE - 12, 3);
        gc.fillRect(x + 8, y + 9, 3, CELL_SIZE - 15);
        gc.fillPolygon(
                new double[]{x + 6, x + 6, x + 15},
                new double[]{y + 6, y + 12, y + 9},
                3
        );
    }

    private void drawBomb(double x, double y) {
        gc.setFill(Color.BLACK);
        gc.fillOval(x + 5, y + 5, CELL_SIZE - 10, CELL_SIZE - 10);
        gc.fillRect(x + CELL_SIZE/2 - 1, y + 3, 2, 4);
        gc.fillOval(x + CELL_SIZE/2 - 3, y + 2, 6, 4);
    }

    private void drawNumber(double x, double y, int number) {
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 16));

        switch (number) {
            case 1: gc.setFill(Color.BLUE); break;
            case 2: gc.setFill(Color.GREEN); break;
            case 3: gc.setFill(Color.RED); break;
            case 4: gc.setFill(Color.DARKBLUE); break;
            case 5: gc.setFill(Color.DARKRED); break;
            case 6: gc.setFill(Color.TEAL); break;
            case 7: gc.setFill(Color.BLACK); break;
            case 8: gc.setFill(Color.GRAY); break;
        }

        String text = String.valueOf(number);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.fillText(text, x + CELL_SIZE/2, y + CELL_SIZE/2 + 5);
    }

    private void drawGridLines() {
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(0.8);

        for (int x = 0; x <= model.getGridWidth(); x++) {
            gc.strokeLine(x * CELL_SIZE, 0, x * CELL_SIZE, model.getGridHeight() * CELL_SIZE);
        }

        for (int y = 0; y <= model.getGridHeight(); y++) {
            gc.strokeLine(0, y * CELL_SIZE, model.getGridWidth() * CELL_SIZE, y * CELL_SIZE);
        }
    }

    private void showMessage(String title, String subtitle, Color titleColor) {
        if (showingMessage) return;
        showingMessage = true;

        // Создаем overlay
        messageOverlay = new StackPane();
        messageOverlay.setStyle("-fx-background-color: rgba(0,0,0,0.75);");
        messageOverlay.setPrefSize(canvas.getWidth(), canvas.getHeight());

        // Создаем карточку сообщения
        VBox messageCard = new VBox(15);
        messageCard.setAlignment(javafx.geometry.Pos.CENTER);
        messageCard.setStyle(
                "-fx-background-color: white; " +
                        "-fx-padding: 25 40 25 40; " +
                        "-fx-background-radius: 15; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 10);"
        );
        messageCard.setMaxWidth(350);

        // Заголовок
        javafx.scene.control.Label titleLabel = new javafx.scene.control.Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        titleLabel.setTextFill(titleColor);
        titleLabel.setAlignment(javafx.geometry.Pos.CENTER);

        // Подзаголовок
        javafx.scene.control.Label subtitleLabel = new javafx.scene.control.Label(subtitle);
        subtitleLabel.setFont(Font.font("Arial", 16));
        subtitleLabel.setTextFill(Color.GRAY);
        subtitleLabel.setAlignment(javafx.geometry.Pos.CENTER);

        // Кнопка выхода
        Button exitButton = new Button("Выйти");
        exitButton.setStyle(
                "-fx-background-color: " + (titleColor == Color.GREEN ? "#4CAF50" : "#f44336") + "; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-size: 14; " +
                        "-fx-font-weight: bold; " +
                        "-fx-padding: 8 25 8 25; " +
                        "-fx-background-radius: 20; " +
                        "-fx-cursor: hand;"
        );
        exitButton.setOnMouseClicked(e -> Platform.exit());
        exitButton.setOnMouseEntered(e -> exitButton.setStyle(
                "-fx-background-color: " + (titleColor == Color.GREEN ? "#45a049" : "#d32f2f") + "; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-size: 14; " +
                        "-fx-font-weight: bold; " +
                        "-fx-padding: 8 25 8 25; " +
                        "-fx-background-radius: 20; " +
                        "-fx-cursor: hand;"
        ));
        exitButton.setOnMouseExited(e -> exitButton.setStyle(
                "-fx-background-color: " + (titleColor == Color.GREEN ? "#4CAF50" : "#f44336") + "; " +
                        "-fx-text-fill: white; " +
                        "-fx-font-size: 14; " +
                        "-fx-font-weight: bold; " +
                        "-fx-padding: 8 25 8 25; " +
                        "-fx-background-radius: 20; " +
                        "-fx-cursor: hand;"
        ));

        messageCard.getChildren().addAll(titleLabel, subtitleLabel, exitButton);
        messageOverlay.getChildren().add(messageCard);

        // Добавляем overlay поверх canvas с задержкой, чтобы сначала отрисовалась бомба
        PauseTransition delay = new PauseTransition(Duration.millis(50));
        delay.setOnFinished(e -> root.getChildren().add(messageOverlay));
        delay.play();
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

    public Pane getRoot() {
        return root;
    }
}