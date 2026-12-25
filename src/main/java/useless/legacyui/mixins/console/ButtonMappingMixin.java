package useless.legacyui.mixins.console;

import net.minecraft.client.input.controller.Button;
import net.minecraft.client.input.controller.IButtonListener;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import useless.legacyui.input.ControllerMapping;

@Mixin(
        value = {Button.class},
        remap = false)
public class ButtonMappingMixin {
    @Redirect(
            method = {"update"},
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/input/controller/IButtonListener;isPressed(I)Z"))
    private boolean legacyui$mappedPress(IButtonListener listener, int button) {
        Boolean mapped = ControllerMapping.isPressed((Button) (Object) this);
        return mapped != null ? mapped : listener.isPressed(button);
    }
}
