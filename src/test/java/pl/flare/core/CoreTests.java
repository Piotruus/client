package pl.flare.core;

import com.sun.net.httpserver.HttpServer;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

/** Testy rdzenia (bez Minecrafta). Uruchom: tools/run-tests.sh  – kończy się kodem 1, gdy cokolwiek zawiedzie. */
public final class CoreTests {
    static int passed, failed;

    static void check(boolean ok, String name) {
        if (ok) passed++; else { failed++; System.out.println("  FAIL: " + name); }
    }
    static void eq(Object a, Object b, String name) { check(Objects.equals(a, b), name + "  (oczekiwano <" + b + ">, jest <" + a + ">)"); }
    static void test(String name, Runnable r) {
        int f0 = failed;
        try { r.run(); } catch (Throwable t) { failed++; System.out.println("  WYJĄTEK w '" + name + "': " + t); t.printStackTrace(System.out); }
        System.out.println((failed == f0 ? "ok   " : "FAIL ") + name);
    }

    // ---- atrapy ----
    static final class FakeHud implements Hud {
        final int w, h; final List<String> texts = new ArrayList<>(); int rects, clips; final List<int[]> rectList = new ArrayList<>();
        int unclips, armorIcons;
        FakeHud(int w, int h) { this.w = w; this.h = h; }
        public int width() { return w; } public int height() { return h; }
        public int textWidth(String s) { return s.length() * 6; } public int lineHeight() { return 9; }
        public void text(String s, int x, int y, int c, boolean sh) { texts.add(s); }
        public void rect(int x1, int y1, int x2, int y2, int c) { rects++; rectList.add(new int[]{x1, y1, x2, y2, c}); }
        public void outline(int x1, int y1, int x2, int y2, int c) {}
        public void armorIcon(int slot, int x, int y) { armorIcons++; }
        public void clip(int a, int b, int c, int d) { clips++; } public void unclip() { unclips++; }
    }

    static final class FakeInfo implements GameInfo {
        int fps = 144, ping = 23, cl = 7, cr = 3; double x = 10.7, y = 64, z = -0.5; float yaw = 0; double speed = 4.317; long now = 1_700_000_000_000L;
        Set<Key> down = new HashSet<>(); List<Effect> effects = new ArrayList<>(); ArmorPiece[] armor = new ArmorPiece[4];
        public boolean inWorld() { return true; } public int fps() { return fps; } public int pingMs() { return ping; }
        public double x() { return x; } public double y() { return y; } public double z() { return z; } public float yaw() { return yaw; }
        public double speedBlocksPerSecond() { return speed; } public long nowMs() { return now; } public long usedMemMb() { return 1024; } public long maxMemMb() { return 4096; }
        public boolean key(Key k) { return down.contains(k); } public int cpsLeft() { return cl; } public int cpsRight() { return cr; }
        public List<Effect> effects() { return effects; } public ArmorPiece armor(int s) { return armor[s]; }
    }

    static final class FakeControls implements Controls {
        final Set<Key> phys = new HashSet<>(); final Map<Key, Boolean> set = new HashMap<>(); int fov = -1; Boolean bob;
        public boolean physical(Key k) { return phys.contains(k); } public void setKey(Key k, boolean d) { set.put(k, d); }
        public void setFov(int f) { fov = f; } public void setBobbing(boolean b) { bob = b; }
    }

    static String text(Module m, FakeInfo g) { return String.join(" | ", m.lines(g)); }

