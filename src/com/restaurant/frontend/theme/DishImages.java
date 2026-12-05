package com.restaurant.frontend.theme;

import com.restaurant.backend.model.Category;
import com.restaurant.backend.model.MenuItem;

import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads dish photos from the images/ folder and scales them to fill a box (cropping the edges
 * like a "cover" fit). When a dish has no photo, or the file is missing, it draws an
 * illustrated placeholder that matches the dish's category, so the menu never shows a broken image.
 *
 * [MODULE 2 - Static Methods and Fields] A static utility with a static cache shared by every card.
 */
public final class DishImages {

    private static final Map<String, BufferedImage> ORIGINALS = new HashMap<>();
    private static final Map<String, BufferedImage> SCALED = new HashMap<>();

    private DishImages() { }

    /** @return true when the dish has a photo file that can actually be read */
    public static boolean hasPhoto(MenuItem item) {
        return loadOriginal(item.getImagePath()) != null;
    }

    /** [MODULE 3 - Method Overloading] render(item, w, h) and render(path, category, name, w, h). */
    public static BufferedImage render(MenuItem item, int width, int height) {
        return render(item.getImagePath(), item.getCategory(), item.getName(), width, height);
    }

    public static BufferedImage render(String path, Category category, String name, int width, int height) {
        width = Math.max(1, width);
        height = Math.max(1, height);
        String key = path + "|" + category + "|" + name + "|" + width + "x" + height;
        BufferedImage cached = SCALED.get(key);
        if (cached != null) {
            return cached;
        }
        BufferedImage original = loadOriginal(path);
        BufferedImage result = original != null
                ? coverScale(original, width, height)
                : placeholder(category, name, width, height);
        SCALED.put(key, result);
        return result;
    }

    /** Forget cached images, e.g. after the manager replaces a photo. */
    public static void clearCache() {
        ORIGINALS.clear();
        SCALED.clear();
    }

    // ------------------------------------------------------------------ loading

    private static BufferedImage loadOriginal(String path) {
        if (path == null || path.isBlank()) {
            return null;
        }
        if (ORIGINALS.containsKey(path)) {
            return ORIGINALS.get(path);
        }
        BufferedImage img = null;
        try {
            File file = new File(path);
            if (file.isFile()) {
                img = ImageIO.read(file);
            }
        } catch (Exception ignored) {
            // Unreadable file: fall back to the placeholder.
        }
        ORIGINALS.put(path, img);
        return img;
    }

    /** Scales to cover the box, cropping the overflow evenly. Halves in steps for a smooth result. */
    private static BufferedImage coverScale(BufferedImage src, int w, int h) {
        double scale = Math.max((double) w / src.getWidth(), (double) h / src.getHeight());
        int sw = (int) Math.ceil(src.getWidth() * scale);
        int sh = (int) Math.ceil(src.getHeight() * scale);

        BufferedImage current = src;
        int cw = src.getWidth();
        int ch = src.getHeight();
        while (cw / 2 >= sw && ch / 2 >= sh) {     // progressive downscale keeps photos crisp
            cw /= 2;
            ch /= 2;
            current = draw(current, cw, ch);
        }
        BufferedImage scaled = draw(current, sw, sh);
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(scaled, (w - sw) / 2, (h - sh) / 2, null);
        g.dispose();
        return out;
    }

    private static BufferedImage draw(BufferedImage src, int w, int h) {
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return out;
    }

    // -------------------------------------------------------------- placeholders

    /** A flat illustration: a tinted table, a plate (or glass), and food shaped by category. */
    private static BufferedImage placeholder(Category category, String name, int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        UITheme.antialias(g);
        String n = name == null ? "" : name.toLowerCase();

        g.setColor(tableColor(category));
        g.fillRect(0, 0, w, h);
        // subtle woven-mat stripes
        g.setColor(new Color(255, 255, 255, 28));
        for (int x = -h; x < w; x += 14) {
            g.fillRect(x, 0, 6, h);
        }

        double cx = w / 2.0;
        double cy = h / 2.0 + 2;
        double r = Math.min(w, h) * 0.40;

        if (category == Category.DRINKS_DESSERTS) {
            drawGlass(g, cx, cy, r, n);
        } else if (category == Category.NOODLES_MAINS) {
            drawBowl(g, cx, cy, r, n);
        } else {
            drawPlate(g, cx, cy, r);
            switch (category) {
                case RICE_MEALS -> drawRiceMeal(g, cx, cy, r, n);
                case SILOG -> drawSilog(g, cx, cy, r, n);
                default -> drawMerienda(g, cx, cy, r, n);
            }
        }
        g.dispose();
        return img;
    }

