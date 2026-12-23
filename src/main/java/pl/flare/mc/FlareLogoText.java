package pl.flare.mc;

import java.util.UUID;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import pl.flare.core.FlareUsers;
import pl.flare.core.Module;

/** Dokleja małe logo Flare (znak z własnej czcionki flare:icons) przed nickiem. */
public final class FlareLogoText {
    private static final Identifier FONT = Identifier.of("flare", "icons");

    private FlareLogoText() {}

    public static Text apply(UUID id, Text original) {
        if (FlareMod.manager() == null || original == null) return original;
        Module m = FlareMod.manager().get("logo");
        if (!m.enabled()) return original;
        MinecraftClient mc = MinecraftClient.getInstance();
        boolean self = mc != null && mc.player != null && mc.player.getUuid().equals(id);
        boolean show = self ? m.setting("self").on()
            : m.setting("others").on() && FlareUsers.isUser(id.toString().replace("-", ""), System.currentTimeMillis());
        if (!show) return original;
        return Text.literal("\uE000").setStyle(Style.EMPTY.withFont(FONT)).append(Text.literal(" ")).append(original);
    }
}
