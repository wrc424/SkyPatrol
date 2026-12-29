package skypatrol;

import java.awt.*;

public class Bullet {
    int x, y;
    int speedX, speedY;
    int w, h;
    final boolean isEnemy;

    /*子弹类——游戏中所有子弹的模型
    敌机子弹和玩家子弹公用此类 通过isEnemy 字段区分行为
     */
    public Bullet(int x, int y, boolean isEnemy) {
        this.x = x;
        this.y = y;
        this.isEnemy = isEnemy;
        w = isEnemy ? 8 : 5;
        h = isEnemy ? 10 : 16;
        speedY = isEnemy ? 5 : -12;
    }

    void move() {
        x += speedX;
        y += speedY;
    }

    boolean isHit(FightPlane fp) {
        return fp.hp > 0 && fp.isEnemy != isEnemy && fp.bounds().intersects(x, y, w, h);
    }

    void draw(Graphics2D g) {
        g.setColor(new Color(isEnemy ? 0xFF805C : 0x8EFFF1));
        g.fillRoundRect(x, y, w, h, w, w);
        g.setColor(Color.WHITE);
        g.fillRoundRect(x + 2, y + 2, w - 4, h - 4, 4, 4);
    }
}
