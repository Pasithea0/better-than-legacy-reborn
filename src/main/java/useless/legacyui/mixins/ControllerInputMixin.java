package useless.legacyui.mixins;

import net.minecraft.client.input.controller.ControllerInput;

import org.spongepowered.asm.mixin.Mixin;

@Mixin(
        value = {ControllerInput.class},
        remap = false)
public class ControllerInputMixin {}
