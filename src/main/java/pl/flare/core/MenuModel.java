package pl.flare.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Menu Flare Client (Prawy Shift): zakładki kategorii, wyszukiwarka, karty modułów z przyciskami OPCJE i WŁĄCZONY/WYŁĄCZONY,
 * widok opcji modułu. Cała logika układu i kliknięć jest tutaj (bez Minecrafta) – adapter tylko przekazuje zdarzenia.
 */
public final class MenuModel {
    public enum View { GRID, OPTIONS }

    public record Hit(int x1, int y1, int x2, int y2, String label, Runnable left, Runnable right) {}

    public static final int BG = 0xB8090610, CARD = 0xFF1B1430, CARD2 = 0xFF251C3F, LINE = 0xFF2A2145, ACCENT = 0xFFFF5A3C, AMBER = 0xFFFFB347,
        MUTE = 0xFFA498C6, TEXT = 0xFFF6F0FF, ON = 0xFF1F9D5C, OFF = 0xFFA31F45;
    public static final int KEY_ESC = 256, KEY_BACKSPACE = 259;

    private static final String[] TAB_LABELS = {"WSZYSTKIE", "HUD", "MECHANIKA", "SERWER"};
    private static final Module.Category[] TAB_CATS = {null, Module.Category.HUD, Module.Category.MECHANIKA, Module.Category.SERWER};

    private final ModuleManager mm;
    private final Runnable onChange;
    private final List<Hit> hits = new ArrayList<>();
    private Module.Category filter;
    private String search = "";
    private boolean searchFocus;
    private int scroll, maxScroll;
    private View view = View.GRID;
    private Module opened;
    public boolean closeRequested;

    public MenuModel(ModuleManager mm, Runnable onChange) { this.mm = mm; this.onChange = onChange; }

    // ---- stan (dla adaptera i testów) ----
    public View view() { return view; }
    public String search() { return search; }
    public Module.Category filter() { return filter; }
    public boolean searchFocused() { return searchFocus; }
    public int scroll() { return scroll; }
    public List<Hit> hits() { return Collections.unmodifiableList(hits); }

    private void changed() { if (onChange != null) onChange.run(); }
    private static boolean in(int mx, int my, int x1, int y1, int x2, int y2) { return mx >= x1 && mx < x2 && my >= y1 && my < y2; }

    private static String fit(Hud h, String s, int maxW) {
        if (h.textWidth(s) <= maxW) return s;
        String t = s;
        while (t.length() > 1 && h.textWidth(t + "...") > maxW) t = t.substring(0, t.length() - 1);
        return t + "...";
    }

    private void addHit(int x1, int y1, int x2, int y2, int clipTop, int clipBottom, String label, Runnable left, Runnable right) {
        int a = Math.max(y1, clipTop), b = Math.min(y2, clipBottom);
        if (b > a) hits.add(new Hit(x1, a, x2, b, label, left, right));
    }

    private void button(Hud h, int mx, int my, int x1, int y1, int x2, int y2, int fill, String text, int color) {
        boolean hov = in(mx, my, x1, y1, x2, y2);
        h.rect(x1, y1, x2, y2, fill);
        if (hov) h.outline(x1, y1, x2, y2, AMBER);
        h.text(text, x1 + (x2 - x1 - h.textWidth(text)) / 2, y1 + (y2 - y1 - h.lineHeight()) / 2 + 1, color, false);
    }

    private void openModule(Module m) { opened = m; view = View.OPTIONS; searchFocus = false; }
    private void back() { opened = null; view = View.GRID; }

    // ---- rysowanie ----
    public void render(Hud h, int mx, int my) {
        hits.clear();
        int W = h.width(), H = h.height(), px = Math.max(10, Math.min(28, W / 20)), x0 = px, x1 = W - px;
        h.rect(0, 0, W, H, BG);
        h.text("FLARE CLIENT", x0, 10, AMBER, true);
        h.text("Prawy Shift – menu", x0 + h.textWidth("FLARE CLIENT") + 8, 10, MUTE, false);
        h.text("Flare Client  •  C – przybliżenie  •  Esc – zamknij", x0, H - 12, MUTE, false);
        if (view == View.OPTIONS && opened != null) renderOptions(h, mx, my, x0, x1);
        else renderGrid(h, mx, my, W, H, x0, x1);
    }

