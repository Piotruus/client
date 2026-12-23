package pl.flare.core;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import pl.flare.core.Module.Category;

/** Wbudowane moduły Flare Client. */
public final class Modules {
    private Modules() {}

    public static List<Module> all() {
        return new ArrayList<>(List.of(
            new Fps(), new Cps(), new Ping(), new Coords(), new Direction(), new Clock(), new Memory(), new Speed(),
            new Keystrokes(), new ArmorStatus(), new PotionEffects(),
            new ToggleSprint(), new ToggleSneak(), new Zoom(), new NoBob(),
            new OwnNametag(), new FlareLogo()));
    }

    static final String[] DIRS = {"PD", "PD-ZA", "ZA", "PN-ZA", "PN", "PN-WS", "WS", "PD-WS"};

    /** Minecraft: yaw 0 = południe, 90 = zachód, 180 = północ, -90 = wschód. */
    public static String direction(float yaw) {
        double y = ((yaw % 360) + 360) % 360;
        return DIRS[(int) Math.round(y / 45.0) % 8];
    }

    public static String mmss(int seconds) { return String.format("%d:%02d", seconds / 60, seconds % 60); }
    static String roman(int n) { String[] r = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"}; return n >= 1 && n <= 10 ? r[n] : String.valueOf(n); }

    // ---------------- HUD ----------------
    static final class Fps extends Module {
        Fps() { super("fps", "FPS", "Licznik klatek na sekundę.", "FPS", Category.HUD, true); }
        @Override public List<String> lines(GameInfo g) { return List.of(g.fps() + " FPS"); }
    }

    static final class Cps extends Module {
        Cps() { super("cps", "CPS", "Kliknięcia na sekundę.", "CPS", Category.HUD, true); add(Setting.bool("right", "Pokaż prawy przycisk", true)); }
        @Override public List<String> lines(GameInfo g) { return List.of("CPS: " + g.cpsLeft() + (setting("right").on() ? " | " + g.cpsRight() : "")); }
    }

    static final class Ping extends Module {
        Ping() { super("ping", "Ping", "Opóźnienie do serwera.", "MS", Category.HUD, true); }
        @Override public List<String> lines(GameInfo g) { return List.of(g.pingMs() + " ms"); }
    }

    static final class Coords extends Module {
        Coords() {
            super("coords", "Koordynaty", "Twoja pozycja X, Y, Z.", "XYZ", Category.HUD, true);
            add(Setting.cycle("layout", "Układ", 0, "Jedna linia", "Trzy linie"));
            add(Setting.cycle("dec", "Miejsca po przecinku", 0, "0", "1"));
        }
        @Override public List<String> lines(GameInfo g) {
            boolean d1 = setting("dec").get() == 1;
            String x = f(g.x(), d1), y = f(g.y(), d1), z = f(g.z(), d1);
            return setting("layout").get() == 0 ? List.of("XYZ: " + x + " / " + y + " / " + z) : List.of("X: " + x, "Y: " + y, "Z: " + z);
        }
        private static String f(double v, boolean one) { return one ? String.format(Locale.ROOT, "%.1f", v) : String.valueOf((long) Math.floor(v)); }
    }

    static final class Direction extends Module {
        Direction() { super("dir", "Kierunek", "Strona świata, w którą patrzysz.", "N", Category.HUD, false); }
        @Override public List<String> lines(GameInfo g) { return List.of("Kierunek: " + direction(g.yaw())); }
    }

    static final class Clock extends Module {
        Clock() { super("clock", "Zegar", "Aktualna godzina.", "ZEG", Category.HUD, false); add(Setting.bool("sec", "Pokaż sekundy", false)); }
        @Override public List<String> lines(GameInfo g) {
            DateTimeFormatter f = DateTimeFormatter.ofPattern(setting("sec").on() ? "HH:mm:ss" : "HH:mm");
            return List.of(f.format(Instant.ofEpochMilli(g.nowMs()).atZone(ZoneId.systemDefault())));
        }
    }

    static final class Memory extends Module {
        Memory() { super("mem", "Pamięć", "Zużycie pamięci RAM przez grę.", "RAM", Category.HUD, false); }
        @Override public List<String> lines(GameInfo g) { return List.of("RAM: " + g.usedMemMb() + "/" + g.maxMemMb() + " MB"); }
    }

    static final class Speed extends Module {
        Speed() { super("speed", "Prędkość", "Twoja prędkość w blokach na sekundę.", "m/s", Category.HUD, false); }
        @Override public List<String> lines(GameInfo g) { return List.of(String.format(Locale.ROOT, "%.1f bl/s", g.speedBlocksPerSecond())); }
    }

    static final class Keystrokes extends Module {
        static final int B = 20, GAP = 2;
        Keystrokes() { super("keys", "Klawisze", "Pokazuje wciśnięte klawisze WASD, myszkę i spację.", "KLW", Category.HUD, true); }
        @Override public int[] measure(Hud h, GameInfo g) { return new int[]{3 * B + 2 * GAP, 3 * B + 2 * GAP + 12 + GAP}; }
        @Override public void draw(Hud h, GameInfo g, int x, int y, int w, int hh) {
            box(h, g, Key.W, "W", x + B + GAP, y, B, B);
            box(h, g, Key.A, "A", x, y + B + GAP, B, B); box(h, g, Key.S, "S", x + B + GAP, y + B + GAP, B, B); box(h, g, Key.D, "D", x + 2 * (B + GAP), y + B + GAP, B, B);
            int half = (3 * B + 2 * GAP - GAP) / 2;
            box(h, g, Key.LMB, "LPM", x, y + 2 * (B + GAP), half, B); box(h, g, Key.RMB, "PPM", x + half + GAP, y + 2 * (B + GAP), half, B);
            box(h, g, Key.SPACE, "—", x, y + 3 * (B + GAP), 3 * B + 2 * GAP, 12);
        }
        private void box(Hud h, GameInfo g, Key k, String label, int x, int y, int w, int hh) {
            boolean down = g.key(k);
            if (setting("bg").on()) h.rect(x, y, x + w, y + hh, down ? 0xC0FFB347 : 0x90000000);
            int tw = h.textWidth(label);
            h.text(label, x + (w - tw) / 2, y + (hh - h.lineHeight()) / 2 + 1, down ? 0xFF1A0D05 : color(), false);
        }
    }

    static final class ArmorStatus extends Module {
        ArmorStatus() { super("armor", "Pancerz", "Wytrzymałość założonego pancerza.", "ARM", Category.HUD, true); add(Setting.cycle("fmt", "Format", 0, "Liczba", "Procent")); }
        private String text(GameInfo.ArmorPiece p) { return setting("fmt").get() == 0 ? String.valueOf(p.durability()) : (p.max() <= 0 ? 100 : Math.round(100f * p.durability() / p.max())) + "%"; }
        @Override public int[] measure(Hud h, GameInfo g) {
            int rows = 0, tw = 0;
            for (int s = 0; s < 4; s++) { GameInfo.ArmorPiece p = g.armor(s); if (p != null) { rows++; tw = Math.max(tw, h.textWidth(text(p))); } }
            return rows == 0 ? new int[]{0, 0} : new int[]{16 + 4 + tw + PAD * 2, rows * 18};
        }
        @Override public void draw(Hud h, GameInfo g, int x, int y, int w, int hh) {
            int row = 0;
            for (int s = 0; s < 4; s++) {
                GameInfo.ArmorPiece p = g.armor(s); if (p == null) continue;
                if (setting("bg").on()) h.rect(x, y + row * 18, x + w, y + row * 18 + 17, 0x90000000);
                h.armorIcon(s, x + 1, y + row * 18 + 1);
                h.text(text(p), x + 21, y + row * 18 + (18 - h.lineHeight()) / 2, color(), setting("shadow").on());
                row++;
            }
        }
    }

    static final class PotionEffects extends Module {
        PotionEffects() { super("effects", "Efekty", "Aktywne efekty mikstur i czas do końca.", "EFF", Category.HUD, true); }
        @Override public List<String> lines(GameInfo g) {
            List<String> out = new ArrayList<>();
            for (GameInfo.Effect e : g.effects()) out.add(e.name() + " " + roman(e.level()) + "  " + (e.secondsLeft() < 0 ? "∞" : mmss(e.secondsLeft())));
            return out;
        }
    }

    // ---------------- mechanika ----------------
    static final class ToggleSprint extends Module {
        private boolean toggled, last;
        ToggleSprint() { super("sprint", "Przełącz sprint", "Jedno naciśnięcie włącza sprint, kolejne wyłącza.", "SPR", Category.MECHANIKA, false); add(Setting.cycle("mode", "Tryb", 0, "Przełącz", "Zawsze sprintuj")); }
        @Override public void tick(GameInfo g, Controls c) {
            boolean phys = c.physical(Key.SPRINT);
            if (phys && !last) toggled = !toggled;
            last = phys;
            boolean always = setting("mode").get() == 1 && g.key(Key.W);
            c.setKey(Key.SPRINT, toggled || phys || always);
        }
        @Override public void onDisable(Controls c) { toggled = false; last = false; c.setKey(Key.SPRINT, false); }
    }

    static final class ToggleSneak extends Module {
        private boolean toggled, last;
        ToggleSneak() { super("sneak", "Przełącz skradanie", "Jedno naciśnięcie włącza skradanie, kolejne wyłącza.", "SKR", Category.MECHANIKA, false); }
        @Override public void tick(GameInfo g, Controls c) {
            boolean phys = c.physical(Key.SNEAK);
            if (phys && !last) toggled = !toggled;
            last = phys;
            c.setKey(Key.SNEAK, toggled || phys);
        }
        @Override public void onDisable(Controls c) { toggled = false; last = false; c.setKey(Key.SNEAK, false); }
    }

    static final class Zoom extends Module {
        Zoom() { super("zoom", "Przybliżenie", "Przytrzymaj C, aby przybliżyć obraz.", "ZOM", Category.MECHANIKA, true); add(Setting.range("fov", "Pole widzenia przy zoomie", 30, 30, 70, 5, "°")); }
        @Override public void tick(GameInfo g, Controls c) { c.setFov(c.physical(Key.ZOOM) ? setting("fov").get() : 0); }
        @Override public void onDisable(Controls c) { c.setFov(0); }
    }

    static final class NoBob extends Module {
        NoBob() { super("nobob", "Bez kołysania kamery", "Wyłącza kołysanie widoku podczas chodzenia.", "BOB", Category.MECHANIKA, false); }
        @Override public void tick(GameInfo g, Controls c) { c.setBobbing(false); }
        @Override public void onDisable(Controls c) { c.setBobbing(true); }
    }

    // ---------------- serwer ----------------
    static final class OwnNametag extends Module {
        OwnNametag() { super("ownname", "Własny nametag (F5)", "W widoku z trzeciej osoby pokazuje Twój nick i rangę, tak jak widzą Cię inni.", "NICK", Category.SERWER, true); }
    }

    static final class FlareLogo extends Module {
        FlareLogo() {
            super("logo", "Logo Flare w nametagu", "Małe logo Flare po lewej stronie nicku graczy korzystających z launchera.", "LOGO", Category.SERWER, true);
            add(Setting.bool("self", "Pokaż przy moim nicku", true));
            add(Setting.bool("others", "Pokaż u innych użytkowników Flare", true));
        }
    }
}
