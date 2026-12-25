package useless.legacyui.mixins.console;

import net.minecraft.client.gui.Screen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import useless.legacyui.gui.console.MenuScale;

@Mixin(
        value = {Screen.class},
        remap = false)
public class ScreenScaleMixin {
    @ModifyVariable(
            method = {"opened"},
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0)
    private int legacyui$virtualWidth(int width) {
        return MenuScale.isScaled((Screen) (Object) this)
                ? MenuScale.toVirtual((Screen) (Object) this, width)
                : width;
    }

    @ModifyVariable(
            method = {"opened"},
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 1)
    private int legacyui$virtualHeight(int height) {
        return MenuScale.isScaled((Screen) (Object) this)
                ? MenuScale.toVirtual((Screen) (Object) this, height)
                : height;
    }
}
