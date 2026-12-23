package pl.flare.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Mouse;
import net.minecraft.client.MinecraftClient;
import pl.flare.mc.FlareMod;

/** Zlicza kliknięcia myszy do licznika CPS (w grze, nie w menu). */
@Mixin(Mouse.class)
public abstract class MouseMixin {
    @Inject(method = "onMouseButton", at = @At("HEAD"), require = 0)
    private void flare$countClick(long window, int button, int action, int mods, CallbackInfo ci) {
        if (action != 1 || MinecraftClient.getInstance().currentScreen != null) return; // 1 = GLFW_PRESS
        if (button == 0) FlareMod.CPS.click(true, System.currentTimeMillis());
        else if (button == 1) FlareMod.CPS.click(false, System.currentTimeMillis());
    }
}
