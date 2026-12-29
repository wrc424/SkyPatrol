package skypatrol;

import java.awt.*;

public class FightPlane {
    int x, y;
    int speedX, speedY;
    int w, h;
    final boolean isEnemy;
    int hp;

    public FightPlane(int x, int y, int speedX, int speedY, boolean isEnemy) {
        this.x = x;
        this.y = y;
        this.speedX = speedX;
        this.speedY = speedY;
        this.isEnemy = isEnemy;
        w = isEnemy ? 44 : 40;
        h = isEnemy ? 40 : 48;
        hp = isEnemy ? 3 : 5;
    }

    void move() {
        if (isEnemy && (x + speedX < 0 || x + speedX > GameLoop.WIDTH - w)) speedX = -speedX;
        x = Math.clamp(x + speedX, 0, GameLoop.WIDTH - w);
        y += speedY;
        if (!isEnemy) y = Math.clamp(y, 76, GameLoop.HEIGHT - h - 8);
    }

    Rectangle bounds() {
        return new Rectangle(x + 5, y + 5, w - 10, h - 10);
    }

    void draw(Graphics2D g) {
        Graphics2D p = (Graphics2D) g.create();
        p.translate(x, y);
        if (isEnemy) {
            p.translate(w, h);
            p.rotate(Math.PI);
        }
        p.scale(w / 40.0, h / 48.0);
        p.setColor(new Color(isEnemy ? 0xFF715E : 0x49E2D3));
        p.fillPolygon(new int[]{20, 26, 40, 39, 24, 16, 1, 0, 14},
                new int[]{0, 21, 34, 40, 35, 35, 40, 34, 21}, 9);
        p.setColor(new Color(isEnemy ? 0xFFD3A5 : 0xDBFFFF));
        p.fillPolygon(new int[]{20, 27, 24, 16, 13}, new int[]{0, 34, 43, 43, 34}, 5);
        p.setColor(new Color(0x193454));
        p.fillOval(17, 14, 6, 13);
        p.setColor(new Color(0xFFA34D));
        p.fillPolygon(new int[]{17, 23, 20}, new int[]{43, 43, 52}, 3);
        p.dispose();
    }
}
