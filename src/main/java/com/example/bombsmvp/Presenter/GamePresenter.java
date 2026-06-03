package com.example.bombsmvp.Presenter;

import com.example.bombsmvp.View.GameView;
import com.example.bombsmvp.Model.GameModel;

public class GamePresenter {
    private GameModel model;
    private GameView view;

    public GamePresenter(GameModel model, GameView view) {
        this.model = model;
        this.view = view;
    }

    public void onLeftClick(int x, int y) {
        boolean gameResult = model.revealCell(x, y);
        view.drawBoard();

        if (model.isGameOver()) {
            if (gameResult) {
                view.showWinMessage();
            } else {
                view.showGameOverMessage();
            }
        }
    }

    public void onRightClick(int x, int y) {
        model.toggleFlag(x, y);
        view.drawBoard();
    }

    public void resetGame() {
        model.initializeGame();
        view.drawBoard();
    }
}