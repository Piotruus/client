package pl.flare.core;

import java.util.ArrayList;
import java.util.List;

/** Układ bloków HUD w czterech rogach ekranu (układane jeden pod drugim) i rysowanie. */
public final class HudRenderer {
    public static final int MARGIN = 4, GAP = 3;

    public record Placed(Module module, int x, int y, int w, int h) {}

    private HudRenderer() {}

    public static List<Placed> layout(ModuleManager mm, Hud hud, GameInfo g) {
        int[] topL = {MARGIN}, topR = {MARGIN}, botL = {hud.height() - MARGIN}, botR = {hud.height() - MARGIN};
        List<Placed> out = new ArrayList<>();
        for (Module m : mm.all()) {
            if (!m.isHud() || !m.enabled()) continue;
            int[] sz = m.measure(hud, g);
            if (sz[0] <= 0 || sz[1] <= 0) continue;
            int pos = m.anchor(), w = sz[0], h = sz[1];
            int x = (pos == 0 || pos == 2) ? MARGIN : hud.width() - MARGIN - w;
            int y;
            if (pos == 0) { y = topL[0]; topL[0] += h + GAP; }
            else if (pos == 1) { y = topR[0]; topR[0] += h + GAP; }
            else if (pos == 2) { botL[0] -= h; y = botL[0]; botL[0] -= GAP; }
            else { botR[0] -= h; y = botR[0]; botR[0] -= GAP; }
            out.add(new Placed(m, x, y, w, h));
        }
        return out;
    }

    public static void render(ModuleManager mm, Hud hud, GameInfo g) {
        if (!g.inWorld()) return;
        for (Placed p : layout(mm, hud, g)) p.module().draw(hud, g, p.x(), p.y(), p.w(), p.h());
    }
}