    /** Every placeholder sits on the brand charcoal, so dishes without photos still look like one set. */
    private static Color tableColor(Category c) {
        return UITheme.PRIMARY;
    }

    private static void drawPlate(Graphics2D g, double cx, double cy, double r) {
        g.setColor(new Color(0, 0, 0, 50));
        g.fill(new Ellipse2D.Double(cx - r + 4, cy - r * 0.78 + 7, r * 2, r * 1.56));
        g.setColor(new Color(0xF7F7F2));
        g.fill(new Ellipse2D.Double(cx - r, cy - r * 0.78, r * 2, r * 1.56));
        g.setColor(new Color(0xE4E4DC));
        g.setStroke(new BasicStroke(2f));
        g.draw(new Ellipse2D.Double(cx - r * 0.8, cy - r * 0.62, r * 1.6, r * 1.24));
    }

    private static void drawRice(Graphics2D g, double x, double y, double rw, double rh, Color tint) {
        g.setColor(tint);
        g.fill(new Ellipse2D.Double(x - rw, y - rh, rw * 2, rh * 2));
        g.setColor(new Color(255, 255, 255, 170));
        for (int i = 0; i < 14; i++) {
            double a = i * 2.4;
            double px = x + Math.cos(a) * rw * 0.6 * ((i % 3) / 3.0 + 0.3);
            double py = y + Math.sin(a) * rh * 0.6 * ((i % 4) / 4.0 + 0.3);
            g.fill(new Ellipse2D.Double(px - 2, py - 1, 4, 2.4));
        }
    }

    private static void drawRiceMeal(Graphics2D g, double cx, double cy, double r, String n) {
        Color riceTint = n.contains("java") ? new Color(0xF0C15A) : n.contains("garlic") || n.contains("sinangag")
                ? new Color(0xF3E6C4) : new Color(0xFAF8F0);
        drawRice(g, cx - r * 0.35, cy, r * 0.42, r * 0.34, riceTint);
        Color meat = n.contains("inasal") ? new Color(0xD2762B) : n.contains("liempo") ? new Color(0xB5652A)
                : n.contains("tapa") ? new Color(0x6E2E1E) : new Color(0x5A2F1C);
        for (int i = 0; i < 3; i++) {
            double mx = cx + r * 0.22 + (i % 2) * r * 0.22;
            double my = cy - r * 0.25 + i * r * 0.22;
            g.setColor(meat);
            g.fill(new RoundRectangle2D.Double(mx - r * 0.2, my - r * 0.12, r * 0.42, r * 0.26, 12, 12));
            g.setColor(new Color(255, 255, 255, 40));
            g.fill(new RoundRectangle2D.Double(mx - r * 0.16, my - r * 0.09, r * 0.2, r * 0.06, 6, 6));
        }
        if (n.contains("atchara")) {
            g.setColor(new Color(0xF2A23A));
            g.fill(new Ellipse2D.Double(cx - r * 0.1, cy + r * 0.32, r * 0.3, r * 0.18));
        }
        if (n.contains("egg")) {
            drawEgg(g, cx + r * 0.05, cy + r * 0.36, r * 0.26);
        }
    }

