package skypatrol;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashSet;
import java.util.Random;

public final class GameUI extends JPanel {
    final GameLoop game = new GameLoop(new Random());
    final HashSet<Integer> held = new HashSet<>();

    final FlightView view = new FlightView();
    int idle;

    public GameUI() {
        setPreferredSize(new Dimension(GameLoop.WIDTH, GameLoop.HEIGHT));
        setBackground(new Color(0x091222));
        setFocusable(true);
        addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                double scale = Math.min(getWidth() / 540.0, getHeight() / 720.0);
                int x = (int)((e.getX() - getWidth() / 2.0) / scale + 270);
                int y = (int)((e.getY() - getHeight() / 2.0) / scale + 360);
                if (game.phase == GameLoop.Phase.PLAYING) {
                    if (new Rectangle(476, 10, 54, 54).contains(x,y)) game.press(KeyEvent.VK_P);
                } else if (FlightView.action.contains(x, y)) {
                    game.press(game.phase == GameLoop.Phase.PAUSED ? KeyEvent.VK_P : KeyEvent.VK_ENTER);
                }
            }
        });
        addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (held.add(e.getKeyCode())) game.press(e.getKeyCode());
            }
            public void keyReleased(KeyEvent e) {
                held.remove(e.getKeyCode());
                game.keys.remove(e.getKeyCode());
            }
        });
        addFocusListener(new FocusAdapter() {
            public void focusLost(FocusEvent e) {
                held.clear();
                if (game.phase == GameLoop.Phase.PLAYING) game.press(KeyEvent.VK_P);
            }
        });
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        double scale = Math.min(getWidth() / 540.0, getHeight() / 720.0);
        g.translate((getWidth() - 540 * scale) / 2, (getHeight() - 720 * scale) / 2);
        g.scale(scale, scale);
        g.clipRect(0, 0, 540, 720);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        view.draw(g, game, idle);
        g.dispose();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Sky Patrol");
            GameUI panel = new GameUI();
            frame.setIconImage(panel.view.art.player);
            frame.add(panel);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            panel.requestFocusInWindow();
            new Timer(20, e -> { panel.idle++; panel.game.step(); panel.repaint(); }).start();
        });
    }
}
