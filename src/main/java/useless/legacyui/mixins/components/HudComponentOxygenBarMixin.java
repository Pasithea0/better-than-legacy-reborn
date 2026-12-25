package useless.legacyui.mixins.components;

import net.minecraft.client.gui.hud.component.HudComponentOxygenBar;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import useless.legacyui.gui.HotbarFadeout;

@Mixin(
        value = {HudComponentOxygenBar.class},
        remap = false)
public class HudComponentOxygenBarMixin {
    @Redirect(
            method = {"render(Lnet/minecraft/client/gui/hud/HudIngame;IIF)V"},
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/render/renderer/GLRenderer;setColor4f(FFFF)V"))
    private void hotbarFadeout(float red, float green, float blue, float alpha) {
        HotbarFadeout.apply(red, green, blue);
    }
}
