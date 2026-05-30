package com.example.BombsMVP.View;

import com.example.BombsMVP.Model.GameModel;
import com.example.BombsMVP.Presenter.GamePresenter;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.layout.Pane;

public class CanvasView implements GameView {
    private static final int CELL_SIZE = 30;

    private Canvas canvas;
    private GraphicsContext gc;
    private GameModel model;
    private GamePresenter presenter;
    private Pane root;

    public CanvasView(GameModel model, GamePresenter presenter) {
        this.model = model;
        this.presenter = presenter;

        canvas = new Canvas(model.getGridWidth() * CELL_SIZE,
                model.getGridHeight() * CELL_SIZE);
        gc = canvas.getGraphicsContext2D();
        root = new Pane(canvas);

        setupMouseHandlers();
    }

    private void setupMouseHandlers() {
        canvas.setOnMouseClicked(event -> {
            if (model.isGameOver()) return;

            int x = (int) (event.getX() / CELL_SIZE);
            int y = (int) (event.getY() / CELL_SIZE);

            if (x < 0 || x >= model.getGridWidth() ||
                    y < 0 || y >= model.getGridHeight()) return;

            if (event.getButton().toString().equals("PRIMARY")) {
                presenter.onLeftClick(x, y);
            } else if (event.getButton().toString().equals("SECONDARY")) {
                presenter.onRightClick(x, y);
            }

            drawBoard();
        });
    }

    @Override
    public void drawBoard() {
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());

        for (int y = 0; y < model.getGridHeight(); y++) {
            for (int x = 0; x < model.getGridWidth(); x++) {
                drawCell(x, y);
            }
        }

        drawGridLines();
    }

    private void drawCell(int x, int y) {
        double pixelX = x * CELL_SIZE;
        double pixelY = y * CELL_SIZE;
        int state = model.getCellState(x, y);

        if (state == GameModel.COVERED) {
            drawCoveredCell(pixelX, pixelY);
        } else if (state == GameModel.FLAGGED) {
            drawFlaggedCell(pixelX, pixelY);
        } else if (state == GameModel.REVEALED_BOMB) {
            drawBombCell(pixelX, pixelY);
        } else {
            drawRevealedCell(pixelX, pixelY, state);
        }
    }

    private void drawCoveredCell(double x, double y) {
        gc.setFill(Color.DARKGRAY);
        gc.fillRect(x + 1, y + 1, CELL_SIZE - 2, CELL_SIZE - 2);
        gc.setStroke(Color.LIGHTGRAY);
        gc.setLineWidth(2);
        gc.strokeLine(x, y, x + CELL_SIZE, y);
        gc.strokeLine(x, y, x, y + CELL_SIZE);
        gc.setStroke(Color.GRAY);
        gc.strokeLine(x + CELL_SIZE, y, x + CELL_SIZE, y + CELL_SIZE);
        gc.strokeLine(x, y + CELL_SIZE, x + CELL_SIZE, y + CELL_SIZE);
    }

    private void drawFlaggedCell(double x, double y) {
        drawCoveredCell(x, y);
        gc.setFill(Color.RED);
        gc.fillRect(x + 6, y + 6, CELL_SIZE - 12, 3);
        gc.fillRect(x + 8, y + 9, 3, CELL_SIZE - 15);
    }

    private void drawBombCell(double x, double y) {
        gc.setFill(Color.RED);
        gc.fillRect(x + 1, y + 1, CELL_SIZE - 2, CELL_SIZE - 2);
        gc.setFill(Color.BLACK);
        gc.fillOval(x + 5, y + 5, CELL_SIZE - 10, CELL_SIZE - 10);
        gc.fillRect(x + CELL_SIZE/2 - 1, y + 3, 2, 4);
        gc.fillOval(x + CELL_SIZE/2 - 3, y + 2, 6, 4);
    }

    private void drawRevealedCell(double x, double y, int value) {
        gc.setFill(Color.LIGHTGRAY);
        gc.fillRect(x + 1, y + 1, CELL_SIZE - 2, CELL_SIZE - 2);

        if (value > 0 && value < 9) {
            drawNumber(x, y, value);
        }
    }

    private void drawNumber(double x, double y, int number) {
        gc.setFont(Font.font("Arial", 16));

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
        double textWidth = gc.getFont().getSize() * text.length() * 0.6;
        double textHeight = gc.getFont().getSize();

        gc.fillText(text,
                x + CELL_SIZE/2 - textWidth/2,
                y + CELL_SIZE/2 + textHeight/3);
    }

    private void drawGridLines() {
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(1);

        for (int x = 0; x <= model.getGridWidth(); x++) {
            gc.strokeLine(x * CELL_SIZE, 0, x * CELL_SIZE, model.getGridHeight() * CELL_SIZE);
        }

        for (int y = 0; y <= model.getGridHeight(); y++) {
            gc.strokeLine(0, y * CELL_SIZE, model.getGridWidth() * CELL_SIZE, y * CELL_SIZE);
        }
    }

    @Override
    public void showGameOverMessage() {
        gc.setFill(Color.RED);
        gc.setFont(Font.font("Arial", 24));
        String text = "Игра окончена! Вы проиграли!";
        double textWidth = gc.getFont().getSize() * text.length() * 0.3;
        gc.fillText(text,
                canvas.getWidth()/2 - textWidth/2,
                canvas.getHeight()/2);
    }

    @Override
    public void showWinMessage() {
        gc.setFill(Color.GREEN);
        gc.setFont(Font.font("Arial", 24));
        String text = "Поздравляем! Вы победили!";
        double textWidth = gc.getFont().getSize() * text.length() * 0.3;
        gc.fillText(text,
                canvas.getWidth()/2 - textWidth/2,
                canvas.getHeight()/2);

        new Thread(() -> {
            try {
                Thread.sleep(3000);
                System.exit(0);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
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