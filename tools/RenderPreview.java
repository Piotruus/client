import java.awt.*;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import javax.imageio.ImageIO;

import pl.flare.core.*;
import pl.flare.core.Module;

/** Rysuje PRAWDZIWY kod menu i HUD z moda do PNG (czcionka i tło są przybliżone – to nie jest zrzut z gry). */
public final class RenderPreview {
    static final int SCALE = 2;

    static final class AwtHud implements Hud {
        final Graphics2D g; final int w, h; final FontMetrics fm; final Font font;
        AwtHud(Graphics2D g, int w, int h) {
            this.g = g; this.w = w; this.h = h; font = new Font("DejaVu Sans", Font.BOLD, 8 * SCALE); g.setFont(font); fm = g.getFontMetrics();
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        }
        public int width() { return w; } public int height() { return h; }
        public int textWidth(String s) { return (int) Math.ceil(fm.stringWidth(s) / (double) SCALE); }
        public int lineHeight() { return 9; }
        public void text(String s, int x, int y, int argb, boolean shadow) {
            int by = y * SCALE + fm.getAscent() - 1;
            if (shadow) { g.setColor(new Color((argb & 0xFCFCFC) >> 2, false)); g.drawString(s, x * SCALE + SCALE, by + SCALE); }
            g.setColor(new Color(argb, true)); g.drawString(s, x * SCALE, by);
        }
        public void rect(int x1, int y1, int x2, int y2, int argb) { g.setColor(new Color(argb, true)); g.fillRect(x1 * SCALE, y1 * SCALE, (x2 - x1) * SCALE, (y2 - y1) * SCALE); }
        public void outline(int x1, int y1, int x2, int y2, int argb) { g.setColor(new Color(argb, true)); g.setStroke(new BasicStroke(SCALE)); g.drawRect(x1 * SCALE, y1 * SCALE, (x2 - x1) * SCALE - 1, (y2 - y1) * SCALE - 1); }
        public void armorIcon(int slot, int x, int y) {
            Color[] c = {new Color(0x5BD1D7), new Color(0x4BB3C6), new Color(0x3C97B5), new Color(0x6FE0E6)};
            g.setColor(c[slot]); g.fillRect(x * SCALE + 2 * SCALE, y * SCALE + 2 * SCALE, 12 * SCALE, 12 * SCALE);
            g.setColor(new Color(255, 255, 255, 90)); g.fillRect(x * SCALE + 2 * SCALE, y * SCALE + 2 * SCALE, 12 * SCALE, 3 * SCALE);
        }
        public void clip(int x1, int y1, int x2, int y2) { g.setClip(x1 * SCALE, y1 * SCALE, (x2 - x1) * SCALE, (y2 - y1) * SCALE); }
        public void unclip() { g.setClip(null); }
    }

    static final class Info implements GameInfo {
        final java.util.Set<Key> down = new java.util.HashSet<>();
        public boolean inWorld() { return true; } public int fps() { return 312; } public int pingMs() { return 18; }
        public double x() { return 128.4; } public double y() { return 71; } public double z() { return -342.7; } public float yaw() { return 135; }
        public double speedBlocksPerSecond() { return 5.6; } public long nowMs() { return System.currentTimeMillis(); } public long usedMemMb() { return 1812; } public long maxMemMb() { return 6144; }
        public boolean key(Key k) { return down.contains(k); } public int cpsLeft() { return 9; } public int cpsRight() { return 0; }
        public List<Effect> effects() { return List.of(new Effect("Szybkość", 2, 143), new Effect("Siła", 1, 38)); }
        public ArmorPiece armor(int s) { return new ArmorPiece(new int[]{310, 512, 380, 290}[s], 363); }
    }

