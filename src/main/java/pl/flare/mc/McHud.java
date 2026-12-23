package pl.flare.mc;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import pl.flare.core.Hud;

/** Rysowanie przez DrawContext. */
final class McHud implements Hud {
    private static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private final DrawContext ctx;
    private final MinecraftClient mc;

    McHud(DrawContext ctx, MinecraftClient mc) { this.ctx = ctx; this.mc = mc; }

    @Override public int width() { return ctx.getScaledWindowWidth(); }
    @Override public int height() { return ctx.getScaledWindowHeight(); }
    @Override public int textWidth(String s) { return mc.textRenderer.getWidth(s); }
    @Override public int lineHeight() { return mc.textRenderer.fontHeight; }
    @Override public void text(String s, int x, int y, int argb, boolean shadow) { ctx.drawText(mc.textRenderer, s, x, y, argb, shadow); }
    @Override public void rect(int x1, int y1, int x2, int y2, int argb) { ctx.fill(x1, y1, x2, y2, argb); }
    @Override public void outline(int x1, int y1, int x2, int y2, int argb) { ctx.drawBorder(x1, y1, x2 - x1, y2 - y1, argb); }
    @Override public void clip(int x1, int y1, int x2, int y2) { ctx.enableScissor(x1, y1, x2, y2); }
    @Override public void unclip() { ctx.disableScissor(); }

    @Override
    public void armorIcon(int slot, int x, int y) {
        if (mc.player == null) return;
        ItemStack st = mc.player.getEquippedStack(ARMOR[slot]);
        if (!st.isEmpty()) ctx.drawItem(st, x, y);
    }
}
