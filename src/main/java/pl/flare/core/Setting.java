package pl.flare.core;

/** Pojedyncze ustawienie modułu: przełącznik, lista wyboru albo liczba z zakresu. Wartość trzymana jako int. */
public final class Setting {
    public enum Kind { BOOL, CYCLE, INT }

    public final String id, label, unit;
    public final Kind kind;
    public final String[] options;
    public final int min, max, step, def;
    private int value;

    private Setting(String id, String label, Kind kind, int def, String[] options, int min, int max, int step, String unit) {
        this.id = id; this.label = label; this.kind = kind; this.def = def; this.options = options;
        this.min = min; this.max = max; this.step = step; this.unit = unit; this.value = def;
    }

    public static Setting bool(String id, String label, boolean def) { return new Setting(id, label, Kind.BOOL, def ? 1 : 0, null, 0, 1, 1, ""); }
    public static Setting cycle(String id, String label, int def, String... options) { return new Setting(id, label, Kind.CYCLE, def, options, 0, options.length - 1, 1, ""); }
    public static Setting range(String id, String label, int def, int min, int max, int step, String unit) { return new Setting(id, label, Kind.INT, def, null, min, max, step, unit); }

    public int get() { return value; }
    public boolean on() { return value != 0; }

    public void set(int v) { value = Math.max(min, Math.min(max, v)); }

    /** Klik: kolejna wartość (reverse = poprzednia). Wartości zawijają się na końcach zakresu. */
    public void next(boolean reverse) {
        switch (kind) {
            case BOOL -> value ^= 1;
            case CYCLE -> { int n = options.length; value = (value + (reverse ? -1 : 1) + n) % n; }
            case INT -> {
                int v = value + (reverse ? -step : step);
                value = v > max ? min : v < min ? max : v;
            }
        }
    }

    public String display() {
        return switch (kind) {
            case BOOL -> on() ? "Włączone" : "Wyłączone";
            case CYCLE -> options[value];
            case INT -> value + unit;
        };
    }
}
