package pl.flare.mc;

import java.nio.file.Path;

import org.lwjgl.glfw.GLFW;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import pl.flare.core.CpsCounter;
import pl.flare.core.HudRenderer;
import pl.flare.core.ModuleManager;

/** Punkt wejścia moda Flare Client (klient, Minecraft 1.21.4). Cała logika jest w pl.flare.core – tu tylko podpięcie do gry. */
public final class FlareMod implements ClientModInitializer {
    public static final CpsCounter CPS = new CpsCounter();
    public static KeyBinding MENU_KEY, ZOOM_KEY;
    private static ModuleManager manager;
    private static Path configFile;

    public static ModuleManager manager() { return manager; }

    public static void saveConfig() { if (manager != null && configFile != null) manager.save(configFile); }

    @Override
    public void onInitializeClient() {
        configFile = FabricLoader.getInstance().getConfigDir().resolve("flare-client.json");
        manager = new ModuleManager();
        manager.load(configFile);

        MENU_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.flare.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.flare"));
        ZOOM_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding("key.flare.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "category.flare"));

        McInfo info = new McInfo();
        McControls controls = new McControls();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            info.tick(client);
            while (MENU_KEY.wasPressed()) client.setScreen(new FlareMenuScreen());
            if (client.player != null) manager.tick(info, controls);
            UsersPoller.tick(client);
        });

        HudRenderCallback.EVENT.register((ctx, tickCounter) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (mc.player == null || mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()) return; // F1 / F3 chowają nasz HUD
            HudRenderer.render(manager, new McHud(ctx, mc), info);
        });

        // żeby przybliżenie / wyłączone kołysanie nie zostały na stałe w options.txt po zamknięciu gry
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> { controls.restoreAll(); saveConfig(); });
    }
}
