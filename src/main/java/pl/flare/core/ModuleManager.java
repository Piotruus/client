package pl.flare.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Rejestr modułów, filtrowanie dla menu, zapis i odczyt konfiguracji. */
public final class ModuleManager {
    private final List<Module> modules = Modules.all();
    private final Set<String> wasEnabled = new HashSet<>();

    public List<Module> all() { return modules; }

    public Module get(String id) {
        for (Module m : modules) if (m.id.equals(id)) return m;
        throw new IllegalArgumentException("brak modułu " + id);
    }

    public boolean enabled(String id) { return get(id).enabled(); }

    /** category == null → wszystkie. Wyszukiwanie po nazwie i opisie, bez rozróżniania wielkości liter. */
    public List<Module> visible(Module.Category category, String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        List<Module> out = new ArrayList<>();
        for (Module m : modules) {
            if (category != null && m.category != category) continue;
            if (!q.isEmpty() && !m.name.toLowerCase(Locale.ROOT).contains(q) && !m.desc.toLowerCase(Locale.ROOT).contains(q)) continue;
            out.add(m);
        }
        return out;
    }

    /** Wołane co tick: moduły mechaniki + sprzątanie po wyłączonych. */
    public void tick(GameInfo g, Controls c) {
        for (Module m : modules) {
            if (m.enabled()) { wasEnabled.add(m.id); m.tick(g, c); }
            else if (wasEnabled.remove(m.id)) m.onDisable(c);
        }
    }

    public Map<String, Object> toMap() {
        Map<String, Object> out = new LinkedHashMap<>();
        for (Module m : modules) {
            out.put(m.id + ".enabled", m.enabled());
            for (Setting s : m.settings) out.put(m.id + "." + s.id, s.get());
        }
        return out;
    }

    public void fromMap(Map<String, Object> map) {
        for (Module m : modules) {
            if (map.get(m.id + ".enabled") instanceof Boolean b) m.setEnabled(b);
            for (Setting s : m.settings) if (map.get(m.id + "." + s.id) instanceof Number n) s.set(n.intValue());
        }
    }

    public void load(Path file) {
        try { fromMap(Json.read(Files.readString(file, StandardCharsets.UTF_8))); } catch (IOException | RuntimeException ignored) { /* brak/uszkodzony plik = domyślne */ }
    }

    public void save(Path file) {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.writeString(tmp, Json.write(toMap()), StandardCharsets.UTF_8);
            Files.move(tmp, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ignored) { /* nie przerywamy gry z powodu zapisu konfiguracji */ }
    }
}
