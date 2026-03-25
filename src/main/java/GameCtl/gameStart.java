package GameCtl;

import GUI.GomokuGameGUI;
import javax.swing.SwingUtilities;

public class gameStart {
    public static void launch() {
        SwingUtilities.invokeLater(() -> {
            GomokuGameGUI game = new GomokuGameGUI();
            game.setVisible(true);
        });
    }
}
