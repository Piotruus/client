package pl.flare.core;

/** Działania modułów mechaniki na grze (implementuje adapter). */
public interface Controls {
    /** Czy klawisz fizycznie wciśnięty (niezależnie od stanu ustawionego przez nas). */
    boolean physical(Key k);
    void setKey(Key k, boolean down);
    /** fov > 0 – ustaw pole widzenia (przybliżenie); fov <= 0 – przywróć oryginalne. */
    void setFov(int fov);
    /** false – wyłącz kołysanie kamery (zapamiętuje oryginał); true – przywróć. */
    void setBobbing(boolean on);
}