    static void scene(Graphics2D g, int W, int H, boolean hotbar) {
        g.setPaint(new GradientPaint(0, 0, new Color(0x6FA8FF), 0, H * SCALE * 0.55f, new Color(0xBFDCFF))); g.fillRect(0, 0, W * SCALE, H * SCALE);
        int gy = (int) (H * 0.55) * SCALE; java.util.Random r = new java.util.Random(4);
        for (int x = 0; x < W * SCALE; x += 24) for (int y = gy; y < H * SCALE; y += 24) { int v = r.nextInt(20) - 10; g.setColor(new Color(60 + v, 140 + v, 55 + v)); g.fillRect(x, y, 24, 24); }
        g.setColor(new Color(0, 0, 0, 40)); for (int y = gy; y < H * SCALE; y += 24) g.drawLine(0, y, W * SCALE, y);
        g.setColor(new Color(40, 90, 45)); for (int i = 0; i < 6; i++) { int x = 80 + i * 150 * SCALE / 2; g.fillRect(x, gy - 90 - i % 3 * 20, 34, 90 + i % 3 * 20); g.setColor(new Color(30, 110, 40)); g.fillRect(x - 40, gy - 150 - i % 3 * 20, 114, 70); g.setColor(new Color(40, 90, 45)); }
        if (hotbar) {
            int bw = 182 * SCALE, bx = W * SCALE / 2 - bw / 2, by = H * SCALE - 22 * SCALE - 2 * SCALE;
            g.setColor(new Color(0, 0, 0, 150)); g.fillRect(bx, by, bw, 22 * SCALE); g.setColor(new Color(200, 200, 200, 200)); g.setStroke(new BasicStroke(SCALE)); g.drawRect(bx, by, bw - 1, 22 * SCALE - 1);
            for (int i = 1; i < 9; i++) g.drawLine(bx + i * 20 * SCALE, by, bx + i * 20 * SCALE, by + 22 * SCALE);
            g.setColor(Color.WHITE); g.drawRect(bx - SCALE, by - SCALE, 24 * SCALE, 24 * SCALE);
            g.setColor(Color.WHITE); g.fillRect(W * SCALE / 2 - 1, H * SCALE / 2 - 9 * SCALE / 2, 2, 9 * SCALE); g.fillRect(W * SCALE / 2 - 9 * SCALE / 2, H * SCALE / 2 - 1, 9 * SCALE, 2);
        }
    }

    static void layout(MenuModel menu, int W, int H) {
        BufferedImage tmp = new BufferedImage(W * SCALE, H * SCALE, BufferedImage.TYPE_INT_ARGB); Graphics2D g = tmp.createGraphics(); menu.render(new AwtHud(g, W, H), 0, 0); g.dispose();
    }
    static MenuModel.Hit find(MenuModel menu, String label) { return menu.hits().stream().filter(x -> x.label().equals(label)).findFirst().orElseThrow(); }
    static void frame(MenuModel menu, String dir, String name, int W, int H, int mx, int my) throws Exception {
        layout(menu, W, H); // aktualizuje trafienia po ewentualnej zmianie widoku
        BufferedImage im = new BufferedImage(W * SCALE, H * SCALE, BufferedImage.TYPE_INT_ARGB); Graphics2D g = im.createGraphics();
        scene(g, W, H, true); menu.render(new AwtHud(g, W, H), mx, my); g.dispose(); save(im, dir, name);
    }

    static void save(BufferedImage im, String dir, String name) throws Exception { ImageIO.write(im, "png", new File(dir, name)); System.out.println("zapisano " + name); }

    public static void main(String[] a) throws Exception {
        System.setProperty("java.awt.headless", "true");
        String out = a[0]; int W = 854, H = 480;
        ModuleManager mm = new ModuleManager(); Info info = new Info();

        // 1) HUD w grze
        BufferedImage im = new BufferedImage(W * SCALE, H * SCALE, BufferedImage.TYPE_INT_ARGB); Graphics2D g = im.createGraphics(); scene(g, W, H, true);
        for (Module m : mm.all()) if (m.isHud()) m.setEnabled(false);
        for (String id : new String[]{"fps", "cps", "ping", "coords", "keys", "armor", "effects", "dir"}) mm.get(id).setEnabled(true);
        mm.get("cps").setting("pos").set(0); mm.get("ping").setting("pos").set(0); mm.get("keys").setting("pos").set(2); mm.get("armor").setting("pos").set(1); mm.get("effects").setting("pos").set(1); mm.get("coords").setting("pos").set(0);
        info.down.add(Key.W); info.down.add(Key.LMB);
        HudRenderer.render(mm, new AwtHud(g, W, H), info); g.dispose(); save(im, out, "mod-hud.png");

        // każda klatka zaczyna od świeżej sceny (tak jak w grze); układ trafień liczymy na osobnej, wyrzucanej klatce
        mm = new ModuleManager(); MenuModel menu = new MenuModel(mm, null);
        layout(menu, W, H);
        MenuModel.Hit hov = find(menu, "toggle:cps");
        frame(menu, out, "mod-menu.png", W, H, (hov.x1() + hov.x2()) / 2, (hov.y1() + hov.y2()) / 2);

        MenuModel.Hit tab = find(menu, "tab:SERWER"); menu.click(tab.x1() + 2, tab.y1() + 2, 0);
        frame(menu, out, "mod-menu-serwer.png", W, H, 0, 0);

        menu = new MenuModel(mm, null); layout(menu, W, H);
        MenuModel.Hit opt = find(menu, "options:coords"); menu.click(opt.x1() + 2, opt.y1() + 2, 0);
        frame(menu, out, "mod-menu-opcje.png", W, H, 0, 0);
    }
}
