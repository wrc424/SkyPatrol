package skypatrol;

import org.junit.jupiter.api.Test;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import static org.junit.jupiter.api.Assertions.*;

class FlightViewTest {
    @Test void spritesAndScaledButtons() {
        var panel = new GameUI();
        for(var sprite : new BufferedImage[]{panel.view.art.missile,panel.view.art.plasma}) {
            assertEquals(0,sprite.getRGB(0,0)>>>24);
            assertTrue((sprite.getRGB(sprite.getWidth()/2,sprite.getHeight()/2)>>>24)>128);
        }
        panel.setSize(820,720);
        var image = new BufferedImage(820,720,BufferedImage.TYPE_INT_RGB);
        var g = image.createGraphics();
        try {
            panel.paint(g);
            click(panel,410,572);
            assertEquals(GameLoop.Phase.PLAYING,panel.game.phase);
            panel.game.step();
            panel.paint(g);
            click(panel,640,30);
            assertEquals(GameLoop.Phase.PAUSED,panel.game.phase);
            panel.paint(g);
            click(panel,410,572);
            assertEquals(GameLoop.Phase.PLAYING,panel.game.phase);
            panel.game.player.hp = 1;
            panel.game.hurt();
            panel.paint(g);
            assertEquals(GameLoop.Phase.OVER,panel.game.phase);
            click(panel,410,572);
            assertEquals(5,panel.game.player.hp);
        } finally {
            g.dispose();
        }
    }

    private static void click(GameUI panel,int x,int y) {
        var event = new MouseEvent(panel,MouseEvent.MOUSE_PRESSED,0,0,x,y,1,false);
        for(var handler:panel.getMouseListeners()) handler.mousePressed(event);
    }
}
