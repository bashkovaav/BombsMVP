package com.example.bombsmvp.View;

import com.example.bombsmvp.Presenter.GamePresenter;

public interface GameView {
    void drawBoard();
    void showGameOverMessage();
    void showWinMessage();
    int getCellSize();
    void setPresenter(GamePresenter presenter);
}