package useless.legacyui.mixins.console;

import net.minecraft.client.gui.Gui;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import useless.legacyui.gui.console.SharpText;

@Mixin(
        value = {Gui.class},
        remap = false)
public class GuiIconBleedMixin {
    private static final double INSET = 0.25;

    @ModifyVariable(
            method = {"addIconTextureDouble"},
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 4)
    private double legacyui$insetUMin(double u) {
        return SharpText.active ? u + INSET : u;
    }

    @ModifyVariable(
            method = {"addIconTextureDouble"},
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 5)
    private double legacyui$insetVMin(double v) {
        return SharpText.active ? v + INSET : v;
    }

    @ModifyVariable(
            method = {"addIconTextureDouble"},
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 6)
    private double legacyui$insetUMax(double u) {
        return SharpText.active ? u - INSET : u;
    }

    @ModifyVariable(
            method = {"addIconTextureDouble"},
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 7)
    private double legacyui$insetVMax(double v) {
        return SharpText.active ? v - INSET : v;
    }
}
