package useless.legacyui.mixins.console;

import net.minecraft.client.gui.toasts.GuiElementToastsHud;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.settings.LegacySettings;

@Mixin(
        value = {GuiElementToastsHud.class},
        remap = false)
public class ToastsHiddenMixin {
    @Inject(
            method = {"render"},
            at = {@At("HEAD")},
            cancellable = true)
    private void legacyui$hideToasts(float partialTick, CallbackInfo ci) {
        if ((Boolean) LegacySettings.HIDE_TOASTS.value) {
            ci.cancel();
        }
    }
}
