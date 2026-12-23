package pl.flare.mc;

import org.lwjgl.glfw.GLFW;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import pl.flare.core.MenuModel;

/** Menu Flare Client (Prawy Shift). Rysowanie i klikanie obsługuje MenuModel. */
public final class FlareMenuScreen extends Screen {
    private final MenuModel model = new MenuModel(FlareMod.manager(), FlareMod::saveConfig);

    public FlareMenuScreen() { super(Text.literal("Flare Client")); }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) { model.render(new McHud(ctx, this.client), mouseX, mouseY); }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return model.click((int) mouseX, (int) mouseY, button) || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        model.scroll(verticalAmount);
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) { return model.charTyped(chr) || super.charTyped(chr, modifiers); }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (model.key(keyCode)) { if (model.closeRequested) close(); return true; }
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT && !model.searchFocused()) { close(); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override public boolean shouldPause() { return false; }

    @Override public void removed() { FlareMod.saveConfig(); }
}