    private static void drawSilog(Graphics2D g, double cx, double cy, double r, String n) {
        drawRice(g, cx - r * 0.38, cy - r * 0.1, r * 0.36, r * 0.3, new Color(0xF3E6C4));
        drawEgg(g, cx - r * 0.25, cy + r * 0.38, r * 0.3);
        if (n.contains("bang")) {   // milkfish: a long silver body
            Path2D fish = new Path2D.Double();
            fish.moveTo(cx + r * 0.05, cy);
            fish.quadTo(cx + r * 0.45, cy - r * 0.45, cx + r * 0.85, cy - r * 0.05);
            fish.lineTo(cx + r * 0.95, cy - r * 0.25);
            fish.lineTo(cx + r * 0.95, cy + r * 0.2);
            fish.lineTo(cx + r * 0.85, cy + r * 0.05);
            fish.quadTo(cx + r * 0.45, cy + r * 0.45, cx + r * 0.05, cy);
            g.setColor(new Color(0xC9A26A));
            g.fill(fish);
        } else {                    // longganisa: two plump sausages
            g.setColor(new Color(0xA7322A));
            g.fill(new RoundRectangle2D.Double(cx + r * 0.1, cy - r * 0.3, r * 0.65, r * 0.24, r * 0.24, r * 0.24));
            g.fill(new RoundRectangle2D.Double(cx + r * 0.15, cy + r * 0.02, r * 0.65, r * 0.24, r * 0.24, r * 0.24));
        }
    }

