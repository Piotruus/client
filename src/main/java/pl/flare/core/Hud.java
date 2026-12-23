package pl.flare.core;

/** Powierzchnia rysowania. W grze implementuje ją adapter (DrawContext), w testach – atrapa. Współrzędne w pikselach GUI. */
public interface Hud {
    int width();
    int height();
    int textWidth(String s);
    int lineHeight();
    void text(String s, int x, int y, int argb, boolean shadow);
    void rect(int x1, int y1, int x2, int y2, int argb);
    void outline(int x1, int y1, int x2, int y2, int argb);
    /** Rysuje przedmiot założony w danym slocie pancerza (0 hełm, 1 napierśnik, 2 spodnie, 3 buty). */
    void armorIcon(int slot, int x, int y);
    void clip(int x1, int y1, int x2, int y2);
    void unclip();
}
