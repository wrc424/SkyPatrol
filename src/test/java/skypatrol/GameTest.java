package skypatrol;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Random;
import static java.awt.event.KeyEvent.*;

class GameTest {
    GameLoop g = new GameLoop(new Random(37));
    @BeforeEach void launch() { g.press(VK_ENTER); }

    @Test void pausesAndRestarts() {
        g.press(VK_P);
        g.step();
        assertEquals(0, g.tick);
        g.press(VK_P);
        g.player.hp = 1;
        g.hurt();
        assertEquals(GameLoop.Phase.OVER, g.phase);
        g.press(VK_ENTER);
        assertEquals(5, g.player.hp);
        assertEquals(GameLoop.Phase.PLAYING, g.phase);
    }

    @Test void scoresOnceAndReclaimsEntities() {
        FightPlane e = new FightPlane(100, 100, 0, 0, true);
        g.enemies.add(e);
        for (int i = 0; i < 4; i++) g.bullets.add(new Bullet(115, 123, false));
        g.step();
        assertEquals(100, g.score);
        assertFalse(g.enemies.contains(e));
        assertEquals(1, g.bullets.size());
        for (int i = 0; i < 20; i++) g.step();
        assertTrue(g.bullets.isEmpty());
    }

    @Test void damageCooldown() {
        g.hurt();
        g.hurt();
        assertEquals(4, g.player.hp);
        for (int i = 0; i < 55; i++) g.step();
        g.hurt();
        assertEquals(3, g.player.hp);
    }

    @Test void sustainedFireAndBounds() {
        g.invincible = 12000;
        g.press(VK_LEFT);
        g.press(VK_DOWN);
        g.press(VK_SPACE);
        for (int i = 0; i < 10000; i++) {
            g.step();
            assertTrue(g.enemies.size() < 30 && g.bullets.size() < 200);
        }
        assertEquals(0, g.player.x);
        assertTrue(g.player.y + g.player.h <= GameLoop.HEIGHT);
        assertEquals(8, g.level());
    }
}
