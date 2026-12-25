package useless.legacyui.mixins.console;

import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.ScreenPhotoMode;
import net.minecraft.client.input.controller.ControllerInput;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.LegacySounds;
import useless.legacyui.gui.console.ConsoleNavigator;
import useless.legacyui.settings.LegacySettings;

@Mixin(
        value = {Screen.class},
        remap = false)
public abstract class ScreenNavigationMixin {
    @Unique private ConsoleNavigator legacyui$navigator;

    @Unique
    private ConsoleNavigator legacyui$navigator() {
        if (this.legacyui$navigator == null) {
            this.legacyui$navigator = new ConsoleNavigator((Screen) (Object) this);
        }

        return this.legacyui$navigator;
    }

    @Inject(
            method = {"controllerInput"},
            at = {@At("HEAD")},
            cancellable = true)
    private void legacyui$navigate(ControllerInput controller, CallbackInfo ci) {
        if (this.legacyui$navigator().handle(controller)) {
            ci.cancel();
        }
    }

    @Inject(
            method = {"playControllerButtonSound"},
            at = {@At("HEAD")},
            cancellable = true)
    private void legacyui$singleClickSound(ControllerInput controller, CallbackInfo ci) {
        if (((Object) this) instanceof ScreenPhotoMode
                && (Boolean) LegacySettings.ENABLE_CONSOLE_MENUS.value) {
            ci.cancel();
        } else {
            if (this.legacyui$navigator != null && this.legacyui$navigator.isActive()) {
                if (controller.buttonB.pressedThisFrame()) {
                    LegacySounds.back(true);
                }

                ci.cancel();
            }
        }
    }

    @Inject(
            method = {"drawControllerCursor"},
            at = {@At("HEAD")},
            cancellable = true)
    private void legacyui$hideCursor(CallbackInfo ci) {
        if (this.legacyui$navigator != null && this.legacyui$navigator.isActive()) {
            ci.cancel();
        }

        if (((Object) this) instanceof ScreenPhotoMode
                && (Boolean) LegacySettings.ENABLE_CONSOLE_MENUS.value) {
            ci.cancel();
        }
    }
}
