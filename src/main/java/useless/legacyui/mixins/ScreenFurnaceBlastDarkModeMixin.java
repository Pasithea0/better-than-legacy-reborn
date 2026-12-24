package useless.legacyui.mixins;

import net.minecraft.client.gui.container.ScreenFurnaceBlast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import useless.legacyui.settings.LegacySettings;

@Mixin(
   value = {ScreenFurnaceBlast.class},
   remap = false
)
public class ScreenFurnaceBlastDarkModeMixin {
   @ModifyArg(
      method = {"drawGuiContainerBackgroundLayer(F)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/TextureManager;loadTexture(Ljava/lang/String;)Lnet/minecraft/client/render/texture/Texture;"
      )
   )
   private String legacyui$darkModeBlastFurnaceTexture(String name) {
      return (Boolean)LegacySettings.ENABLE_LEGACY_DARK_MODE.value ? "/assets/legacyui/textures/gui/vanilla_dark/blastfurnace.png" : name;
   }
}