    private void renderGrid(Hud h, int mx, int my, int W, int H, int x0, int x1) {
        // zakładki
        int tx = x0;
        for (int i = 0; i < TAB_LABELS.length; i++) {
            Module.Category c = TAB_CATS[i];
            int tw = h.textWidth(TAB_LABELS[i]) + 14;
            boolean sel = c == filter;
            button(h, mx, my, tx, 26, tx + tw, 42, sel ? ACCENT : CARD, TAB_LABELS[i], sel ? 0xFF2A0D05 : MUTE);
            addHit(tx, 26, tx + tw, 42, 0, H, "tab:" + TAB_LABELS[i], () -> { filter = c; scroll = 0; }, null);
            tx += tw + 4;
        }
        // wyszukiwarka
        int sw = Math.min(150, Math.max(70, x1 - tx - 8)), sx = x1 - sw;
        h.rect(sx, 26, x1, 42, CARD);
        h.outline(sx, 26, x1, 42, searchFocus ? AMBER : LINE);
        String shown = search.isEmpty() && !searchFocus ? "Szukaj..." : search + (searchFocus ? "_" : "");
        h.text(fit(h, shown, sw - 8), sx + 4, 30, search.isEmpty() && !searchFocus ? MUTE : TEXT, false);
        addHit(sx, 26, x1, 42, 0, H, "search", () -> searchFocus = true, null);

        // siatka
        int top = 50, bottom = H - 18, gap = 8, cols = W >= 560 ? 3 : W >= 380 ? 2 : 1;
        int cw = (x1 - x0 - gap * (cols - 1)) / cols, ch = 60;
        List<Module> list = mm.visible(filter, search);
        int rows = (list.size() + cols - 1) / cols;
        maxScroll = Math.max(0, rows * (ch + gap) - (bottom - top));
        scroll = Math.max(0, Math.min(maxScroll, scroll));
        if (list.isEmpty()) h.text("Brak modułów pasujących do wyszukiwania.", x0, top + 6, MUTE, false);
        h.clip(x0 - 2, top, x1 + 2, bottom);
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int cx = x0 + (i % cols) * (cw + gap), cy = top + (i / cols) * (ch + gap) - scroll;
            if (cy + ch < top || cy > bottom) continue;
            boolean hov = in(mx, my, cx, Math.max(cy, top), cx + cw, Math.min(cy + ch, bottom));
            h.rect(cx, cy, cx + cw, cy + ch, CARD);
            h.outline(cx, cy, cx + cw, cy + ch, hov ? ACCENT : LINE);
            h.rect(cx + 8, cy + 8, cx + 36, cy + 36, 0xFF3A1A4F);
            String ic = fit(h, m.icon, 26);
            h.text(ic, cx + 8 + (28 - h.textWidth(ic)) / 2, cy + 8 + (28 - h.lineHeight()) / 2 + 1, AMBER, false);
            h.text(fit(h, m.name, cw - 52), cx + 44, cy + 9, TEXT, true);
            h.text(fit(h, m.desc, cw - 52), cx + 44, cy + 22, MUTE, false);
            int by1 = cy + 40, by2 = cy + ch - 6, bw = cw - 16, ow = bw * 45 / 100;
            button(h, mx, my, cx + 8, by1, cx + 8 + ow, by2, CARD2, "OPCJE", TEXT);
            addHit(cx + 8, by1, cx + 8 + ow, by2, top, bottom, "options:" + m.id, () -> openModule(m), null);
            button(h, mx, my, cx + 8 + ow + 4, by1, cx + 8 + bw, by2, m.enabled() ? ON : OFF, m.enabled() ? "WŁĄCZONY" : "WYŁĄCZONY", 0xFFFFFFFF);
            addHit(cx + 8 + ow + 4, by1, cx + 8 + bw, by2, top, bottom, "toggle:" + m.id, () -> { m.setEnabled(!m.enabled()); changed(); }, null);
        }
        h.unclip();
        if (maxScroll > 0) {
            int trackH = bottom - top, thumbH = Math.max(16, trackH * trackH / (trackH + maxScroll));
            int ty = top + (trackH - thumbH) * scroll / maxScroll;
            h.rect(x1 + 3, ty, x1 + 6, ty + thumbH, 0xFF6A5A9A);
        }
    }

    private void renderOptions(Hud h, int mx, int my, int x0, int x1) {
        Module m = opened;
        int H = h.height();
        button(h, mx, my, x0, 26, x0 + 70, 42, CARD, "< Wróć", TEXT);
        addHit(x0, 26, x0 + 70, 42, 0, H, "back", this::back, null);
        h.text(m.name, x0 + 80, 30, AMBER, true);
        button(h, mx, my, x1 - 110, 26, x1, 42, m.enabled() ? ON : OFF, m.enabled() ? "WŁĄCZONY" : "WYŁĄCZONY", 0xFFFFFFFF);
        addHit(x1 - 110, 26, x1, 42, 0, H, "toggle:" + m.id, () -> { m.setEnabled(!m.enabled()); changed(); }, null);
        h.text(fit(h, m.desc, x1 - x0), x0, 50, MUTE, false);
        if (m.settings.isEmpty()) h.text("Ten moduł nie ma dodatkowych opcji.", x0, 74, MUTE, false);
        int y = 70;
        for (Setting s : m.settings) {
            h.rect(x0, y, x1, y + 20, CARD);
            h.text(s.label, x0 + 8, y + 6, TEXT, false);
            int bx1 = x1 - 148, bx2 = x1 - 8;
            int col = s.kind == Setting.Kind.BOOL ? (s.on() ? ON : OFF) : CARD2;
            button(h, mx, my, bx1, y + 2, bx2, y + 18, col, fit(h, s.display(), bx2 - bx1 - 6), 0xFFFFFFFF);
            addHit(bx1, y + 2, bx2, y + 18, 0, H, "setting:" + s.id, () -> { s.next(false); changed(); }, () -> { s.next(true); changed(); });
            y += 24;
        }
        h.text("Klik – następna wartość, prawy klik – poprzednia", x0, Math.min(H - 26, y + 6), MUTE, false);
    }

    // ---- zdarzenia (button: 0 = lewy, 1 = prawy) ----
    public boolean click(int mx, int my, int button) {
        boolean wasFocus = searchFocus;
        searchFocus = false;
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit t = hits.get(i);
            if (!in(mx, my, t.x1(), t.y1(), t.x2(), t.y2())) continue;
            Runnable r = button == 1 ? t.right() : t.left();
            if (button == 0 || button == 1) { if (r != null) r.run(); else searchFocus = wasFocus && t.label().equals("search"); }
            return true;
        }
        return false;
    }

    public void scroll(double amount) {
        if (view == View.GRID) scroll = Math.max(0, Math.min(maxScroll, scroll - (int) Math.round(amount * 20)));
    }

    public boolean charTyped(char c) {
        if (view != View.GRID || !searchFocus || c < 32 || c == 127 || search.length() >= 24) return false;
        search += c; scroll = 0;
        return true;
    }

    public boolean key(int code) {
        if (code == KEY_ESC) {
            if (searchFocus) searchFocus = false;
            else if (view == View.OPTIONS) back();
            else closeRequested = true;
            return true;
        }
        if (code == KEY_BACKSPACE && searchFocus) { if (!search.isEmpty()) search = search.substring(0, search.length() - 1); scroll = 0; return true; }
        return false;
    }
}
