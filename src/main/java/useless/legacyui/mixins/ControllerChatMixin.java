package useless.legacyui.mixins;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.PlayerLocal;
import net.minecraft.client.gui.chat.ScreenChat;
import net.minecraft.client.input.InputType;
import net.minecraft.client.input.controller.ControllerInput;
import net.minecraft.client.input.controller.IButton;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.LegacyUI;
import useless.legacyui.controller.ControllerDiagnostics;
import useless.legacyui.settings.ControllerChatButton;
import useless.legacyui.settings.LegacySettings;

/**
 * BTA has no controller path to chat: nothing in the console layer, and nothing in the recovered
 * 2.1.0 code, opens ScreenChat from a pad.
 */
@Mixin(value = Minecraft.class, remap = false)
public class ControllerChatMixin {
    @Shadow public PlayerLocal thePlayer;

    @Shadow public ControllerInput controllerInput;

    /**
     * Injecting right after the controller state update means the press is still fresh this frame,
     * and opening the screen here leaves currentScreen non null so the in game button handling
     * below is skipped for the rest of it.
     */
    @Inject(
            method = {"handleControllerInput()V"},
            at = {
                @At(
                        value = "INVOKE",
                        target = "Lnet/minecraft/client/input/controller/ControllerInput;update()V",
                        shift = At.Shift.AFTER)
            })
    private void legacyui$openChatFromControllerBinding(CallbackInfo ci) {
        try {
            Minecraft mc = (Minecraft) (Object) this;
            if (mc.currentScreen != null
                    || this.thePlayer == null
                    || this.controllerInput == null) {
                return;
            }
            ControllerChatButton binding =
                    (ControllerChatButton) LegacySettings.CONTROLLER_CHAT_BUTTON.value;
            IButton chatButton = binding.getButton(this.controllerInput);
            if (chatButton == null || !chatButton.pressedThisFrame()) {
                return;
            }
            // Every controller button already does something in game, so cancel this frame's
            // press or that default action fires as well.
            chatButton.cancelButtonPress();
            // ScreenChat only opens the on screen keyboard for controller input, so make sure a
            // player who pressed the pad after using the mouse still gets one.
            mc.setInputType(InputType.CONTROLLER);
            mc.displayScreen(new ScreenChat());
        } catch (RuntimeException | LinkageError e) {
            // Chat is a convenience: never let a failure here take the tick down with it.
            LegacyUI.LOGGER.warn("Legacy UI: controller chat binding failed: {}", e.toString());
        }
    }

    /** By the time startGame returns, BTA has resolved options.txt against the pads it found. */
    @Inject(
            method = {"startGame"},
            at = {@At("TAIL")})
    private void legacyui$logControllerStateAtStartup(CallbackInfo ci) {
        ControllerDiagnostics.logStartup(this.controllerInput);
    }
}
