package GUI;

import GameEngine.CheckWin;
import GameEngine.GameEngine;
import GameCtl.CodeUploadHandler;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GomokuGameGUI extends JFrame {

    // ── 棋盘尺寸常量 ────────────────────────────────────────────────────────────
    private static final int SIZE      = GameEngine.BOARD_SIZE; // 15
    private static final int CELL      = 36;                    // 格距（px）
    private static final int PAD       = 30;                    // 边距（px）
    private static final int BOARD_PX  = CELL * (SIZE - 1) + PAD * 2; // 棋盘面板像素宽高

    // ── 游戏状态 ─────────────────────────────────────────────────────────────────
    private final GameEngine engine = new GameEngine();
    private boolean gameRunning    = false;
    private boolean humanVsAi      = false;   // false = AI对战，true = 人机对战
    private boolean waitingHuman   = false;   // 人机模式下等待玩家落子

    // ── UI 组件 ──────────────────────────────────────────────────────────────────
    private JPanel  boardPanel;
    private JLabel  statusLabel;
    private Timer   aiTimer; // AI对战模式：每步间隔

    // ── 构造 ──────────────────────────────────────────────────────────────────────
    public GomokuGameGUI() {
        initWindow();
        buildMenu();
        buildBoard();
        buildStatus();

        // AI 对战计时器，每 600ms 走一步
        aiTimer = new Timer(600, e -> {
            if (!engine.isGameOver()) {
                engine.makeAiMove();
                boardPanel.repaint();
                if (engine.isGameOver()) {
                    aiTimer.stop();
                    gameRunning = false;
                    showResult();
                }
            }
        });
    }

    // ── 窗口初始化 ────────────────────────────────────────────────────────────────
    private void initWindow() {
        setTitle("五子棋游戏");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        ImageIcon icon = new ImageIcon("src/asset/favicon/favicon.png");
        setIconImage(icon.getImage());
    }

    // ── 菜单栏 ────────────────────────────────────────────────────────────────────
    private void buildMenu() {
        JMenuBar bar = new JMenuBar();
        setJMenuBar(bar);

        // 文件
        JMenu file = new JMenu("文件");
        bar.add(file);
        JMenuItem upload = new JMenuItem("上传用户代码");
        file.add(upload);
        upload.addActionListener(e -> CodeUploadHandler.handleUploadCode());

        // 游戏控制
        JMenu ctrl = new JMenu("游戏控制");
        bar.add(ctrl);

        JMenuItem aiVsAi = new JMenuItem("AI 对战模式");
        ctrl.add(aiVsAi);
        aiVsAi.addActionListener(e -> { humanVsAi = false; startGame(); });

        JMenuItem humanVsAiItem = new JMenuItem("人机对战模式（你执黑）");
        ctrl.add(humanVsAiItem);
        humanVsAiItem.addActionListener(e -> { humanVsAi = true; startGame(); });

        ctrl.addSeparator();
        JMenuItem reset = new JMenuItem("重置游戏");
        ctrl.add(reset);
        reset.addActionListener(e -> startGame());

        // 退出
        JMenu exit = new JMenu("退出");
        bar.add(exit);
        JMenuItem exitItem = new JMenuItem("退出游戏");
        exit.add(exitItem);
        exitItem.addActionListener(e -> System.exit(0));
    }

    // ── 棋盘面板 ──────────────────────────────────────────────────────────────────
    private void buildBoard() {
        boardPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                render((Graphics2D) g);
            }
        };
        boardPanel.setPreferredSize(new Dimension(BOARD_PX, BOARD_PX));
        boardPanel.setBackground(new Color(219, 175, 84)); // 木色

        boardPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (humanVsAi && waitingHuman && gameRunning) {
                    handleClick(e.getX(), e.getY());
                }
            }
        });

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(boardPanel, BorderLayout.CENTER);
    }

    private void buildStatus() {
        statusLabel = new JLabel("请从「游戏控制」菜单选择模式开始", SwingConstants.CENTER);
        statusLabel.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        getContentPane().add(statusLabel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
    }

    // ── 开始 / 重置 ───────────────────────────────────────────────────────────────
    private void startGame() {
        aiTimer.stop();
        engine.reset();
        gameRunning   = true;
        waitingHuman  = false;
        boardPanel.repaint();

        if (!humanVsAi) {
            // AI vs AI
            setStatus("AI 对战中：随机AI（黑） vs Minimax AI（白）");
            aiTimer.start();
        } else {
            // Human vs AI
            waitingHuman = true;
            setStatus("人机对战 ─ 你的回合（黑棋），请点击落子");
        }
    }

    // ── 人机落子处理 ──────────────────────────────────────────────────────────────
    private void handleClick(int mouseX, int mouseY) {
        // 将像素坐标映射到最近的交叉点
        int col = Math.round((float)(mouseX - PAD) / CELL);
        int row = Math.round((float)(mouseY - PAD) / CELL);

        if (!engine.placeMove(row, col)) return; // 位置无效

        boardPanel.repaint();

        if (engine.isGameOver()) {
            gameRunning  = false;
            waitingHuman = false;
            showResult();
            return;
        }

        // 轮到 AI（Minimax，玩家2）
        waitingHuman = false;
        setStatus("AI 思考中…");

        SwingWorker<int[], Void> worker = new SwingWorker<int[], Void>() {
            @Override
            protected int[] doInBackground() {
                return engine.computeMinimaxMove();
            }

            @Override
            protected void done() {
                try {
                    int[] aiMove = get();
                    engine.placeMove(aiMove[0], aiMove[1]);
                    boardPanel.repaint();

                    if (engine.isGameOver()) {
                        gameRunning  = false;
                        waitingHuman = false;
                        showResult();
                    } else {
                        waitingHuman = true;
                        setStatus("你的回合（黑棋），请点击落子");
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        };
        worker.execute();
    }

    // ── 渲染棋盘 ──────────────────────────────────────────────────────────────────
    private void render(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 画格线
        g.setColor(new Color(100, 70, 20));
        g.setStroke(new BasicStroke(1f));
        for (int i = 0; i < SIZE; i++) {
            int x = PAD + i * CELL;
            int y = PAD + i * CELL;
            g.drawLine(x, PAD, x, PAD + (SIZE - 1) * CELL);
            g.drawLine(PAD, y, PAD + (SIZE - 1) * CELL, y);
        }

        // 画星位（天元 + 四星）
        g.setColor(new Color(80, 50, 10));
        for (int[] pt : new int[][]{{3,3},{3,11},{7,7},{11,3},{11,11}}) {
            int px = PAD + pt[1] * CELL;
            int py = PAD + pt[0] * CELL;
            g.fillOval(px - 4, py - 4, 8, 8);
        }

        // 画棋子
        int[][] board = engine.getBoardState();
        int r = CELL / 2 - 2; // 棋子半径
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (board[row][col] == 0) continue;
                int px = PAD + col * CELL;
                int py = PAD + row * CELL;

                if (board[row][col] == 1) {
                    // 黑棋
                    g.setPaint(new GradientPaint(px - r, py - r, Color.GRAY,
                            px + r, py + r, Color.BLACK));
                    g.fillOval(px - r, py - r, r * 2, r * 2);
                    g.setColor(new Color(40, 40, 40));
                    g.drawOval(px - r, py - r, r * 2, r * 2);
                } else {
                    // 白棋
                    g.setPaint(new GradientPaint(px - r, py - r, Color.WHITE,
                            px + r, py + r, new Color(200, 200, 200)));
                    g.fillOval(px - r, py - r, r * 2, r * 2);
                    g.setColor(new Color(130, 130, 130));
                    g.drawOval(px - r, py - r, r * 2, r * 2);
                }
            }
        }
    }

    // ── 游戏结果弹窗 ─────────────────────────────────────────────────────────────
    private void showResult() {
        String msg;
        int w = engine.getWinner();
        if (w == 1) {
            msg = humanVsAi ? "恭喜，你赢了！🎉" : "随机 AI（黑棋）获胜！";
        } else if (w == 2) {
            msg = humanVsAi ? "AI 获胜，再接再厉！" : "Minimax AI（白棋）获胜！";
        } else {
            msg = "平局！";
        }
        setStatus("游戏结束 ─ " + msg);
        JOptionPane.showMessageDialog(this, msg, "游戏结束", JOptionPane.INFORMATION_MESSAGE);
    }

    private void setStatus(String text) {
        statusLabel.setText(text);
    }

    // ── 入口 ─────────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GomokuGameGUI game = new GomokuGameGUI();
            game.setVisible(true);
        });
    }
}
