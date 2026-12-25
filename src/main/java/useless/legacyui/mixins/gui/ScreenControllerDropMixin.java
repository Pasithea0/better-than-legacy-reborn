package useless.legacyui.mixins.gui;

import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.container.ScreenContainerAbstract;
import net.minecraft.client.input.controller.ControllerInput;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.gui.screens.ContainerDrop;

@Mixin(
        value = {Screen.class},
        remap = false)
public class ScreenControllerDropMixin {
    @Inject(
            method = {"guiSpecificControllerInput"},
            at = {@At("HEAD")})
    private void legacyui$dropWithA(ControllerInput controller, CallbackInfo ci) {
        if (((Object) this) instanceof ScreenContainerAbstract
                && controller.buttonA.pressedThisFrame()) {
            ScreenContainerAbstract screen = (ScreenContainerAbstract) (Object) this;
            if (ContainerDrop.dropHeldOutsideFrame(
                    screen, (int) controller.cursorX, (int) controller.cursorY)) {
                controller.buttonA.cancelButtonPress();
            }
        }
    }
}
