package useless.legacyui.mixins;

import net.minecraft.client.Minecraft;
import net.minecraft.client.input.MouseInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps the OS pointer free while a GUI screen is open.
 *
 * <p>{@code MouseInput.grabCursor()} warps the pointer to the middle of the screen and captures it.
 * In a world that is exactly right for mouse look. In a menu it is wrong: BTA and this mod both draw
 * their own cursor, either at the mouse position or, in controller mode, at
 * {@code ControllerInput.cursorX/Y} in GUI space, so capturing the OS pointer only takes it away
 * from the player. BTA calls {@code grabCursor()} from {@code setInputType(CONTROLLER)}, which
 * {@code InputHandler.poll()} triggers whenever a pad reports input, so on a pad with a stale state
 * the pointer is warped back to the centre on every frame and the mouse becomes unusable.</p>
 *
 * <p>Skipping the grab only while a screen is open therefore fixes the dead mouse without changing
 * controller navigation or in-game mouse look: the controller cursor is driven from GUI coordinates
 * and never needed the captured pointer.</p>
 */
@Mixin(value = MouseInput.class, remap = false, priority = 900)
public class MouseInputMixin {

    @Inject(method = "grabCursor", at = @At("HEAD"), cancellable = true)
    private void legacyui$leaveThePointerAloneInScreens(final CallbackInfo ci) {
        try {
            final Minecraft mc = Minecraft.getMinecraft();
            if (mc != null && mc.currentScreen != null) {
                ci.cancel();
            }
        } catch (final Throwable ignored) {
            // If the check itself fails, fall through to vanilla behaviour.
        }
    }
}
