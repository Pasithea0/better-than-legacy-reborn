package useless.legacyui.mixins.console;

import net.minecraft.client.input.controller.Button;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
        value = {Button.class},
        remap = false)
public class ControllerButtonCancelMixin {
    @Shadow private boolean cancelled;
    @Shadow private int holdTime;

    @Inject(
            method = {"update"},
            at = {@At("TAIL")})
    private void legacyui$noHoldTimeWhileCancelled(CallbackInfo ci) {
        if (this.cancelled) {
            this.holdTime = 0;
        }
    }
}
