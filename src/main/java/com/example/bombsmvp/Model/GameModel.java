package com.example.bombsmvp.Model;

import java.util.Random;

public class GameModel {
    // Константы состояний клеток
    public static final int EMPTY = 0;
    public static final int BOMB = 9;
    public static final int COVERED = 10;
    public static final int FLAGGED = 11;
    public static final int REVEALED_BOMB = 12;

    private int[][] grid;
    private int[][] state;
    private boolean gameOver;
    private boolean firstClick;
    private int cellsToReveal;

    private final int gridWidth;
    private final int gridHeight;
    private final int bombCount;

    public GameModel(int gridWidth, int gridHeight, int bombCount) {
        this.gridWidth = gridWidth;
        this.gridHeight = gridHeight;
        this.bombCount = bombCount;
        initializeGame();
    }

    public void initializeGame() {
        grid = new int[gridHeight][gridWidth];
        state = new int[gridHeight][gridWidth];
        gameOver = false;
        firstClick = true;
        cellsToReveal = gridWidth * gridHeight - bombCount;

        for (int y = 0; y < gridHeight; y++) {
            for (int x = 0; x < gridWidth; x++) {
                grid[y][x] = EMPTY;
                state[y][x] = COVERED;
            }
        }
    }

    public void placeBombs(int safeX, int safeY) {
        int bombsPlaced = 0;
        Random random = new Random();

        while (bombsPlaced < bombCount) {
            int x = random.nextInt(gridWidth);
            int y = random.nextInt(gridHeight);

            if (Math.abs(x - safeX) <= 1 && Math.abs(y - safeY) <= 1) {
                continue;
            }

            if (grid[y][x] != BOMB) {
                grid[y][x] = BOMB;
                bombsPlaced++;
            }
        }
    }

    public void calculateNumbers() {
        for (int y = 0; y < gridHeight; y++) {
            for (int x = 0; x < gridWidth; x++) {
                if (grid[y][x] != BOMB) {
                    grid[y][x] = countAdjacentBombs(x, y);
                }
            }
        }
    }

    private int countAdjacentBombs(int x, int y) {
        int count = 0;
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (dx == 0 && dy == 0) continue;
                int nx = x + dx;
                int ny = y + dy;
                if (nx >= 0 && nx < gridWidth && ny >= 0 && ny < gridHeight) {
                    if (grid[ny][nx] == BOMB) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    public boolean revealCell(int x, int y) {
        if (x < 0 || x >= gridWidth || y < 0 || y >= gridHeight) return false;
        if (state[y][x] != COVERED) return false;

        if (firstClick) {
            placeBombs(x, y);
            calculateNumbers();
            firstClick = false;
        }

        state[y][x] = grid[y][x];

        if (grid[y][x] == BOMB) {
            gameOver = true;
            revealAllBombs();
            return false;
        }

        cellsToReveal--;

        if (cellsToReveal == 0) {
            gameOver = true;
            return true;
        }

        if (grid[y][x] == EMPTY) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    revealCell(x + dx, y + dy);
                }
            }
        }

        return false;
    }

    public void toggleFlag(int x, int y) {
        if (state[y][x] == COVERED) {
            state[y][x] = FLAGGED;
        } else if (state[y][x] == FLAGGED) {
            state[y][x] = COVERED;
        }
    }

    private void revealAllBombs() {
        for (int y = 0; y < gridHeight; y++) {
            for (int x = 0; x < gridWidth; x++) {
                if (grid[y][x] == BOMB) {
                    state[y][x] = REVEALED_BOMB;
                }
            }
        }
    }

    public int getGridWidth() { return gridWidth; }
    public int getGridHeight() { return gridHeight; }
    public int getCellContent(int x, int y) { return grid[y][x]; }
    public int getCellState(int x, int y) { return state[y][x]; }
    public boolean isGameOver() { return gameOver; }
    public boolean isFirstClick() { return firstClick; }
}