# Flare Client – mod do gry (Fabric, Minecraft 1.21.4)

Menu modów pod **Prawym Shiftem** (po polsku), HUD jak w Lunar/Feather, **własny nametag w F5** z rangą i małym logo Flare.
Mod działa tylko z **Minecraft 1.21.4 + Fabric + Fabric API**. Launcher dołącza go do gry automatycznie (patrz niżej).

## Co jest w środku (17 modułów)
| Kategoria | Moduły |
|---|---|
| **HUD** | FPS, CPS, Ping, Koordynaty, Kierunek, Zegar, Pamięć, Prędkość, Klawisze (WASD/LPM/PPM/spacja), Pancerz, Efekty mikstur |
| **MECHANIKA** | Przełącz sprint, Przełącz skradanie, Przybliżenie (przytrzymaj **C**), Bez kołysania kamery |
| **SERWER** | Własny nametag (F5), Logo Flare w nametagu |

Każdy moduł HUD ma opcje: pozycja (4 rogi), tło, cień, kolor. Menu: zakładki, wyszukiwarka, przycisk OPCJE i WŁĄCZONY/WYŁĄCZONY na każdej karcie, przewijanie. Konfiguracja zapisuje się w `config/flare-client.json`.
To podstawowy zestaw, a nie „wszystkie mody z Lunara": kolejne dodaje się w jednym pliku (`Modules.java`).

## Nametag, ranga i logo
- Vanilla nie rysuje etykiety gracza, na którego patrzy kamera. Mixin to zmienia dla Ciebie w widoku z trzeciej osoby (F5).
- **Ranga** to prefiks drużyny (scoreboard team) nadawany przez serwer – dokładnie ten sam tekst, który widzą inni gracze. Jeśli serwer pokazuje rangę innym mechanizmem niż drużyny, własny nametag jej nie pokaże.
- **Logo Flare** to znak z własnej czcionki (`flare:icons`, glif `\uE000`) doklejany przed nickiem. Przy Twoim nicku jest zawsze; przy innych tylko, gdy korzystają z launchera (pytamy API bota co 30 s; launcher wysyła sygnał obecności co 4 min).

## Budowanie
**Bez instalowania czegokolwiek:** wrzuć ten folder na GitHub → *Actions → Build mod → Run workflow* → pobierz artefakt `flare-client-jar`.
**Lokalnie:** JDK 21 + Gradle 8.12 → `gradle build` → `build/libs/flare-client-1.0.0.jar`.
Wersje Fabric/Yarn w `gradle.properties` sprawdź na https://fabricmc.net/develop/template/ (Minecraft 1.21.4).

## Podpięcie do launchera
Skopiuj jar jako **`FlareClient/assets/mod/flare-client-1.21.4.jar`** (nazwa musi zawierać wersję gry) i zbuduj launcher.
Przy starcie z Fabric launcher kopiuje mod do folderu gry, doinstalowuje Fabric API i przekazuje adres API (`-Dflare.api=…`).

## Co sprawdziłem, a czego nie
**Sprawdzone (skompilowane i przetestowane):** cały rdzeń `pl.flare.core` – moduły, menu (klikanie, zakładki, wyszukiwarka, przewijanie), układ HUD, konfiguracja, klient API na prawdziwym lokalnym serwerze HTTP. Uruchom: `sh tools/run-tests.sh` (16 testów, 161 sprawdzeń). Podglądy w `mod-*.png` są rysowane tym samym kodem (`tools/RenderPreview.java`), ale czcionka i tło są przybliżone.
**NIE sprawdzone:** warstwa łącząca z Minecraftem (`pl.flare.mc`, `pl.flare.mixin`). Kompiluje się tylko z moimi atrapami API, co wyłapuje literówki, ale **nie dowodzi zgodności z prawdziwymi nazwami z gry**. Nie uruchamiałem tego w Minecrafcie.

### Założenia o API 1.21.4 (Yarn) do zweryfikowania przy pierwszej kompilacji
`MinecraftClient#getCurrentFps()`, `getDebugHud().shouldShowDebugHud()`, `DrawContext#drawText/drawBorder/drawItem/enableScissor/disableScissor`, `Screen#mouseScrolled(double,double,double,double)`, `HudRenderCallback.EVENT` (w nowszych Fabric API oznaczone jako przestarzałe), `GameOptions#getFov()/getBobView()/getPerspective()`, `StatusEffectInstance#getEffectType().value().getName()`, `PlayerListEntry#getProfile().getId()`, `Style#withFont(Identifier)`, `Identifier.of(String,String)`.
Mixiny: `Mouse#onMouseButton(long,int,int,int)`, `LivingEntityRenderer#hasLabel(LivingEntity,double)`, `PlayerEntity#getDisplayName()`. Mają `require = 0`, więc przy niezgodności wyłączy się tylko dana funkcja (CPS / własny nametag / logo) zamiast wywalić grę. Błąd kompilacji wskaże dokładną linię do poprawy.

## Znane ograniczenia
- Przybliżenie używa pola widzenia (minimum 30°), więc jest słabsze niż w Lunarze. Mocniejsze wymaga mixina do `GameRenderer#getFov`, zależnego od wersji.
- Brak edycji układu HUD przeciąganiem myszką (pozycja przez 4 rogi w opcjach), brak profili i Freelook.
- Tylko 1.21.4. Dla 1.8.9 (PvP) potrzebny byłby osobny mod na Forge/Legacy Fabric.
- Logo i czapka/aura z szafki widoczne dla innych graczy wymagają, by oni też mieli ten mod.
