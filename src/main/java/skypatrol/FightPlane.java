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

}
