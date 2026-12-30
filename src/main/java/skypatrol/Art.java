package skypatrol;

import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.Random;
import javax.imageio.ImageIO;

/** Keep original PNGs in the jar. Decode and downsample once, never inside paintComponent. */
final class Art {
    final BufferedImage sky = landscape();
    final BufferedImage hero, player, enemy, plasma, missile;

    Art() {
        BufferedImage fighter = load("mf");
        hero = shrink(fighter, 520, 520);
        player = shrink(hero, 124, 124);
        enemy = shrink(load("df"), 120, 120);
        plasma = projectile("mb");
        missile = projectile("db");
    }

    private static BufferedImage load(String name) {
        try (InputStream data = Art.class.getResourceAsStream("/img/" + name + ".png")) {
            if (data == null) throw new FileNotFoundException(name);
            return ImageIO.read(data);
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    private static BufferedImage projectile(String name) {
        var image = load(name);
        int w = image.getWidth(), h = image.getHeight();
        // Only key out the light checkerboard connected to the outer edge.
        // The black outline protects white highlights inside the projectile.
        var out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB_PRE);
        int[] rgb = image.getRGB(0, 0, w, h, null, 0, w);
        int[] queue = new int[w * h];
        int tail = 0;
        for (int i = 0; i < rgb.length; i++) {
            if (i < w || i >= rgb.length - w || i % w == 0 || i % w == w - 1)
                tail = visit(i, rgb, queue, tail);
        }
        for (int head = 0; head < tail; head++) {
            int i = queue[head];
            if (i % w != 0) tail = visit(i - 1, rgb, queue, tail);
            if (i % w != w - 1) tail = visit(i + 1, rgb, queue, tail);
            if (i >= w) tail = visit(i - w, rgb, queue, tail);
            if (i < rgb.length - w) tail = visit(i + w, rgb, queue, tail);
        }
        out.setRGB(0, 0, w, h, rgb, 0, w);
        return shrink(out, 36, 88);
    }

    private static int visit(int index, int[] pixels, int[] queue, int tail) {
        int p = pixels[index];
        if ((p & 255) > 190 && (p >> 8 & 255) > 190 && (p >> 16 & 255) > 190) {
            queue[tail++] = index;
            pixels[index] = 0;
        }
        return tail;
    }

    private static BufferedImage shrink(BufferedImage image, int w, int h) {
        while (image.getWidth() != w || image.getHeight() != h) {
            int nextW = Math.max(w, image.getWidth() / 2);
            int nextH = Math.max(h, image.getHeight() / 2);
            var small = new BufferedImage(nextW, nextH, BufferedImage.TYPE_INT_ARGB_PRE);
            Graphics2D g = small.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(image, 0, 0, nextW, nextH, null);
            g.dispose();
            image = small;
        }
        return image;
    }

    static void glow(Graphics2D g, double x, double y, float r, Color c) {
        g.setPaint(new RadialGradientPaint((float)x, (float)y, r, new float[]{0, 1},
                new Color[]{c, new Color(c.getRGB() & 0xffffff, true)}));
        g.fill(new Ellipse2D.Double(x-r, y-r, r*2, r*2));
    }

    private static BufferedImage landscape() {
        var sky = new BufferedImage(540, 720, BufferedImage.TYPE_INT_RGB);
        var g = sky.createGraphics();
        var stars = new Random(17);
        g.setColor(new Color(0x050922));
        g.fillRect(0, 0, 540, 720);
        glow(g, 80, 215, 350, new Color(70, 35, 165, 135));
        glow(g, 480, 530, 280, new Color(23, 76, 203, 105));
        for (int i = 0; i < 950; i++) {
            int x = stars.nextInt(540), y = stars.nextInt(720);
            int size = i % 23 == 0 ? 2 : 1;
            g.setColor(new Color(177, 210, 255, 24 + stars.nextInt(170)));
            g.fillRect(x, y, size, size);
        }
        BufferedImage bg = load("background");
        int top = 178, bottom = 544;
        // Blend the wide original into a portrait sky without stretching the horizon.
        for (int y = top; y < bottom; y++) {
            int source = (y - top) * bg.getHeight() / (bottom - top);
            float opacity = Math.min(1f, Math.min((y - top) / 46f, (bottom - y) / 90f));
            g.setComposite(AlphaComposite.SrcOver.derive(opacity));
            g.drawImage(bg, 0, y, 540, y + 1, 0, source, bg.getWidth(), source + 1, null);
        }
        g.setComposite(AlphaComposite.SrcOver);
        g.setPaint(new RadialGradientPaint(270, 335, 444, new float[]{0f,.68f,1f},
                new Color[]{new Color(0,true), new Color(3,7,25,30), new Color(1,3,16,160)}));
        g.fillRect(0, 0, 540, 720);
        g.dispose();
        return sky;
    }
}
