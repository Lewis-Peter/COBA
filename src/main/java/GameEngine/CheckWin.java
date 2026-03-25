package GameEngine;

public class CheckWin {

    public static boolean checkWin(int[][] board, int player) {
        int size = board.length;
        int[][] dirs = {{0, 1}, {1, 0}, {1, 1}, {1, -1}};

        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (board[r][c] != player) continue;
                for (int[] d : dirs) {
                    int dr = d[0], dc = d[1];
                    // 只从每条连线的起点开始计数，避免重复
                    int prevR = r - dr, prevC = c - dc;
                    if (prevR >= 0 && prevR < size && prevC >= 0 && prevC < size
                            && board[prevR][prevC] == player) continue;
                    // 统计连续棋子数
                    int count = 0;
                    int cr = r, cc = c;
                    while (cr >= 0 && cr < size && cc >= 0 && cc < size
                            && board[cr][cc] == player) {
                        count++;
                        cr += dr;
                        cc += dc;
                    }
                    if (count >= 5) return true;
                }
            }
        }
        return false;
    }

    public static boolean isBoardFull(int[][] board) {
        for (int[] row : board) {
            for (int cell : row) {
                if (cell == 0) return false;
            }
        }
        return true;
    }
}
