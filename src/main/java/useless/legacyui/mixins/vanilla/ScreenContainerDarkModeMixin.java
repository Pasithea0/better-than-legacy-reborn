package useless.legacyui.mixins.vanilla;

import net.minecraft.client.gui.container.ScreenContainer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import useless.legacyui.gui.LegacyTheme;

@Mixin(
        value = {ScreenContainer.class},
        remap = false)
public class ScreenContainerDarkModeMixin {
    @ModifyArg(
            method = {"drawGuiContainerBackgroundLayer(F)V"},
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/render/TextureManager;loadTexture(Ljava/lang/String;)Lnet/minecraft/client/render/texture/Texture;"))
    private String legacyui$darkModeContainerTexture(String name) {
        return LegacyTheme.darkMode() ? LegacyTheme.darkGuiTexture("container") : name;
    }
}
