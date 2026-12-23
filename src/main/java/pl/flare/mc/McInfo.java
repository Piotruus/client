package pl.flare.mc;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import pl.flare.core.GameInfo;
import pl.flare.core.Key;

/** Migawka stanu gry dla modułów. */
final class McInfo implements GameInfo {
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private double lastX, lastY, lastZ, speed;
    private boolean hasLast;

    private MinecraftClient mc() { return MinecraftClient.getInstance(); }

    void tick(MinecraftClient client) {
        if (client.player == null) { hasLast = false; speed = 0; return; }
        double x = client.player.getX(), y = client.player.getY(), z = client.player.getZ();
        if (hasLast) {
            double d = Math.sqrt((x - lastX) * (x - lastX) + (y - lastY) * (y - lastY) + (z - lastZ) * (z - lastZ));
            speed = speed * 0.8 + d * 20.0 * 0.2; // 20 ticków/s, wygładzone
        }
        lastX = x; lastY = y; lastZ = z; hasLast = true;
    }

    @Override public boolean inWorld() { return mc().player != null; }
    @Override public int fps() { return mc().getCurrentFps(); }

    @Override
    public int pingMs() {
        MinecraftClient c = mc();
        if (c.player == null || c.getNetworkHandler() == null) return 0;
        PlayerListEntry e = c.getNetworkHandler().getPlayerListEntry(c.player.getUuid());
        return e == null ? 0 : e.getLatency();
    }

    @Override public double x() { return mc().player == null ? 0 : mc().player.getX(); }
    @Override public double y() { return mc().player == null ? 0 : mc().player.getY(); }
    @Override public double z() { return mc().player == null ? 0 : mc().player.getZ(); }
    @Override public float yaw() { return mc().player == null ? 0 : mc().player.getYaw(); }
    @Override public double speedBlocksPerSecond() { return speed; }
    @Override public long nowMs() { return System.currentTimeMillis(); }
    @Override public long usedMemMb() { Runtime r = Runtime.getRuntime(); return (r.totalMemory() - r.freeMemory()) / 1048576L; }
    @Override public long maxMemMb() { return Runtime.getRuntime().maxMemory() / 1048576L; }

    @Override
    public boolean key(Key k) {
        var o = mc().options;
        KeyBinding b = switch (k) {
            case W -> o.forwardKey; case A -> o.leftKey; case S -> o.backKey; case D -> o.rightKey; case SPACE -> o.jumpKey;
            case LMB -> o.attackKey; case RMB -> o.useKey; case SPRINT -> o.sprintKey; case SNEAK -> o.sneakKey; case ZOOM -> FlareMod.ZOOM_KEY;
        };
        return b != null && b.isPressed();
    }

    @Override public int cpsLeft() { return FlareMod.CPS.cps(true, System.currentTimeMillis()); }
    @Override public int cpsRight() { return FlareMod.CPS.cps(false, System.currentTimeMillis()); }

    @Override
    public List<Effect> effects() {
        List<Effect> out = new ArrayList<>();
        if (mc().player == null) return out;
        for (StatusEffectInstance e : mc().player.getStatusEffects()) {
            int secs = e.isInfinite() ? -1 : e.getDuration() / 20;
            out.add(new Effect(e.getEffectType().value().getName().getString(), e.getAmplifier() + 1, secs));
        }
        return out;
    }

    @Override
    public ArmorPiece armor(int slot) {
        if (mc().player == null) return null;
        ItemStack st = mc().player.getEquippedStack(ARMOR[slot]);
        if (st.isEmpty()) return null;
        int max = st.getMaxDamage();
        return new ArmorPiece(max - st.getDamage(), max);
    }
}
