package pl.flare.core;

import java.util.ArrayList;
import java.util.List;

/** Bazowy moduł. HUD-owe rysują blok tekstu (lub własny), mechaniczne działają w tick(). */
public abstract class Module {
    public enum Category {
        HUD("HUD"), MECHANIKA("MECHANIKA"), SERWER("SERWER");
        public final String label;
        Category(String label) { this.label = label; }
    }

    public static final String[] POSITIONS = {"Lewy górny", "Prawy górny", "Lewy dolny", "Prawy dolny"};
    public static final String[] COLOR_NAMES = {"Biały", "Pomarańczowy", "Zielony", "Niebieski", "Czerwony", "Fioletowy"};
    public static final int[] COLORS = {0xFFFFFFFF, 0xFFFF8A3C, 0xFF5FF0A0, 0xFF6FB7FF, 0xFFFF6B6B, 0xFFC38BFF};
    static final int PAD = 3;

    public final String id, name, desc, icon;
    public final Category category;
    public final List<Setting> settings = new ArrayList<>();
    private boolean enabled;

    protected Module(String id, String name, String desc, String icon, Category category, boolean enabled) {
        this.id = id; this.name = name; this.desc = desc; this.icon = icon; this.category = category; this.enabled = enabled;
        if (category == Category.HUD) {
            add(Setting.cycle("pos", "Pozycja", 0, POSITIONS));
            add(Setting.bool("bg", "Tło", true));
            add(Setting.bool("shadow", "Cień tekstu", true));
            add(Setting.cycle("color", "Kolor", 0, COLOR_NAMES));
        }
    }

    public boolean enabled() { return enabled; }
    public void setEnabled(boolean e) { enabled = e; }
    public boolean isHud() { return category == Category.HUD; }

    protected final Setting add(Setting s) { settings.add(s); return s; }

    public Setting setting(String sid) {
        for (Setting s : settings) if (s.id.equals(sid)) return s;
        throw new IllegalArgumentException("brak ustawienia " + sid + " w " + id);
    }

    public int anchor() { return setting("pos").get(); }
    protected int color() { return COLORS[setting("color").get()]; }

    // ---- HUD ----
    public List<String> lines(GameInfo g) { return List.of(); }

    /** Rozmiar bloku {szerokość, wysokość}; {0,0} = nic do pokazania. */
    public int[] measure(Hud h, GameInfo g) {
        List<String> ls = lines(g);
        if (ls.isEmpty()) return new int[]{0, 0};
        int w = 0;
        for (String l : ls) w = Math.max(w, h.textWidth(l));
        return new int[]{w + PAD * 2, ls.size() * (h.lineHeight() + 1) + PAD * 2 - 1};
    }

    public void draw(Hud h, GameInfo g, int x, int y, int w, int hh) {
        if (setting("bg").on()) h.rect(x, y, x + w, y + hh, 0x90000000);
        int ty = y + PAD;
        for (String l : lines(g)) { h.text(l, x + PAD, ty, color(), setting("shadow").on()); ty += h.lineHeight() + 1; }
    }

    // ---- mechanika ----
    public void tick(GameInfo g, Controls c) {}
    public void onDisable(Controls c) {}
}