    private static void drawEgg(Graphics2D g, double x, double y, double s) {
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(x - s, y - s * 0.7, s * 2, s * 1.4));
        g.setColor(new Color(0xF5B811));
        g.fill(new Ellipse2D.Double(x - s * 0.38, y - s * 0.34, s * 0.76, s * 0.68));
    }

    private static void drawBowl(Graphics2D g, double cx, double cy, double r, String n) {
        g.setColor(new Color(0, 0, 0, 50));
        g.fill(new Ellipse2D.Double(cx - r + 4, cy - r * 0.7 + 8, r * 2, r * 1.5));
        g.setColor(new Color(0xF4F1EA));
        g.fill(new Ellipse2D.Double(cx - r, cy - r * 0.7, r * 2, r * 1.5));
        g.setColor(new Color(0x2E6E8E));
        g.setStroke(new BasicStroke(3f));
        g.draw(new Ellipse2D.Double(cx - r * 0.92, cy - r * 0.63, r * 1.84, r * 1.36));
        double ir = r * 0.78;
        if (n.contains("sinigang")) {
            g.setColor(new Color(0xD9C27A));          // tamarind broth
            g.fill(new Ellipse2D.Double(cx - ir, cy - ir * 0.68, ir * 2, ir * 1.36));
            g.setColor(new Color(0x3F8A3A));          // kangkong leaves
            for (int i = 0; i < 4; i++) {
                g.fill(new Ellipse2D.Double(cx - ir * 0.6 + i * ir * 0.3, cy - ir * 0.35 + (i % 2) * ir * 0.3, ir * 0.36, ir * 0.18));
            }
            g.setColor(new Color(0xC0392B));          // tomato
            g.fill(new Ellipse2D.Double(cx + ir * 0.25, cy + ir * 0.05, ir * 0.3, ir * 0.3));
            g.setColor(new Color(0xA0693F));          // pork
            g.fill(new RoundRectangle2D.Double(cx - ir * 0.5, cy + ir * 0.1, ir * 0.42, ir * 0.26, 8, 8));
        } else {
            g.setColor(new Color(0xF2C9A0));          // noodles
            g.fill(new Ellipse2D.Double(cx - ir, cy - ir * 0.68, ir * 2, ir * 1.36));
            g.setColor(new Color(0xE8862A));          // palabok sauce swirls
            g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 4; i++) {
                Path2D wave = new Path2D.Double();
                double y = cy - ir * 0.4 + i * ir * 0.25;
                wave.moveTo(cx - ir * 0.7, y);
                for (int k = 1; k <= 6; k++) {
                    wave.lineTo(cx - ir * 0.7 + k * ir * 0.24, y + ((k % 2 == 0) ? -5 : 5));
                }
                g.draw(wave);
            }
            g.setColor(Color.WHITE);                  // egg slices
            g.fill(new Ellipse2D.Double(cx - ir * 0.2, cy - ir * 0.15, ir * 0.3, ir * 0.3));
            g.setColor(new Color(0xF5B811));
            g.fill(new Ellipse2D.Double(cx - ir * 0.12, cy - ir * 0.07, ir * 0.14, ir * 0.14));
        }
    }

    private static void drawMerienda(Graphics2D g, double cx, double cy, double r, String n) {
        if (n.contains("tokwa")) {
            for (int i = 0; i < 6; i++) {
                double x = cx - r * 0.55 + (i % 3) * r * 0.38;
                double y = cy - r * 0.32 + (i / 3) * r * 0.34;
                g.setColor(new Color(0xE0A33F));
                g.fill(new RoundRectangle2D.Double(x, y, r * 0.3, r * 0.26, 6, 6));
            }
            g.setColor(new Color(0x7A4A2A));
            g.fill(new Ellipse2D.Double(cx + r * 0.35, cy + r * 0.25, r * 0.4, r * 0.22));
        } else {
            for (int i = 0; i < 4; i++) {
                double y = cy - r * 0.38 + i * r * 0.2;
                g.setColor(new Color(0xD8962E));
                g.fill(new RoundRectangle2D.Double(cx - r * 0.65, y, r * 1.1, r * 0.15, r * 0.15, r * 0.15));
                g.setColor(new Color(0xF2C15A));
                g.fill(new RoundRectangle2D.Double(cx - r * 0.6, y + 2, r * 1.0, r * 0.05, 4, 4));
            }
            g.setColor(new Color(0xC0392B));          // sweet chili dip
            g.fill(new Ellipse2D.Double(cx + r * 0.5, cy + r * 0.22, r * 0.32, r * 0.22));
        }
    }

    private static void drawGlass(Graphics2D g, double cx, double cy, double r, String n) {
        double gw = r * 0.9;
        double gh = r * 1.6;
        double top = cy - gh / 2;
        g.setColor(new Color(0, 0, 0, 45));
        g.fill(new Ellipse2D.Double(cx - gw * 0.7, top + gh - 6, gw * 1.4, 16));

        Path2D glass = new Path2D.Double();
        glass.moveTo(cx - gw / 2, top);
        glass.lineTo(cx + gw / 2, top);
        glass.lineTo(cx + gw * 0.4, top + gh);
        glass.lineTo(cx - gw * 0.4, top + gh);
        glass.closePath();

        g.setColor(new Color(255, 255, 255, 60));
        g.fill(glass);
        java.awt.Shape oldClip = g.getClip();
        g.clip(glass);
        if (n.contains("halo")) {
            Color[] layers = {new Color(0x7B4FA0), new Color(0xF3EDE0), new Color(0xE0518A), new Color(0xF2C230), new Color(0x8C5A2B)};
            double y = top + gh * 0.2;
            for (Color c : layers) {
                g.setColor(c);
                g.fill(new java.awt.geom.Rectangle2D.Double(cx - gw, y, gw * 2, gh * 0.17));
                y += gh * 0.16;
            }
        } else {
            Color drink = n.contains("calamansi") ? new Color(0xC9D94A) : new Color(0xB5651D);
            g.setColor(drink);
            g.fill(new java.awt.geom.Rectangle2D.Double(cx - gw, top + gh * 0.2, gw * 2, gh));
            g.setColor(new Color(255, 255, 255, 120));  // ice cubes
            g.fill(new RoundRectangle2D.Double(cx - gw * 0.3, top + gh * 0.28, gw * 0.26, gw * 0.24, 6, 6));
            g.fill(new RoundRectangle2D.Double(cx + gw * 0.02, top + gh * 0.4, gw * 0.26, gw * 0.24, 6, 6));
        }
        g.setClip(oldClip);
        g.setColor(new Color(255, 255, 255, 200));
        g.setStroke(new BasicStroke(2.5f));
        g.draw(glass);
        // straw or garnish
        if (n.contains("halo")) {
            g.setColor(new Color(0x7B4FA0));
            g.fill(new Ellipse2D.Double(cx - gw * 0.35, top - gw * 0.3, gw * 0.7, gw * 0.45));   // ube scoop
        } else {
            g.setColor(new Color(0xF2C230));
            g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine((int) (cx + gw * 0.1), (int) (top + gh * 0.3), (int) (cx + gw * 0.35), (int) (top - gh * 0.12));
            if (n.contains("calamansi")) {
                g.setColor(new Color(0x6FA82E));
                g.fill(new Ellipse2D.Double(cx - gw * 0.62, top - gw * 0.12, gw * 0.3, gw * 0.3));
            }
        }
        g.setComposite(AlphaComposite.SrcOver);
    }
}
