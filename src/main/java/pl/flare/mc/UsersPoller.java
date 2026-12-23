package pl.flare.mc;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import pl.flare.core.FlareApi;
import pl.flare.core.FlareUsers;

/** Co 30 s pyta API bota, którzy gracze z listy używają launchera Flare (adres API przekazuje launcher: -Dflare.api=...). */
final class UsersPoller {
    private static final FlareApi API = new FlareApi(System.getProperty("flare.api", ""));
    private static int ticks;
    private static volatile boolean busy;

    private UsersPoller() {}

    static void tick(MinecraftClient client) {
        if (!API.valid() || client.player == null || client.getNetworkHandler() == null || busy || ++ticks < 600) return;
        ticks = 0;
        List<String> ids = new ArrayList<>();
        for (PlayerListEntry e : client.getNetworkHandler().getPlayerList()) {
            if (ids.size() >= 150) break;
            ids.add(e.getProfile().getId().toString().replace("-", ""));
        }
        busy = true;
        Thread t = new Thread(() -> {
            try { FlareUsers.update(API.online(ids), ids, System.currentTimeMillis()); }
            catch (Exception ignored) { /* brak sieci/API – logo po prostu się nie pokaże */ }
            finally { busy = false; }
        }, "flare-users");
        t.setDaemon(true);
        t.start();
    }
}
