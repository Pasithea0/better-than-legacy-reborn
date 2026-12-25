package useless.legacyui.mixins.console;

import net.minecraft.client.Minecraft;
import net.minecraft.client.input.controller.ControllerInput;
import net.minecraft.client.input.glfw.GlfwGamepad;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.input.ControllerMapping;

@Mixin(
        value = {ControllerInput.class},
        remap = false)
public class ControllerInputMappingMixin {
    @Inject(
            method = {"<init>"},
            at = {@At("TAIL")})
    private void legacyui$registerButtons(
            Minecraft minecraft, GlfwGamepad gamepad, CallbackInfo ci) {
        ControllerMapping.register((ControllerInput) (Object) this);
    }

    @Inject(
            method = {"update"},
            at = {@At("TAIL")})
    private void legacyui$mappedKeys(CallbackInfo ci) {
        ControllerMapping.updateKeys((ControllerInput) (Object) this);
    }
}
