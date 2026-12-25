package useless.legacyui.mixins.console;

import net.minecraft.client.Minecraft;
import net.minecraft.client.ScaledResolution;
import net.minecraft.client.input.controller.ControllerInput;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import useless.legacyui.gui.console.MenuScale;

@Mixin(
        value = {ControllerInput.class},
        remap = false)
public class ControllerInputScaleMixin {
    @Redirect(
            method = {
                "moveCursor",
                "getSlotAt",
                "snapToSlot(Lnet/minecraft/client/gui/container/ScreenContainerAbstract;Lnet/minecraft/core/player/inventory/slot/Slot;)V"
            },
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/ScaledResolution;getScaledWidthScreenCoords()I"))
    private int legacyui$virtualWidth(ScaledResolution resolution) {
        int width = resolution.getScaledWidthScreenCoords();
        return MenuScale.isCurrentScaled()
                ? MenuScale.toVirtual(Minecraft.getMinecraft().currentScreen, width)
                : width;
    }

    @Redirect(
            method = {
                "moveCursor",
                "getSlotAt",
                "snapToSlot(Lnet/minecraft/client/gui/container/ScreenContainerAbstract;Lnet/minecraft/core/player/inventory/slot/Slot;)V"
            },
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/ScaledResolution;getScaledHeightScreenCoords()I"))
    private int legacyui$virtualHeight(ScaledResolution resolution) {
        int height = resolution.getScaledHeightScreenCoords();
        return MenuScale.isCurrentScaled()
                ? MenuScale.toVirtual(Minecraft.getMinecraft().currentScreen, height)
                : height;
    }
}
