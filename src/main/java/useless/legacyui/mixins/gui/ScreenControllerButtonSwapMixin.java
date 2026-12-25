package useless.legacyui.mixins.gui;

import net.minecraft.client.gui.Screen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(
        value = {Screen.class},
        remap = false)
public class ScreenControllerButtonSwapMixin {
    @Redirect(
            method = {"guiSpecificControllerInput"},
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/gui/Screen;mouseClicked(III)V",
                            remap = false))
    private void legacyui$swapMouseClicked(Screen instance, int mx, int my, int button) {
        instance.mouseClicked(mx, my, legacyui$swapButton(button));
        if (button == 10) {
            instance.mouseReleased(mx, my, legacyui$swapButton(button));
        }
    }

    @Redirect(
            method = {"guiSpecificControllerInput"},
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/gui/Screen;mouseReleased(III)V",
                            remap = false))
    private void legacyui$swapMouseReleased(Screen instance, int mx, int my, int button) {
        instance.mouseReleased(mx, my, legacyui$swapButton(button));
    }

    private static int legacyui$swapButton(int button) {
        if (button == 1) {
            return 10;
        } else {
            return button == 10 ? 1 : button;
        }
    }
}
