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
import useless.legacyui.gui.screens.UtilGui;
import useless.legacyui.settings.LegacySettings;

@Mixin(
   value = {ScreenMainMenu.class},
   remap = false
)
public class ScreenMainMenuMixin extends Screen {
   @Inject(
      method = {"<init>()V"},
      at = {@At("TAIL")}
   )
   private void init(CallbackInfo ci) {
      if (UtilGui.currentPano == null) {
         UtilGui.newPanoramaSession();
      }
   }

   @Inject(
      method = {"renderTexturedBackground"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void panorama(CallbackInfo ci) {
      if ((Boolean)LegacySettings.ENABLE_PANORAMA.value && UtilGui.currentPano != null && !(Boolean)GameSettings.ALPHA_MENU.value) {
         UtilGui.drawPanorama(this);
         ci.cancel();
      }
   }

   @Redirect(
      method = {"renderTexturedBackground"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/MainMenuBackground;draw()V"
      )
   )
   private void legacyui$fullScreenBackground(MainMenuBackground background) {
      UtilGui.drawMainMenuBackground(this);
   }
}
