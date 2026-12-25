package useless.legacyui.mixins.console;

import net.minecraft.client.gui.Screen;

import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import useless.legacyui.controller.ControllerActivity;
import useless.legacyui.settings.LegacySettings;

@Mixin(
        value = {Screen.class},
        remap = false)
public class ScreenDuplicateInputMixin {
    @Redirect(
            method = {"updateEvents"},
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/gui/Screen;mouseClicked(III)V"))
    private void legacyui$dropDuplicateClick(Screen screen, int mx, int my, int button) {
        if (!(Boolean) LegacySettings.ENABLE_CONSOLE_MENUS.value
                || !ControllerActivity.isRecent()) {
            screen.mouseClicked(mx, my, button);
        }
    }

    @Redirect(
            method = {"updateEvents"},
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/gui/Screen;keyPressed(CIII)V"))
    private void legacyui$dropDuplicateKey(Screen screen, char character, int key, int mx, int my) {
        if (!(Boolean) LegacySettings.ENABLE_CONSOLE_MENUS.value
                || !ControllerActivity.isRecent()
                || key != Keyboard.KEY_SPACE
                        && key != Keyboard.KEY_RETURN
                        && key != Keyboard.KEY_ESCAPE
                        && key != Keyboard.KEY_BACK
                        && character != ' '
                        && character != '\r') {
            screen.keyPressed(character, key, mx, my);
        }
    }
}
