package useless.legacyui.mixins.console;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.PlayerLocal;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.input.InputType;
import net.minecraft.client.input.controller.ControllerInput;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.controller.ControllerActivity;
import useless.legacyui.settings.LegacySettings;

@Mixin(
        value = {Minecraft.class},
        remap = false)
public class MinecraftControllerActivityMixin {
    @Shadow public ControllerInput controllerInput;
    @Shadow public InputType inputType;
    @Unique private static final boolean[] legacyui$wasDown = new boolean[259];
    @Unique private static int legacyui$lastMouseX = Integer.MIN_VALUE;
    @Unique private static int legacyui$lastMouseY = Integer.MIN_VALUE;
    @Shadow public PlayerLocal thePlayer;
    @Shadow public Screen currentScreen;
    @Unique private static long legacyui$lastJumpPress = 0L;

    @Shadow
    public void setInputType(InputType type) {}

    @Inject(
            method = {"handleControllerInput"},
            at = {@At("HEAD")})
    private void legacyui$trackControllerActivity(CallbackInfo ci) {
        ControllerActivity.update(this.controllerInput);
    }

    @Inject(
            method = {"handleControllerInput"},
            at = {@At("TAIL")})
    private void legacyui$doubleJumpFly(CallbackInfo ci) {
        if (this.controllerInput != null && this.thePlayer != null && this.currentScreen == null) {
            if (this.controllerInput.buttonA.pressedThisFrame()) {
                long now = System.currentTimeMillis();
                if ((Boolean) LegacySettings.DOUBLE_JUMP_FLY.value
                        && now - legacyui$lastJumpPress < 300L
                        && this.thePlayer.getGamemode().hasPlayerFlight()) {
                    this.thePlayer.setNoclip(!this.thePlayer.hasNoPhysics());
                    legacyui$lastJumpPress = 0L;
                } else {
                    legacyui$lastJumpPress = now;
                }
            }
        }
    }

    @Inject(
            method = {"runTick"},
            at = {@At("HEAD")})
    private void legacyui$keyboardLeavesControllerMode(CallbackInfo ci) {
        if (Keyboard.isCreated() && Mouse.isCreated()) {
            boolean pressed = false;

            for (int i = 0; i < legacyui$wasDown.length; i++) {
                boolean down = i < 256 ? Keyboard.isKeyDown(i) : Mouse.isButtonDown(i - 256);
                if (down && !legacyui$wasDown[i]) {
                    pressed = true;
                }

                legacyui$wasDown[i] = down;
            }

            if (pressed && !ControllerActivity.isRecent()) {
                ControllerActivity.markKeyboardUsed();
                if (this.inputType == InputType.CONTROLLER) {
                    this.setInputType(InputType.KEYBOARD);
                }
            }

            int mouseX = Mouse.getX();
            int mouseY = Mouse.getY();
            if (legacyui$lastMouseX != Integer.MIN_VALUE
                    && (mouseX != legacyui$lastMouseX || mouseY != legacyui$lastMouseY)) {
                ControllerActivity.markKeyboardUsed();
            }

            legacyui$lastMouseX = mouseX;
            legacyui$lastMouseY = mouseY;
        }
    }
}
