package useless.legacyui.mixins.console;

import net.minecraft.client.render.font.Font;
import net.minecraft.client.render.font.FontRendererDefault;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.gui.console.SharpText;

@Mixin(
        value = {FontRendererDefault.class},
        remap = false)
public abstract class FontRendererSharpMixin {
    @Unique private boolean legacyui$sharpening = false;

    @Shadow
    public abstract void renderDoubleImpl(
            Font var1,
            CharSequence var2,
            double var3,
            double var5,
            double var7,
            boolean var9,
            long var10,
            double[] var12,
            double[] var13,
            long[] var14);

    @Inject(
            method = {"renderCenteredDoubleImpl"},
            at = {@At("HEAD")})
    private void legacyui$centerStart(
            Font font,
            CharSequence chars,
            double x,
            double y,
            double z,
            boolean shadow,
            long baseConfig,
            double[] xPosBuffer,
            double[] yPosBuffer,
            long[] configBuffer,
            CallbackInfo ci) {
        SharpText.centerAnchor = x;
    }

    @Inject(
            method = {"renderCenteredDoubleImpl"},
            at = {@At("RETURN")})
    private void legacyui$centerEnd(
            Font font,
            CharSequence chars,
            double x,
            double y,
            double z,
            boolean shadow,
            long baseConfig,
            double[] xPosBuffer,
            double[] yPosBuffer,
            long[] configBuffer,
            CallbackInfo ci) {
        SharpText.centerAnchor = Double.NaN;
    }

    @Inject(
            method = {"renderCenteredImpl"},
            at = {@At("HEAD")})
    private void legacyui$centerStartInt(
            Font font,
            CharSequence chars,
            int x,
            int y,
            double z,
            boolean shadow,
            long baseConfig,
            double[] xPosBuffer,
            double[] yPosBuffer,
            long[] configBuffer,
            CallbackInfo ci) {
        SharpText.centerAnchor = (double) x;
    }

    @Inject(
            method = {"renderCenteredImpl"},
            at = {@At("RETURN")})
    private void legacyui$centerEndInt(
            Font font,
            CharSequence chars,
            int x,
            int y,
            double z,
            boolean shadow,
            long baseConfig,
            double[] xPosBuffer,
            double[] yPosBuffer,
            long[] configBuffer,
            CallbackInfo ci) {
        SharpText.centerAnchor = Double.NaN;
    }

    @Inject(
            method = {"renderDoubleImpl"},
            at = {@At("HEAD")},
            cancellable = true)
    private void legacyui$sharpen(
            Font font,
            CharSequence chars,
            double x,
            double y,
            double z,
            boolean shadow,
            long baseConfig,
            double[] xPosBuffer,
            double[] yPosBuffer,
            long[] configBuffer,
            CallbackInfo ci) {
        if (SharpText.active
                && !this.legacyui$sharpening
                && xPosBuffer == null
                && yPosBuffer == null) {
            double localX = SharpText.begin(x, y);
            if (!Double.isNaN(localX)) {
                this.legacyui$sharpening = true;

                try {
                    this.renderDoubleImpl(
                            font,
                            chars,
                            localX,
                            0.0,
                            z,
                            shadow,
                            baseConfig,
                            null,
                            null,
                            configBuffer);
                } finally {
                    this.legacyui$sharpening = false;
                    SharpText.end();
                }

                ci.cancel();
            }
        }
    }
}
