package skypatrol;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.Locale;

final class FlightView {
    static final Rectangle action = new Rectangle(123, 549, 294, 58);
    static final Color ICE = new Color(0x79F9FF), GOLD = new Color(0xFFCE54);
    static final Color WHITE = new Color(0xF3FAFF), MUTED = new Color(0xB8CEE7);
    final Art art = new Art();

    private static void label(Graphics2D g, String text, int x, int y, int size, Color color) {
        g.setFont(new Font("Microsoft YaHei", Font.BOLD, size));
        g.setColor(color);
        g.drawString(text, x - g.getFontMetrics().stringWidth(text) / 2, y);
    }

    private static Shape cut(int x, int y, int w, int h, int d) {
        return new Polygon(new int[]{x+d,x+w,x+w,x+w-d,x,x},
                new int[]{y,y,y+h-d,y+h,y+h,d+y}, 6);
    }

    private static void title(Graphics2D g, String text, int center, int baseline, int width, int height,
                              Color top, Color bottom) {
        var font = new Font("Arial Black", Font.BOLD, 90);
        var glyph = font.createGlyphVector(g.getFontRenderContext(), text).getOutline();
        var bounds = glyph.getBounds2D();
        var t = new AffineTransform();
        t.translate(center - width * .5 - height * .10, baseline);
        t.shear(-.21, 0);
        t.scale(width / bounds.getWidth(), height / bounds.getHeight());
        t.translate(-bounds.getX(), -bounds.getMaxY());
        Shape word = t.createTransformedShape(glyph);
        g.setStroke(new BasicStroke(6, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0x040B27));
        g.draw(word);
        g.translate(0, 5);
        g.setColor(bottom.darker().darker());
        g.fill(word);
        g.translate(0, -5);
        g.setPaint(new GradientPaint(0, baseline-height, top, 0, baseline, bottom));
        g.fill(word);
        g.setStroke(new BasicStroke(1));
        g.setColor(top);
        g.draw(word);
    }

    void draw(Graphics2D g, GameLoop game, int idle) {
        g.drawImage(art.sky, 0, 0, null);
        boolean start = game.phase == GameLoop.Phase.READY;
        int t = start ? idle : game.tick;
        for (int i = 0; i < 68; i++) {
            int x = i * 173 % 540, y = (i * 103 + t * (1 + i % 3)) % 732;
            g.setColor(new Color(140, 209, 255, i % 4 == 0 ? 126 : 52));
            g.drawLine(x, y, x, y - (start ? 3 : 7) * (i % 3));
        }
        if (start) {
            intro(g, t);
        } else {
            battle(g, game);
            hud(g, game);
            if (game.phase != GameLoop.Phase.PLAYING) overlay(g, game);
        }
    }

    private void intro(Graphics2D g, int t) {
        g.setColor(new Color(0x75CEFF));
        for (int i = 0; i < 3; i++) {
            g.fill(cut(137 + 11*i, 49, 8, 8, 3));
            g.fill(cut(373 + 11*i, 49, 8, 8, 3));
        }
        label(g, "星   际   巡   航", 270, 60, 18, WHITE);
        title(g, "SKY", 118, 151, 140, 64, Color.WHITE, new Color(0x7CCBFF));
        title(g, "PATROL", 354, 151, 278, 64, new Color(0xFFF6A0), new Color(0xFF9A25));
        Art.glow(g, 250, 344, 170, new Color(28,160,255,130));
        for (int i = 0; i < 3; i++) {
            int x = 345 + 67*i;
            int y = 226 + i*i*13 + (int)(Math.sin(t*.04+i)*4);
            g.drawImage(art.enemy, x-24, y-24, 48, 48, null);
        }
        Graphics2D p = (Graphics2D)g.create();
        p.translate(253, 349 + Math.sin(t*.04)*6);
        p.rotate(.22);
        for (int x : new int[]{-21, 21}) {
            p.setPaint(new GradientPaint(0, 80, ICE, 0, 210, new Color(32,120,255,0)));
            p.fillPolygon(new int[]{x-8,x+8,x},new int[]{80,80,210},3);
            Art.glow(p, x, 113, 30, new Color(37,215,255,195));
        }
        p.drawImage(art.hero, -136, -136, 272, 272, null);
        p.dispose();
        button(g, "开始出击", "ENTER");
        controls(g);
    }

    private void button(Graphics2D g, String text, String key) {
        Shape base = cut(action.x, action.y, action.width, action.height, 15);
        g.translate(0,5);
        g.setColor(new Color(0xBD5E18));
        g.fill(base);
        g.translate(0,-5);
        g.setPaint(new GradientPaint(0,549,new Color(0xFFF288),0,607,new Color(0xFFAE2B)));
        g.fill(base);
        g.setStroke(new BasicStroke(2));
        g.setColor(new Color(0xFFF4B3));
        g.draw(base);
        Color ink = new Color(0x19162B);
        g.setColor(ink);
        g.fillPolygon(new int[]{165,165,178},new int[]{570,587,578},3);
        label(g,text,246,586,22,ink);
        g.drawRoundRect(319,566,66,25,8,8);
        label(g,key,352,583,12,ink);
    }