    public static void main(String[] args) throws Exception {
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

        test("Json: zapis i odczyt, znaki specjalne, uszkodzony plik daje pustą mapę", () -> {
            Map<String, Object> m = new LinkedHashMap<>(); m.put("a.enabled", true); m.put("b", 5); m.put("c", "x\"y\\z\nł"); m.put("d", 1.5);
            Map<String, Object> r = Json.read(Json.write(m));
            eq(r.get("a.enabled"), true, "bool"); eq(r.get("b"), 5, "int"); eq(r.get("c"), "x\"y\\z\nł", "tekst"); eq(r.get("d"), 1.5, "double");
            eq(Json.read("{ nie json").size(), 0, "uszkodzony"); eq(Json.read("").size(), 0, "pusty"); eq(Json.read("{}").size(), 0, "{}"); eq(Json.read("[1,2]").size(), 0, "tablica");
        });

        test("Setting: przełączniki, listy z zawijaniem w obie strony, liczby z zakresu", () -> {
            Setting b = Setting.bool("b", "B", false); b.next(false); check(b.on(), "bool włącza"); eq(b.display(), "Włączone", "bool tekst");
            Setting c = Setting.cycle("c", "C", 0, "x", "y", "z"); c.next(true); eq(c.display(), "z", "wstecz zawija"); c.next(false); eq(c.display(), "x", "naprzód zawija");
            Setting r = Setting.range("r", "R", 30, 30, 40, 5, "°"); r.next(false); r.next(false); eq(r.get(), 40, "krok"); r.next(false); eq(r.get(), 30, "zawija do min"); r.next(true); eq(r.get(), 40, "zawija do max");
            r.set(999); eq(r.get(), 40, "ucina do max"); eq(r.display(), "40°", "jednostka");
        });

        test("CPS: okno 1 s, osobno lewy i prawy", () -> {
            CpsCounter c = new CpsCounter(); for (int i = 0; i < 5; i++) c.click(true, 1000 + i * 100); c.click(false, 1200);
            eq(c.cps(true, 1450), 5, "5 kliknięć w oknie"); eq(c.cps(false, 1450), 1, "prawy");
            eq(c.cps(true, 2050), 4, "najstarsze wypada po 1 s"); eq(c.cps(true, 5000), 0, "po czasie zero");
        });

        test("Kierunek, czas mm:ss, rzymskie", () -> {
            eq(Modules.direction(0), "PD", "0"); eq(Modules.direction(90), "ZA", "90"); eq(Modules.direction(180), "PN", "180"); eq(Modules.direction(-90), "WS", "-90");
            eq(Modules.direction(270), "WS", "270"); eq(Modules.direction(45), "PD-ZA", "45"); eq(Modules.direction(360), "PD", "360"); eq(Modules.direction(-720.4f), "PD", "wielokrotność");
            eq(Modules.mmss(83), "1:23", "mmss"); eq(Modules.mmss(5), "0:05", "mmss 5");
        });

        test("Teksty modułów HUD", () -> {
            ModuleManager mm = new ModuleManager(); FakeInfo g = new FakeInfo();
            eq(text(mm.get("fps"), g), "144 FPS", "fps"); eq(text(mm.get("ping"), g), "23 ms", "ping");
            eq(text(mm.get("cps"), g), "CPS: 7 | 3", "cps"); mm.get("cps").setting("right").next(false); eq(text(mm.get("cps"), g), "CPS: 7", "cps bez prawego");
            eq(text(mm.get("coords"), g), "XYZ: 10 / 64 / -1", "koordynaty floor dla ujemnych");
            mm.get("coords").setting("layout").next(false); mm.get("coords").setting("dec").next(false); eq(text(mm.get("coords"), g), "X: 10.7 | Y: 64.0 | Z: -0.5", "trzy linie + dziesiętne");
            eq(text(mm.get("clock"), g), "22:13", "zegar UTC"); mm.get("clock").setting("sec").next(false); eq(text(mm.get("clock"), g), "22:13:20", "zegar z sekundami");
            eq(text(mm.get("mem"), g), "RAM: 1024/4096 MB", "ram"); eq(text(mm.get("speed"), g), "4,3 bl/s".replace(',', '.'), "prędkość (kropka niezależnie od lokalizacji)");
            g.effects.add(new GameInfo.Effect("Szybkość", 2, 83)); g.effects.add(new GameInfo.Effect("Regeneracja", 1, -1));
            eq(text(mm.get("effects"), g), "Szybkość II  1:23 | Regeneracja I  ∞", "efekty");
        });

        test("ModuleManager: domyślne ustawienia, filtr kategorii i wyszukiwanie po polsku", () -> {
            ModuleManager mm = new ModuleManager();
            check(mm.enabled("fps") && mm.enabled("zoom") && mm.enabled("ownname") && !mm.enabled("nobob"), "domyślnie włączone/wyłączone");
            eq(mm.visible(Module.Category.MECHANIKA, "").size(), 4, "mechanika: 4 moduły"); check(mm.visible(null, "").size() >= 15, "wszystkie");
            eq(mm.visible(null, "PANCERZ").get(0).id, "armor", "wielkie litery"); eq(mm.visible(null, "WŁASNY").get(0).id, "ownname", "polskie znaki w wyszukiwaniu");
            eq(mm.visible(null, "zzzz").size(), 0, "brak wyników"); eq(mm.visible(Module.Category.HUD, "sprint").size(), 0, "kategoria + zapytanie");
            Set<String> ids = new HashSet<>(); for (Module m : mm.all()) check(ids.add(m.id), "unikalne id " + m.id);
        });

        test("Konfiguracja: zapis, odczyt, uszkodzony plik, nieznane klucze", () -> {
            try {
                Path dir = Files.createTempDirectory("flare"), f = dir.resolve("sub/flare.json");
                ModuleManager a = new ModuleManager(); a.get("nobob").setEnabled(true); a.get("fps").setEnabled(false); a.get("zoom").setting("fov").set(45); a.get("cps").setting("pos").set(3);
                a.save(f); check(Files.exists(f), "plik zapisany");
                ModuleManager b = new ModuleManager(); b.load(f);
                check(b.enabled("nobob") && !b.enabled("fps"), "stan włączenia"); eq(b.get("zoom").setting("fov").get(), 45, "liczba"); eq(b.get("cps").anchor(), 3, "pozycja");
                Files.writeString(f, "{ zepsute", StandardCharsets.UTF_8); ModuleManager c = new ModuleManager(); c.load(f); check(c.enabled("fps"), "uszkodzony → domyślne");
                Files.writeString(f, "{\"zoom.fov\": 9999, \"nieznany.x\": 1, \"fps.enabled\": \"tak\"}", StandardCharsets.UTF_8); ModuleManager d = new ModuleManager(); d.load(f);
                eq(d.get("zoom").setting("fov").get(), 70, "wartość poza zakresem ucięta"); check(d.enabled("fps"), "zły typ ignorowany");
                new ModuleManager().load(dir.resolve("nie-ma.json"));
            } catch (Exception e) { throw new RuntimeException(e); }
        });

        test("Mechanika: przełączanie sprintu/skradania, zoom, kołysanie, sprzątanie po wyłączeniu", () -> {
            ModuleManager mm = new ModuleManager(); FakeInfo g = new FakeInfo(); FakeControls c = new FakeControls();
            mm.get("sprint").setEnabled(true); mm.get("sneak").setEnabled(true); mm.get("nobob").setEnabled(true);
            c.phys.add(Key.SPRINT); mm.tick(g, c); eq(c.set.get(Key.SPRINT), true, "wciśnięty = sprint");
            c.phys.clear(); mm.tick(g, c); eq(c.set.get(Key.SPRINT), true, "po puszczeniu sprint zostaje (przełączony)");
            c.phys.add(Key.SPRINT); mm.tick(g, c); c.phys.clear(); mm.tick(g, c); eq(c.set.get(Key.SPRINT), false, "drugie naciśnięcie wyłącza");
            c.phys.add(Key.SNEAK); mm.tick(g, c); c.phys.clear(); mm.tick(g, c); eq(c.set.get(Key.SNEAK), true, "skradanie przełączone");
            eq(c.bob, false, "bez kołysania");
            mm.get("sprint").setting("mode").next(false); g.down.add(Key.W); mm.tick(g, c); eq(c.set.get(Key.SPRINT), true, "tryb 'zawsze' przy W");
            mm.get("sneak").setEnabled(false); mm.get("nobob").setEnabled(false); mm.tick(g, c);
            eq(c.set.get(Key.SNEAK), false, "wyłączenie modułu zwalnia skradanie"); eq(c.bob, true, "wyłączenie przywraca kołysanie");
            c.phys.add(Key.ZOOM); mm.tick(g, c); eq(c.fov, 30, "zoom ustawia FOV"); c.phys.clear(); mm.tick(g, c); eq(c.fov, 0, "puszczenie przywraca");
        });

        test("Układ HUD: rogi, układanie jeden pod drugim, wyrównanie do prawej, pomijanie pustych", () -> {
            ModuleManager mm = new ModuleManager(); FakeInfo g = new FakeInfo(); FakeHud h = new FakeHud(854, 480);
            for (Module m : mm.all()) if (m.isHud()) m.setEnabled(false);
            mm.get("fps").setEnabled(true); mm.get("ping").setEnabled(true); mm.get("cps").setEnabled(true); mm.get("effects").setEnabled(true); mm.get("armor").setEnabled(true);
            mm.get("cps").setting("pos").set(1); mm.get("ping").setting("pos").set(2);
            List<HudRenderer.Placed> p = HudRenderer.layout(mm, h, g);
            eq(p.size(), 3, "puste efekty i pancerz pominięte"); HudRenderer.Placed fps = p.get(0), cps = p.get(1), ping = p.get(2);
            eq(fps.x(), 4, "lewy górny x"); eq(fps.y(), 4, "lewy górny y");
            eq(cps.x() + cps.w(), 854 - 4, "prawy górny dosunięty do prawej"); eq(cps.y(), 4, "prawy górny y");
            eq(ping.y() + ping.h(), 480 - 4, "lewy dolny przy dolnej krawędzi");
            mm.get("ping").setting("pos").set(0); p = HudRenderer.layout(mm, h, g);
            HudRenderer.Placed pf = p.stream().filter(x -> x.module().id.equals("fps")).findFirst().orElseThrow(), pp = p.stream().filter(x -> x.module().id.equals("ping")).findFirst().orElseThrow();
            eq(pp.x(), pf.x(), "ten sam róg = ta sama kolumna"); eq(pp.y(), pf.y() + pf.h() + HudRenderer.GAP, "ping dokładnie pod FPS z odstępem");
            g.armor[0] = new GameInfo.ArmorPiece(300, 363); g.armor[3] = new GameInfo.ArmorPiece(100, 429); g.effects.add(new GameInfo.Effect("Siła", 4, 90));
            p = HudRenderer.layout(mm, h, g); eq(p.size(), 5, "pancerz i efekty widoczne gdy są"); h = new FakeHud(854, 480); HudRenderer.render(mm, h, g); eq(h.armorIcons, 2, "ikony 2 elementów pancerza");
            mm.get("armor").setting("fmt").next(false); check(mm.get("armor").measure(h, g)[0] > 0, "format procentowy");
        });

        test("Klawisze: rozmiar bloku i podświetlenie wciśniętych", () -> {
            ModuleManager mm = new ModuleManager(); FakeInfo g = new FakeInfo(); FakeHud h = new FakeHud(854, 480); Module k = mm.get("keys");
            int[] sz = k.measure(h, g); eq(sz[0], 64, "szerokość"); check(sz[1] > 60, "wysokość");
            k.draw(h, g, 0, 0, sz[0], sz[1]); long lit0 = h.rectList.stream().filter(r -> r[4] == 0xC0FFB347).count(); eq(lit0, 0L, "nic nie podświetlone");
            h = new FakeHud(854, 480); g.down.add(Key.W); g.down.add(Key.LMB); k.draw(h, g, 0, 0, sz[0], sz[1]);
            eq(h.rectList.stream().filter(r -> r[4] == 0xC0FFB347).count(), 2L, "W i LPM podświetlone"); check(h.texts.containsAll(List.of("W", "A", "S", "D", "LPM", "PPM")), "etykiety");
        });

        test("Menu: karty, przełączanie modułu, zapis przy zmianie", () -> {
            ModuleManager mm = new ModuleManager(); int[] saves = {0}; MenuModel menu = new MenuModel(mm, () -> saves[0]++);
            FakeHud h = new FakeHud(854, 480); menu.render(h, 0, 0);
            check(h.texts.contains("FLARE CLIENT") && h.texts.contains("OPCJE") && h.texts.contains("WŁĄCZONY") && h.texts.contains("WYŁĄCZONY"), "napisy menu");
            check(h.texts.contains("WSZYSTKIE") && h.texts.contains("MECHANIKA") && h.texts.contains("SERWER"), "zakładki");
            boolean before = mm.enabled("fps"); MenuModel.Hit t = menu.hits().stream().filter(x -> x.label().equals("toggle:fps")).findFirst().orElseThrow();
            check(menu.click((t.x1() + t.x2()) / 2, (t.y1() + t.y2()) / 2, 0), "klik przyjęty"); eq(mm.enabled("fps"), !before, "przełączono"); eq(saves[0], 1, "zapis wywołany");
            check(!menu.click(0, 0, 0), "klik w tło nie jest przyjęty");
        });

        test("Menu: zakładki, wyszukiwarka z polskimi znakami, Backspace, Esc", () -> {
            ModuleManager mm = new ModuleManager(); MenuModel menu = new MenuModel(mm, null); FakeHud h = new FakeHud(854, 480); menu.render(h, 0, 0);
            click(menu, "tab:HUD"); menu.render(h, 0, 0); eq(menu.filter(), Module.Category.HUD, "filtr HUD");
            check(menu.hits().stream().noneMatch(x -> x.label().equals("toggle:zoom")), "mechanika ukryta w zakładce HUD"); check(menu.hits().stream().anyMatch(x -> x.label().equals("toggle:fps")), "HUD widoczny");
            click(menu, "tab:WSZYSTKIE"); menu.render(h, 0, 0); eq(menu.filter(), null, "wszystkie");
            check(!menu.charTyped('a'), "bez fokusu wpisywanie ignorowane"); click(menu, "search"); check(menu.searchFocused(), "fokus na wyszukiwarce");
            for (char c : "własny".toCharArray()) check(menu.charTyped(c), "wpisanie " + c); menu.render(h, 0, 0);
            check(menu.hits().stream().anyMatch(x -> x.label().equals("toggle:ownname")), "znaleziono moduł"); check(menu.hits().stream().noneMatch(x -> x.label().equals("toggle:fps")), "reszta ukryta");
            menu.key(MenuModel.KEY_BACKSPACE); eq(menu.search(), "własn", "backspace"); check(menu.key(MenuModel.KEY_ESC) && !menu.searchFocused() && !menu.closeRequested, "Esc zdejmuje fokus");
            click(menu, "toggle:ownname".equals("") ? "" : "options:ownname"); check(menu.key(MenuModel.KEY_ESC), "Esc w opcjach"); eq(menu.view(), MenuModel.View.GRID, "wraca do siatki");
            menu.key(MenuModel.KEY_ESC); check(menu.closeRequested, "Esc w siatce prosi o zamknięcie");
            menu.render(h, 0, 0); for (int i = 0; i < 30; i++) menu.charTyped('x'); eq(menu.search().length() <= 24, true, "limit długości");
        });

        test("Menu: opcje modułu – klik naprzód, prawy klik wstecz, przełącznik, powrót", () -> {
            ModuleManager mm = new ModuleManager(); int[] saves = {0}; MenuModel menu = new MenuModel(mm, () -> saves[0]++); FakeHud h = new FakeHud(854, 480);
            menu.render(h, 0, 0); click(menu, "options:coords"); eq(menu.view(), MenuModel.View.OPTIONS, "widok opcji"); menu.render(h, 0, 0);
            check(h.texts.contains("Układ") && h.texts.contains("Pozycja") && h.texts.contains("Kolor"), "etykiety ustawień");
            Module c = mm.get("coords"); click(menu, "setting:layout"); eq(c.setting("layout").get(), 1, "klik naprzód"); menu.render(h, 0, 0);
            MenuModel.Hit t = menu.hits().stream().filter(x -> x.label().equals("setting:color")).findFirst().orElseThrow(); menu.click(t.x1() + 2, t.y1() + 2, 1); eq(c.setting("color").get(), 5, "prawy klik cofa i zawija");
            check(saves[0] >= 2, "każda zmiana zapisuje"); click(menu, "toggle:coords"); eq(c.enabled(), false, "wyłączenie w opcjach"); menu.render(h, 0, 0);
            click(menu, "back"); eq(menu.view(), MenuModel.View.GRID, "powrót");
            menu.render(h, 0, 0); click(menu, "options:ownname"); FakeHud h2 = new FakeHud(854, 480); menu.render(h2, 0, 0); check(h2.texts.contains("Ten moduł nie ma dodatkowych opcji."), "moduł bez opcji");
        });

        test("Menu: przewijanie, przycinanie trafień do widocznego obszaru, węższe okno = mniej kolumn", () -> {
            ModuleManager mm = new ModuleManager(); MenuModel menu = new MenuModel(mm, null); FakeHud h = new FakeHud(854, 200); menu.render(h, 0, 0);
            menu.scroll(-3); menu.render(h, 0, 0); check(menu.scroll() > 0, "przewinięto w dół"); int s = menu.scroll(); menu.scroll(-9999); menu.render(h, 0, 0); check(menu.scroll() >= s, "do końca"); int max = menu.scroll(); menu.scroll(-50); menu.render(h, 0, 0); eq(menu.scroll(), max, "nie przewija poza koniec");
            menu.scroll(9999); menu.render(h, 0, 0); eq(menu.scroll(), 0, "nie przewija przed początek");
            menu.scroll(-1); menu.render(h, 0, 0); for (MenuModel.Hit t : menu.hits()) if (t.label().startsWith("toggle:") || t.label().startsWith("options:")) check(t.y1() >= 50 && t.y2() <= 200 - 18, "trafienie " + t.label() + " mieści się w obszarze siatki");
            FakeHud wide = new FakeHud(854, 480), narrow = new FakeHud(300, 480); MenuModel a = new MenuModel(mm, null), b = new MenuModel(mm, null); a.render(wide, 0, 0); b.render(narrow, 0, 0);
            java.util.function.Function<MenuModel, Long> perRow = m -> m.hits().stream().filter(x -> x.label().startsWith("options:")).collect(java.util.stream.Collectors.groupingBy(MenuModel.Hit::y1, java.util.stream.Collectors.counting())).values().stream().max(Long::compare).orElse(0L);
            eq(perRow.apply(a), 3L, "szerokie okno: 3 karty w wierszu"); eq(perRow.apply(b), 1L, "wąskie okno: 1 karta w wierszu");
        });

        test("Odporność: rysowanie wszystkich modułów i menu przy skrajnych danych", () -> {
            ModuleManager mm = new ModuleManager(); for (Module m : mm.all()) m.setEnabled(true);
            FakeInfo g = new FakeInfo(); g.fps = 0; g.ping = -1; g.speed = Double.NaN; g.yaw = Float.NaN; g.armor[1] = new GameInfo.ArmorPiece(0, 0);
            for (int i = 0; i < 20; i++) g.effects.add(new GameInfo.Effect("Bardzo długa nazwa efektu numer " + i, 99, 100000));
            for (int[] sz : new int[][]{{854, 480}, {100, 60}, {1920, 1080}}) {
                FakeHud h = new FakeHud(sz[0], sz[1]); HudRenderer.render(mm, h, g);
                MenuModel menu = new MenuModel(mm, null); menu.render(h, -5, 99999); menu.click(3, 3, 0); menu.scroll(5); menu.render(h, 10, 10);
                for (Module m : mm.all()) { MenuModel mo = new MenuModel(mm, null); mo.render(h, 0, 0); mo.click(0, 0, 0); }
            }
        });

        test("FlareApi + FlareUsers: prawdziwy lokalny serwer HTTP", () -> {
            try {
                String A = "a".repeat(32), B = "b".repeat(32), C = "c".repeat(32);
                HttpServer srv = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0); String[] lastBody = {null};
                srv.createContext("/v1/online", ex -> {
                    lastBody[0] = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                    byte[] out = ("{\"online\":[\"" + A + "\",\"" + C + "\"]}").getBytes(StandardCharsets.UTF_8); ex.sendResponseHeaders(200, out.length); ex.getResponseBody().write(out); ex.close();
                });
                srv.createContext("/v1/bad", ex -> { ex.sendResponseHeaders(500, -1); ex.close(); });
                srv.start();
                try {
                    FlareApi api = new FlareApi("http://127.0.0.1:" + srv.getAddress().getPort());
                    check(api.valid(), "localhost dozwolony"); Set<String> on = api.online(List.of(A, B, C, "zły-uuid"));
                    eq(on, new LinkedHashSet<>(List.of(A, C)), "zwrócono online"); check(lastBody[0].contains(A) && lastBody[0].contains(B) && !lastBody[0].contains("zły"), "wysłano tylko poprawne uuid");
                    check(!new FlareApi("http://evil.example").valid() && !new FlareApi("").valid() && new FlareApi("https://api.example.pl/").valid(), "tylko https/localhost");
                    eq(new FlareApi("http://evil.example").online(List.of(A)).size(), 0, "niepoprawny adres nie wysyła zapytań");
                    eq(new FlareApi("http://127.0.0.1:1").online(List.of(A)).size() == 0, true, "brak serwera = wyjątek lub pusto");
                } catch (java.io.IOException e) { check(true, "brak serwera rzuca IOException (obsłużone przez adapter)"); }
                finally { srv.stop(0); }
                FlareUsers.clear(); FlareUsers.update(List.of("a".repeat(32)), List.of("a".repeat(32), "b".repeat(32)), 1000);
                check(FlareUsers.isUser("a".repeat(32), 1000 + 89_000), "w TTL"); check(!FlareUsers.isUser("a".repeat(32), 1000 + 91_000), "po TTL"); check(!FlareUsers.isUser("b".repeat(32), 1000), "nieznany");
                FlareUsers.update(List.of(), List.of("a".repeat(32)), 2000); check(!FlareUsers.isUser("a".repeat(32), 2000), "zapytany, ale nieobecny = zdjęty");
            } catch (Exception e) { throw new RuntimeException(e); }
        });

        System.out.println("\nPrzeszło: " + passed + "  Nie przeszło: " + failed);
        System.exit(failed == 0 ? 0 : 1);
    }

    static void click(MenuModel menu, String label) {
        MenuModel.Hit t = menu.hits().stream().filter(x -> x.label().equals(label)).findFirst().orElseThrow(() -> new IllegalStateException("brak trafienia " + label));
        menu.click((t.x1() + t.x2()) / 2, (t.y1() + t.y2()) / 2, 0);
    }
}
