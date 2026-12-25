package useless.legacyui.mixins.gui;

import net.minecraft.client.gui.MainMenuBackground;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.ScreenMainMenu;
import net.minecraft.client.option.GameSettings;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.gui.Panorama;
import useless.legacyui.settings.LegacySettings;

@Mixin(
        value = {ScreenMainMenu.class},
        remap = false)
public class ScreenMainMenuMixin extends Screen {
    @Inject(
            method = {"<init>()V"},
            at = {@At("TAIL")})
    private void init(CallbackInfo ci) {
        if (Panorama.currentPano == null) {
            Panorama.newPanoramaSession();
        }
    }

    @Inject(
            method = {"renderTexturedBackground"},
            at = {@At("HEAD")},
            cancellable = true)
    private void panorama(CallbackInfo ci) {
        if ((Boolean) LegacySettings.ENABLE_PANORAMA.value
                && Panorama.currentPano != null
                && !(Boolean) GameSettings.ALPHA_MENU.value) {
            Panorama.drawPanorama(this);
            ci.cancel();
        }
    }

    @Redirect(
            method = {"renderTexturedBackground"},
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/gui/MainMenuBackground;draw()V"))
    private void legacyui$fullScreenBackground(MainMenuBackground background) {
        Panorama.drawMainMenuBackground(this);
    }
}