    private void controls(Graphics2D g) {
        label(g, "方向键  移动      /      空格  射击      /      P  暂停",270,663,14,MUTED);
    }

    private void battle(Graphics2D g, GameLoop game) {
        g.setColor(new Color(3, 6, 22, 70));
        g.fillRect(0, 0, 540, 720);
        for (var e : game.enemies) {
            int x = e.x + e.w / 2, y = e.y + e.h / 2;
            Art.glow(g,x,y,39,new Color(213,40,241,100));
            g.drawImage(art.enemy,x-30,y-30,60,60,null);
            if (e.hp < 3) {
                g.setColor(new Color(0xFF7193));
                g.fillRoundRect(x-12,y-27,8*e.hp,3,3,3);
            }
        }
        for (var b : game.bullets) {
            int x = b.x + b.w/2, y = b.y + b.h/2;
            Art.glow(g,x,y,16,b.isEnemy ? new Color(255,51,27,178) : new Color(42,221,255,175));
            BufferedImage sprite = b.isEnemy ? art.missile : art.plasma;
            g.drawImage(sprite,x-6,y-13,12,26,null);
        }
        for (var hit : game.impacts) {
            int age = game.tick - hit.start(), x = hit.x(), y = hit.y();
            Art.glow(g,x,y,42,new Color(255,121,36,Math.max(0,248-age*15)));
            g.setColor(new Color(255,212,100,245-age*9));
            for (int i=0; i<14; i++) {
                double a = i*Math.PI/7;
                int r = (int)(Math.sqrt(age)*(5+i%4));
                g.drawLine(x+(int)(r*Math.cos(a)),y+(int)(r*Math.sin(a)),
                        x+(int)((r+5)*Math.cos(a)),y+(int)((r+5)*Math.sin(a)));
            }
            if (y-age*2 > 94) label(g,"+"+hit.points(),x,y-age*2,16,GOLD);
        }
        if (game.player.hp <= 0) return;
        int x = game.player.x + game.player.w/2, y = game.player.y + game.player.h/2;
        Art.glow(g,x,y+20,38,new Color(18,170,255,137));
        if (game.invincible > 0) {
            g.setColor(new Color(100,236,255,60 + 10*(game.tick%12)));
            g.setStroke(new BasicStroke(2));
            g.drawOval(x-34,y-34,68,68);
        }
        g.drawImage(art.player,x-30,y-30,60,60,null);
        if (game.invincible > 42) {
            g.setColor(new Color(255,54,78,12*(game.invincible-42)));
            g.setStroke(new BasicStroke(12));
            g.drawRect(0,0,540,720);
        }
    }

    private void hud(Graphics2D g, GameLoop game) {
        g.setPaint(new GradientPaint(0,0,new Color(5,9,30,250),0,98,new Color(4,10,31,0)));
        g.fillRect(0,0,540,98);
        g.setColor(new Color(10,22,53,225));
        g.fillPolygon(new int[]{0,540,540,360,342,198,180,0},new int[]{0,0,61,61,77,77,61,61},8);
        g.setColor(new Color(0x4277A9));
        g.setStroke(new BasicStroke(1));
        g.drawPolyline(new int[]{0,180,198,342,360,540},new int[]{61,61,77,77,61,61},6);
        g.drawImage(art.player,10,10,40,40,null);
        label(g,"机体耐久",89,25,12,MUTED);
        for (int i=0; i<5; i++) {
            g.setColor(i < game.player.hp ? (game.player.hp < 2 ? Color.ORANGE : ICE) : new Color(0x2B405D));
            g.fill(cut(62+20*i,34,17,10,4));
        }
        label(g,"S C O R E",270,22,11,ICE);
        label(g,String.format(Locale.ROOT,"%07d",game.score),270,57,31,WHITE);
        label(g,"波次   0"+game.level(),410,game.combo>1?23:33,game.combo>1?14:17,WHITE);
        for(int i=0;i<8;i++) {
            g.setColor(i<game.level()?GOLD:new Color(0x35425F));
            if (game.combo<=1) g.fillRect(375+i*9,41,7,3);
        }
        g.setColor(new Color(0x344972));
        g.fillRoundRect(479,12,42,38,12,12);
        g.setColor(WHITE);
        g.fillRect(493,23,4,16);
        g.fillRect(503,23,4,16);
        if(game.combo > 1) {
            label(g,"连击  ×"+game.combo,410,44,15,GOLD);
            g.fillRect(375,49,game.streakTime*72/120,2);
        }
    }

    private void overlay(Graphics2D g, GameLoop game) {
        boolean pause = game.phase == GameLoop.Phase.PAUSED;
        g.setColor(new Color(2,5,23,200));
        g.fillRect(0,0,540,720);
        label(g,pause ? "任 务 暂 停" : "任 务 结 算",270,208,18,ICE);
        title(g,pause ? "PAUSED" : "GAME OVER",270,299,pause?270:390,58,WHITE,new Color(0x88CFFF));
        label(g,"得分    "+game.score+"       /       最高分    "+game.best,270,390,21,GOLD);
        button(g,pause ? "继续飞行" : "再次出击",pause ? "P" : "ENTER");
        controls(g);
    }
}
