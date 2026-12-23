package pl.flare.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import pl.flare.mc.FlareLogoText;

/** Nick (z rangą z drużyny serwera) dostaje po lewej małe logo Flare – dotyczy etykiety nad głową. */
@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {
    @Inject(method = "getDisplayName", at = @At("RETURN"), cancellable = true, require = 0)
    private void flare$logo(CallbackInfoReturnable<Text> cir) {
        PlayerEntity self = (PlayerEntity) (Object) this;
        cir.setReturnValue(FlareLogoText.apply(self.getUuid(), cir.getReturnValue()));
    }
}
