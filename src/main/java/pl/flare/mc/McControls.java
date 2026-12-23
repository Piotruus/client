package pl.flare.mc;

import org.lwjgl.glfw.GLFW;

import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.client.util.InputUtil;
import pl.flare.core.Controls;
import pl.flare.core.Key;

/** Sterowanie grą z modułów mechaniki (sprint, skradanie, FOV, kołysanie). */
final class McControls implements Controls {
    private Integer origFov;
    private Boolean origBob;

    private MinecraftClient mc() { return MinecraftClient.getInstance(); }

    private KeyBinding binding(Key k) {
        var o = mc().options;
        return switch (k) { case SPRINT -> o.sprintKey; case SNEAK -> o.sneakKey; case ZOOM -> FlareMod.ZOOM_KEY; default -> null; };
    }

    @Override
    public boolean physical(Key k) {
        MinecraftClient c = mc();
        KeyBinding b = binding(k);
        if (b == null || c.currentScreen != null || c.getWindow() == null) return false;
        InputUtil.Key bound = KeyBindingHelper.getBoundKeyOf(b);
        long w = c.getWindow().getHandle();
        if (bound.getCategory() == InputUtil.Type.MOUSE) return GLFW.glfwGetMouseButton(w, bound.getCode()) == GLFW.GLFW_PRESS;
        return InputUtil.isKeyPressed(w, bound.getCode());
    }

    @Override public void setKey(Key k, boolean down) { KeyBinding b = binding(k); if (b != null) b.setPressed(down); }

    @Override
    public void setFov(int fov) {
        SimpleOption<Integer> o = mc().options.getFov();
        if (fov > 0) {
            if (origFov == null) origFov = o.getValue();
            if (o.getValue() != fov) o.setValue(fov);
        } else if (origFov != null) { o.setValue(origFov); origFov = null; }
    }

    @Override
    public void setBobbing(boolean on) {
        SimpleOption<Boolean> o = mc().options.getBobView();
        if (!on) { if (origBob == null) origBob = o.getValue(); o.setValue(false); }
        else if (origBob != null) { o.setValue(origBob); origBob = null; }
    }

    void restoreAll() { setFov(0); setBobbing(true); }
}
