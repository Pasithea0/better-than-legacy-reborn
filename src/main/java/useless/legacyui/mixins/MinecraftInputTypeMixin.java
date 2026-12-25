package useless.legacyui.mixins;

import net.minecraft.client.Minecraft;
import net.minecraft.client.input.InputType;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Stops an unchanged input type from grabbing the mouse pointer again.
 *
 * <p>BTA's {@code setInputType} does not check whether the type actually changed: every call with
 * {@link InputType#CONTROLLER} runs {@code mouseInput.grabCursor()}, and {@code grabCursor} warps
 * the OS pointer to the middle of the screen. {@code InputHandler.poll()} calls {@code
 * setInputType(CONTROLLER)} on every frame in which a pad reports any input, so a pad with a stuck
 * or stale state keeps the pointer pinned to the centre and the player cannot use the mouse. The
 * warp itself generates mouse deltas, which makes {@code Minecraft.runTick} switch back to
 * KEYBOARD, so the two fight each other every frame.
 *
 * <p>Only the redundant call is dropped, which is a no-op for a healthy setup: a genuine change of
 * input type still goes through, so controller navigation in menus keeps working.
 */
@Mixin(value = Minecraft.class, remap = false, priority = 900)
public abstract class MinecraftInputTypeMixin {

    @Shadow public InputType inputType;

    @Inject(method = "setInputType", at = @At("HEAD"), cancellable = true)
    private void legacyui$keepThePointerWhereItIs(
            final InputType requested, final CallbackInfo ci) {
        if (requested == null || requested == this.inputType) {
            // Unchanged: BTA would only grab the cursor again.
            ci.cancel();
        }
    }
}
