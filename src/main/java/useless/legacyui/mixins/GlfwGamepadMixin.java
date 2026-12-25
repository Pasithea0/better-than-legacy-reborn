package useless.legacyui.mixins;

import net.minecraft.client.input.glfw.GlfwGamepad;

import org.lwjgl.glfw.GLFWGamepadState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import useless.legacyui.controller.StuckPadGuard;

/**
 * Makes a pad that reports the same degenerate state forever behave as if it were idle.
 *
 * <p>See {@link StuckPadGuard} for how a pad is judged stuck and why it happens. The guard is
 * applied at the three read points BTA uses, so a stuck pad neither spins the camera, nor holds a
 * menu cursor still, nor keeps the game in controller mode.
 */
@Mixin(value = GlfwGamepad.class, remap = false, priority = 1500)
public class GlfwGamepadMixin {

    /**
     * The raw buffer BTA filled in {@code poll()}; read directly so the guard cannot un-stick
     * itself.
     */
    @Shadow private GLFWGamepadState state;

    @Inject(method = "poll", at = @At("TAIL"))
    private void legacyui$watchForStuckState(final CallbackInfo ci) {
        try {
            final GlfwGamepad pad = (GlfwGamepad) (Object) this;
            final GLFWGamepadState raw = this.state;
            if (raw == null) {
                return;
            }
            final float[] axes = new float[6];
            for (int axis = 0; axis < axes.length; axis++) {
                // Deliberately bypass getAxisValue: it returns 0.0f once the pad is judged stuck,
                // which would make every later poll look healthy and clear the guard again.
                axes[axis] = raw.axes(axis);
            }
            StuckPadGuard.observe(pad, axes);
        } catch (final Throwable ignored) {
            // Never let a diagnostic change the poll.
        }
    }

    @Inject(method = "getAxisValue", at = @At("HEAD"), cancellable = true)
    private void legacyui$neutralAxis(final int axis, final CallbackInfoReturnable<Float> cir) {
        if (StuckPadGuard.isStuck(this)) {
            cir.setReturnValue(0.0f);
        }
    }

    @Inject(method = "isButtonPressed", at = @At("HEAD"), cancellable = true)
    private void legacyui$neutralButton(
            final int button, final CallbackInfoReturnable<Boolean> cir) {
        if (StuckPadGuard.isStuck(this)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "hasAnyInput", at = @At("HEAD"), cancellable = true)
    private void legacyui$neutralAnyInput(final CallbackInfoReturnable<Boolean> cir) {
        if (StuckPadGuard.isStuck(this)) {
            cir.setReturnValue(false);
        }
    }
}
