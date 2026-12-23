package pl.flare.core;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Gracze, którzy aktualnie korzystają z launchera Flare (lista z API bota). Wpisy wygasają po 90 s bez odświeżenia. */
public final class FlareUsers {
    private static final long TTL_MS = 90_000;
    private static final Map<String, Long> SEEN = new ConcurrentHashMap<>();

    private FlareUsers() {}

    /** uuid bez kresek, małymi literami. */
    public static void update(Collection<String> online, Collection<String> asked, long nowMs) {
        for (String a : asked) SEEN.remove(a);
        for (String u : online) SEEN.put(u, nowMs + TTL_MS);
    }

    public static boolean isUser(String uuidNoDashes, long nowMs) {
        Long exp = SEEN.get(uuidNoDashes);
        return exp != null && exp > nowMs;
    }

    public static void clear() { SEEN.clear(); }
}
