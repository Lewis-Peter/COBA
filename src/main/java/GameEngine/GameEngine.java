package GameEngine;

import AI.MinimaxAI;
import AI.RandomAI;

public class GameEngine {

    public static final int BOARD_SIZE = 15;

    private int[][] boardState;
    private int currentPlayer; // 1 = 随机AI / 黑棋，2 = Minimax AI / 白棋
    private int winner;        // 0=进行中，1=玩家1胜，2=玩家2胜
    private final RandomAI randomAI;
    private final MinimaxAI minimaxAI;

    public GameEngine() {
        boardState = new int[BOARD_SIZE][BOARD_SIZE];
        currentPlayer = 1;
        winner = 0;
        randomAI = new RandomAI();
        minimaxAI = new MinimaxAI();
    }

    public int[][] getBoardState() { return boardState; }
    public int getCurrentPlayer()  { return currentPlayer; }
    public int getWinner()         { return winner; }

    public boolean isGameOver() {
        return winner != 0 || CheckWin.isBoardFull(boardState);
    }

    /**
     * 在指定位置落子（当前玩家）。
     * 返回 true 表示落子成功，false 表示位置无效或游戏已结束。
     */
    public boolean placeMove(int row, int col) {
        if (row < 0 || row >= BOARD_SIZE || col < 0 || col >= BOARD_SIZE) return false;
        if (boardState[row][col] != 0 || isGameOver()) return false;

        boardState[row][col] = currentPlayer;
        if (CheckWin.checkWin(boardState, currentPlayer)) {
            winner = currentPlayer;
        }
        currentPlayer = (currentPlayer == 1) ? 2 : 1;
        return true;
    }

    /**
     * AI 自动落子（AI vs AI 模式使用）：
     * 玩家1 → RandomAI，玩家2 → MinimaxAI。
     * 返回落子坐标 [row, col]，游戏已结束时返回 null。
     */
    public int[] makeAiMove() {
        if (isGameOver()) return null;
        int[] move = (currentPlayer == 1)
                ? randomAI.makeMove(boardState)
                : minimaxAI.makeMove(boardState);
        placeMove(move[0], move[1]);
        return move;
    }

    /**
     * 仅计算 Minimax AI 的最佳落点，不实际落子（供人机模式 SwingWorker 使用）。
     */
    public int[] computeMinimaxMove() {
        return minimaxAI.makeMove(boardState);
    }

    public void reset() {
        boardState = new int[BOARD_SIZE][BOARD_SIZE];
        currentPlayer = 1;
        winner = 0;
    }
}
