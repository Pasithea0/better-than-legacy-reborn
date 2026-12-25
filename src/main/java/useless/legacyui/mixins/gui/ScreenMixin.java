package useless.legacyui.mixins.gui;

import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.container.ScreenContainerAbstract;
import net.minecraft.client.sound.SoundEngine;
import net.minecraft.core.sound.SoundCategory;
import net.minecraft.core.util.helper.Color;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import useless.legacyui.LegacySounds;
import useless.legacyui.settings.LegacySettings;

@Mixin(
        value = {Screen.class},
        remap = false,
        priority = 2000)
public abstract class ScreenMixin extends Gui {
    @Shadow protected Minecraft mc;

    @Redirect(
            method = {"mouseClicked"},
            at =
                    @At(
                            value = "FIELD",
                            target = "Lnet/minecraft/client/gui/ButtonElement;playSound:Z",
                            opcode = 180))
    private boolean ignorePlaysoundBool(ButtonElement instance) {
        return true;
    }

    @Redirect(
            method = {"mouseClicked"},
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/sound/SoundEngine;playSound(Ljava/lang/String;Lnet/minecraft/core/sound/SoundCategory;FF)V"))
    private void reimplPlaySoundBool(
            SoundEngine instance,
            String name,
            SoundCategory category,
            float volume,
            float pitch,
            @Local(name = {"button"}) ButtonElement button) {
        if (button.playSound) {
            if ((Boolean) LegacySettings.USE_LEGACY_SOUNDS.value) {
                LegacySounds.press(true);
            } else {
                this.mc.sndManager.playSound("random.click", SoundCategory.GUI_SOUNDS, 1.0F, 1.0F);
            }
        }
    }

    @Redirect(
            method = {"renderBackground"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/core/util/helper/Color;getARGB()I"))
    private int newBackgroundColor(Color instance) {
        return (Boolean) LegacySettings.ENABLE_CONSOLE_MENUS.value
                        && !(((Object) this) instanceof ScreenContainerAbstract)
                ? -1610612736
                : ((Color) LegacySettings.GUI_BACKGROUND_COLOR.value).value;
    }
}
