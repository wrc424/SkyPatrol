package skypatrol;

import java.util.*;
import static java.awt.event.KeyEvent.*;

/** 逻辑时间以 tick 为单位，暂停时所有冷却和刷新都冻结。 */
final class GameLoop {
    static final int WIDTH = 540, HEIGHT = 720;
    enum Phase { READY, PLAYING, PAUSED, OVER }
    record Impact(int x, int y, int start, int points) {}
    final List<Impact> impacts = new ArrayList<>();
    Phase phase = Phase.READY;
    final List<FightPlane> enemies = new ArrayList<>();
    final List<Bullet> bullets = new ArrayList<>();
    final Set<Integer> keys = new HashSet<>();
    final Random random;
    FightPlane player;
    int score, best, tick, invincible, reload, combo, streakTime, nextSpawn;

    GameLoop(Random random) {
        this.random = random;
        reset();
    }

    void reset() {
        enemies.clear();
        impacts.clear();
        bullets.clear();
        keys.clear();
        player = new FightPlane(250, 635, 0, 0, false);
        tick = score = invincible = reload = combo = streakTime = 0;
        nextSpawn = 1;
        phase = Phase.READY;
    }

    void press(int key) {
        if (key == VK_ENTER && (phase == Phase.READY || phase == Phase.OVER)) {
            reset();
            phase = Phase.PLAYING;
        } else if (key == VK_P && phase == Phase.PLAYING) {
            phase = Phase.PAUSED;
            keys.clear();
        } else if (key == VK_P && phase == Phase.PAUSED) {
            phase = Phase.PLAYING;
        } else if (phase == Phase.PLAYING) keys.add(key);
    }

    int level() { return Math.min(8, 1 + tick / 900); }

    void spawn() {
        int x = 24 + random.nextInt(WIDTH - 96);
        enemies.add(new FightPlane(x, -40, random.nextInt(5) - 2, 2 + level() / 3, true));
        nextSpawn = tick + 55 - 4 * level();
    }

    void hurt() {
        if (invincible > 0) return;
        player.hp--;
        combo = 0;
        invincible = 55;
        if (player.hp == 0) phase = Phase.OVER;
    }

    int axis(int negative, int positive) {
        return (keys.contains(positive) ? 1 : 0) - (keys.contains(negative) ? 1 : 0);
    }

    void step() {
        if (phase != Phase.PLAYING) return;
        tick++;
        impacts.removeIf(hit -> tick - hit.start() > 26);
        if (invincible > 0) invincible--;
        if (streakTime > 0 && --streakTime == 0) combo = 0;
        player.speedX = axis(VK_LEFT, VK_RIGHT) * 6;
        player.speedY = axis(VK_UP, VK_DOWN) * 6;
        player.move();
        if (reload > 0) reload--;
        if (keys.contains(VK_SPACE) && reload == 0) {
            bullets.add(new Bullet(player.x + player.w / 2 - 2, player.y, false));
            reload = 6;
        }
        if (tick >= nextSpawn) spawn();
        for (FightPlane enemy : enemies) {
            enemy.move();
            if (enemy.bounds().intersects(player.bounds())) {
                enemy.hp = 0;
                hurt();
            } else if (enemy.y > 60 && enemy.y < 560 && tick % 80 == 0) {
                for (int dx = -2; dx <= 2; dx += 2) {
                    Bullet shot = new Bullet(enemy.x + enemy.w / 2 - 4, enemy.y + enemy.h, true);
                    shot.speedX = dx;
                    bullets.add(shot);
                }
            }
        }
        bullets.removeIf(this::advance);
        enemies.removeIf(e -> e.hp == 0 || e.y > HEIGHT);
    }

    boolean advance(Bullet b) {
        b.move();
        if (b.y + b.h < 0 || b.y > HEIGHT || b.x + b.w < 0 || b.x > WIDTH) return true;
        if (b.isEnemy) {
            if (!b.isHit(player)) return false;
            hurt();
            return true;
        }
        for (FightPlane enemy : enemies) {
            if (!b.isHit(enemy)) continue;
            if (--enemy.hp == 0) {
                combo = Math.min(5, combo + 1);
                streakTime = 120;
                score += 100 * combo;
                impacts.add(new Impact(enemy.x + enemy.w / 2, enemy.y + enemy.h / 2, tick, 100 * combo));
                best = Math.max(best, score);
            }
            return true;
        }
        return false;
    }
}
