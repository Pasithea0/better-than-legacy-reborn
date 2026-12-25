package useless.legacyui.mixins.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.container.ScreenContainerAbstract;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.LegacySounds;
import useless.legacyui.settings.LegacySettings;

@Mixin(
        value = {Minecraft.class},
        remap = false)
public class MinecraftContainerSoundMixin {
    @Shadow public Screen currentScreen;

    @Inject(
            method = {"displayScreen"},
            at = {@At("HEAD")})
    private void legacyui$openSound(Screen screen, CallbackInfo ci) {
        if ((Boolean) LegacySettings.USE_LEGACY_SOUNDS.value
                && screen instanceof ScreenContainerAbstract
                && !(this.currentScreen instanceof ScreenContainerAbstract)) {
            LegacySounds.press(true);
        }
    }
}
