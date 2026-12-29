package skypatrol;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashSet;
import java.util.Random;

public final class GameUI extends JPanel {
    final GameLoop game = new GameLoop(new Random());
    final HashSet<Integer> held = new HashSet<>();

    public GameUI() {
        setPreferredSize(new Dimension(GameLoop.WIDTH, GameLoop.HEIGHT));
        setBackground(new Color(0x091222));
        setFocusable(true);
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
        g.setPaint(new GradientPaint(0, 0, new Color(0x1A3155), 480, 720, new Color(0x080F23)));
        g.fillRect(0, 0, 540, 720);
        for (int i = 1; i < 128; i++) {
            int size = i % 3 + 1;
            g.setColor(new Color(159, 206, 255, 35 * size));
            g.fillOval(i * 197 % 540, (i * i * 13 + game.tick * size) % 720, size, size * 2);
        }
        for (var e : game.enemies) e.draw(g);
        for (var b : game.bullets) b.draw(g);
        if (game.invincible % 6 < 3 && game.player.hp > 0) game.player.draw(g);
        g.setColor(new Color(0x0B182C));
        g.fillRect(0, 0, 540, 66);
        g.setFont(new Font("Monospaced", Font.BOLD, 15));
        g.setColor(new Color(0x94AECB));
        g.drawString("HULL", 22, 25);
        g.drawString("WAVE 0" + game.level(), 200, 39);
        g.drawString("SCORE", 421, 23);
        g.setColor(new Color(0x58E6D5));
        for (int i = 0; i < game.player.hp; i++) g.fillRoundRect(22 + i * 23, 37, 19, 8, 5, 5);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Monospaced", Font.BOLD, 20));
        g.drawString(String.format("%08d", game.score), 421, 49);
        if (game.combo > 1) g.drawString("x" + game.combo, 335, 40);
        if (game.phase != GameLoop.Phase.PLAYING) {
            g.setColor(new Color(7, 17, 36, 225));
            g.fillRoundRect(40, 225, 460, 250, 32, 32);
            String title = switch (game.phase) {
                case READY -> "SKY PATROL";
                case PAUSED -> "PAUSED";
                default -> "GAME OVER";
            };
            g.setColor(new Color(0x58E6D5));
            centered(g, "S Q U A D R O N    /    0 7", 274, 13);
            g.setColor(Color.WHITE);
            centered(g, title, 337, 46);
            centered(g, game.phase == GameLoop.Phase.PAUSED ? "P   /   RESUME" : "ENTER   /   LAUNCH", 388, 18);
            g.setColor(new Color(0xA7BDD9));
            centered(g, "ARROWS   MOVE     SPACE   FIRE     P   PAUSE", 434, 13);
            centered(g, "SESSION BEST     " + game.best, 536, 15);
        }
        g.dispose();
    }

    void centered(Graphics2D g, String text, int y, int size) {
        g.setFont(new Font("Dialog", Font.BOLD, size));
        g.drawString(text, (540 - g.getFontMetrics().stringWidth(text)) / 2, y);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Sky Patrol");
            GameUI panel = new GameUI();
            frame.add(panel);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            panel.requestFocusInWindow();
            new Timer(20, e -> { panel.game.step(); panel.repaint(); }).start();
        });
    }
}
