package com.example.gomoku.model;

public class GameBoard {
    private static final int BOARD_SIZE = 15;
    private int[][] board;
    private int currentPlayer;
    
    public GameBoard() {
        this.board = new int[BOARD_SIZE][BOARD_SIZE];
        this.currentPlayer = 1; // 1为黑子，2为白子
    }
    
    public boolean makeMove(int row, int col) {
        if (row < 0 || row >= BOARD_SIZE || col < 0 || col >= BOARD_SIZE) {
            return false;
        }
        if (board[row][col] != 0) {
            return false;
        }
        
        board[row][col] = currentPlayer;
        return true;
    }
    
    public boolean checkWin(int row, int col) {
        int player = board[row][col];
        
        // 检查四个方向：水平、垂直、对角线
        return checkDirection(row, col, 0, 1, player) || // 水平
               checkDirection(row, col, 1, 0, player) || // 垂直
               checkDirection(row, col, 1, 1, player) || // 主对角线
               checkDirection(row, col, 1, -1, player);  // 副对角线
    }
    
    private boolean checkDirection(int row, int col, int deltaRow, int deltaCol, int player) {
        int count = 1;
        
        // 向一个方向检查
        for (int i = 1; i < 5; i++) {
            int newRow = row + i * deltaRow;
            int newCol = col + i * deltaCol;
            if (newRow >= 0 && newRow < BOARD_SIZE && newCol >= 0 && newCol < BOARD_SIZE 
                && board[newRow][newCol] == player) {
                count++;
            } else {
                break;
            }
        }
        
        // 向相反方向检查
        for (int i = 1; i < 5; i++) {
            int newRow = row - i * deltaRow;
            int newCol = col - i * deltaCol;
            if (newRow >= 0 && newRow < BOARD_SIZE && newCol >= 0 && newCol < BOARD_SIZE 
                && board[newRow][newCol] == player) {
                count++;
            } else {
                break;
            }
        }
        
        return count >= 5;
    }
    
    public void switchPlayer() {
        currentPlayer = currentPlayer == 1 ? 2 : 1;
    }
    
    public int getCurrentPlayer() {
        return currentPlayer;
    }
    
    public int[][] getBoard() {
        return board;
    }
    
    public void reset() {
        this.board = new int[BOARD_SIZE][BOARD_SIZE];
        this.currentPlayer = 1;
    }
}