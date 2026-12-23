package pl.flare.core;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/** Minimalny JSON dla płaskiej konfiguracji (klucz → tekst / liczba / true|false). Bez zewnętrznych bibliotek. */
public final class Json {
    private Json() {}

    public static String write(Map<String, Object> m) {
        StringBuilder sb = new StringBuilder("{\n");
        int i = 0;
        for (Map.Entry<String, Object> e : new TreeMap<>(m).entrySet()) {
            sb.append("  ").append(quote(e.getKey())).append(": ");
            Object v = e.getValue();
            sb.append(v instanceof String s ? quote(s) : String.valueOf(v));
            if (++i < m.size()) sb.append(',');
            sb.append('\n');
        }
        return sb.append("}\n").toString();
    }

    private static String quote(String s) {
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> { if (c < 32) sb.append(String.format("\\u%04x", (int) c)); else sb.append(c); }
            }
        }
        return sb.append('"').toString();
    }

    /** Zwraca pustą mapę przy jakimkolwiek błędzie składni (uszkodzony plik nie może wywrócić gry). */
    public static Map<String, Object> read(String s) {
        try {
            Map<String, Object> out = new LinkedHashMap<>();
            int[] p = {0};
            ws(s, p); expect(s, p, '{'); ws(s, p);
            if (peek(s, p) == '}') return out;
            while (true) {
                ws(s, p); String k = str(s, p); ws(s, p); expect(s, p, ':'); ws(s, p);
                out.put(k, value(s, p)); ws(s, p);
                char c = next(s, p);
                if (c == '}') return out;
                if (c != ',') throw new IllegalArgumentException("oczekiwano , lub }");
            }
        } catch (RuntimeException e) {
            return new LinkedHashMap<>();
        }
    }

    private static Object value(String s, int[] p) {
        char c = peek(s, p);
        if (c == '"') return str(s, p);
        int start = p[0];
        while (p[0] < s.length() && ",} \n\r\t".indexOf(s.charAt(p[0])) < 0) p[0]++;
        String t = s.substring(start, p[0]);
        if (t.equals("true")) return Boolean.TRUE;
        if (t.equals("false")) return Boolean.FALSE;
        try { return Integer.valueOf(t); } catch (NumberFormatException e) { return Double.valueOf(t); }
    }

    private static String str(String s, int[] p) {
        expect(s, p, '"');
        StringBuilder sb = new StringBuilder();
        while (true) {
            char c = next(s, p);
            if (c == '"') return sb.toString();
            if (c == '\\') {
                char e = next(s, p);
                switch (e) {
                    case 'n' -> sb.append('\n'); case 'r' -> sb.append('\r'); case 't' -> sb.append('\t');
                    case 'u' -> { sb.append((char) Integer.parseInt(s.substring(p[0], p[0] + 4), 16)); p[0] += 4; }
                    default -> sb.append(e);
                }
            } else sb.append(c);
        }
    }

    private static void ws(String s, int[] p) { while (p[0] < s.length() && Character.isWhitespace(s.charAt(p[0]))) p[0]++; }
    private static char peek(String s, int[] p) { if (p[0] >= s.length()) throw new IllegalArgumentException("koniec"); return s.charAt(p[0]); }
    private static char next(String s, int[] p) { char c = peek(s, p); p[0]++; return c; }
    private static void expect(String s, int[] p, char c) { if (next(s, p) != c) throw new IllegalArgumentException("oczekiwano " + c); }
}
