package useless.legacyui.mixins.vanilla;

import net.minecraft.client.gui.container.ScreenActivator;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import useless.legacyui.gui.LegacyTheme;

@Mixin(
        value = {ScreenActivator.class},
        remap = false)
public class ScreenActivatorDarkModeMixin {
    @ModifyArg(
            method = {"drawGuiContainerBackgroundLayer(F)V"},
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/render/TextureManager;loadTexture(Ljava/lang/String;)Lnet/minecraft/client/render/texture/Texture;"))
    private String legacyui$darkModeActivatorTexture(String name) {
        return LegacyTheme.darkMode() ? LegacyTheme.darkGuiTexture("activator") : name;
    }
}
