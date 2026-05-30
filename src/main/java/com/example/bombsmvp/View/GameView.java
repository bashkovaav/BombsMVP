package com.example.BombsMVP.View;

import com.example.BombsMVP.Presenter.GamePresenter;

public interface GameView {
    void drawBoard();
    void showGameOverMessage();
    void showWinMessage();
    int getCellSize();
    void setPresenter(GamePresenter presenter);
}