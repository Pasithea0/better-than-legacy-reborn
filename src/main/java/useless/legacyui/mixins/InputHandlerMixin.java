package useless.legacyui.mixins;

import net.minecraft.client.input.InputHandler;
import net.minecraft.client.input.controller.ControllerInput;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import useless.legacyui.controller.ControllerDiagnostics;

/**
 * BTA's InputHandler.getController(String) walks the 16 slot array and dereferences every element
 * without a null check:
 *
 * <pre>
 * for (ControllerInput controllerInput : controllers) {
 *     if (!controllerInput.getGUID().equalsIgnoreCase(guid)) continue;
 *     return controllerInput;
 * }
 * </pre>
 *
 * The empty slots throw a NullPointerException, which the method's own {@code catch (Exception)}
 * swallows, so the method returns null as soon as the selected pad sits behind an empty slot.
 * Minecraft.startGame() then runs the whole session with controllerInput == null, i.e.
 * Minecraft.handleControllerInput() is never called at all.
 *
 * <p>Whether the pad lands in slot 0 is platform dependent: GLFW puts XInput pads in the low slots
 * on Windows, while on macOS/Linux the slot index follows HID enumeration order and any other
 * joystick-like device (keyboards, trackpads, RGB controllers) pushes the real pad up. This hook
 * reimplements the same lookup without the NPE and without changing the "no match returns null"
 * contract.
 */
@Mixin(value = InputHandler.class, remap = false)
public class InputHandlerMixin {

    @Inject(method = "getController", at = @At("HEAD"), cancellable = true)
    private static void legacyui$nullSafeGetController(
            final String guid, final CallbackInfoReturnable<ControllerInput> cir) {
        try {
            if (guid == null || guid.isEmpty()) {
                cir.setReturnValue(null);
                return;
            }
            final ControllerInput[] controllers = InputHandler.controllers;
            if (controllers == null) {
                cir.setReturnValue(null);
                return;
            }
            for (final ControllerInput candidate : controllers) {
                if (candidate == null) {
                    continue;
                }
                final String candidateGuid = ControllerDiagnostics.guidOf(candidate);
                if (candidateGuid != null && candidateGuid.equalsIgnoreCase(guid)) {
                    cir.setReturnValue(candidate);
                    return;
                }
            }
            ControllerDiagnostics.logNoControllerMatch(guid, null);
            cir.setReturnValue(null);
        } catch (final Throwable t) {
            // Fall through to BTA's own implementation rather than making things worse.
            ControllerDiagnostics.logDiagnosticFailure("getController", t);
        }
    }
}
