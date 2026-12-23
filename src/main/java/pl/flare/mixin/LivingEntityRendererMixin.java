package pl.flare.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.entity.LivingEntity;
import pl.flare.mc.FlareMod;

/** Własny nametag w widoku z trzeciej osoby (F5): vanilla nigdy nie rysuje etykiety gracza, na którego patrzy kamera. */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Inject(method = "hasLabel(Lnet/minecraft/entity/LivingEntity;D)Z", at = @At("RETURN"), cancellable = true, require = 0)
    private void flare$ownLabel(LivingEntity entity, double distanceSq, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() || FlareMod.manager() == null || !FlareMod.manager().enabled("ownname")) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (entity == mc.player && !mc.options.getPerspective().isFirstPerson() && MinecraftClient.isHudEnabled() && !entity.isInvisible()) cir.setReturnValue(true);
    }
}
