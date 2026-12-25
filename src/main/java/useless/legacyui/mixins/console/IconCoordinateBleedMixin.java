package useless.legacyui.mixins.console;

import net.minecraft.client.render.texture.stitcher.AtlasStitcher;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import useless.legacyui.gui.console.SharpText;

@Mixin(
        value = {IconCoordinate.class},
        remap = false)
public class IconCoordinateBleedMixin {
    private static final double INSET = 0.125;
    @Shadow private double uMin;
    @Shadow private double uMax;
    @Shadow private double vMin;
    @Shadow private double vMax;
    @Shadow private double uSize;
    @Shadow private double vSize;
    @Shadow @Final public AtlasStitcher parentAtlas;

    private double legacyui$insetU() {
        return 0.125 * this.parentAtlas.getInverseWidth();
    }

    private double legacyui$insetV() {
        return 0.125 * this.parentAtlas.getInverseHeight();
    }

    @Inject(
            method = {"getIconUMin"},
            at = {@At("HEAD")},
            cancellable = true)
    private void legacyui$insetUMin(CallbackInfoReturnable<Double> cir) {
        if (SharpText.active) {
            cir.setReturnValue(this.uMin + this.legacyui$insetU());
        }
    }

    @Inject(
            method = {"getIconUMax"},
            at = {@At("HEAD")},
            cancellable = true)
    private void legacyui$insetUMax(CallbackInfoReturnable<Double> cir) {
        if (SharpText.active) {
            cir.setReturnValue(this.uMax - this.legacyui$insetU());
        }
    }

    @Inject(
            method = {"getIconVMin"},
            at = {@At("HEAD")},
            cancellable = true)
    private void legacyui$insetVMin(CallbackInfoReturnable<Double> cir) {
        if (SharpText.active) {
            cir.setReturnValue(this.vMin + this.legacyui$insetV());
        }
    }

    @Inject(
            method = {"getIconVMax"},
            at = {@At("HEAD")},
            cancellable = true)
    private void legacyui$insetVMax(CallbackInfoReturnable<Double> cir) {
        if (SharpText.active) {
            cir.setReturnValue(this.vMax - this.legacyui$insetV());
        }
    }

    @Inject(
            method = {"getSubIconU"},
            at = {@At("HEAD")},
            cancellable = true)
    private void legacyui$insetSubU(double fraction, CallbackInfoReturnable<Double> cir) {
        if (SharpText.active) {
            cir.setReturnValue(
                    this.uMin
                            + this.legacyui$insetU()
                            + (this.uSize - 2.0 * this.legacyui$insetU()) * fraction);
        }
    }

    @Inject(
            method = {"getSubIconV"},
            at = {@At("HEAD")},
            cancellable = true)
    private void legacyui$insetSubV(double fraction, CallbackInfoReturnable<Double> cir) {
        if (SharpText.active) {
            cir.setReturnValue(
                    this.vMin
                            + this.legacyui$insetV()
                            + (this.vSize - 2.0 * this.legacyui$insetV()) * fraction);
        }
    }
}
