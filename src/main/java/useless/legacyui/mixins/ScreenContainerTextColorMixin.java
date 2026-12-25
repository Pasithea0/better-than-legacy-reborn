package useless.legacyui.mixins;

import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.container.ScreenContainer;
import net.minecraft.core.player.inventory.container.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import useless.legacyui.gui.LegacyGuiLabels;
import useless.legacyui.gui.LegacyTheme;
import useless.legacyui.settings.LegacySettings;

@Mixin(value = {ScreenContainer.class}, remap = false)
public abstract class ScreenContainerTextColorMixin extends Screen {
   @Inject(method = {"drawGuiContainerForegroundLayer()V"}, at = {@At("HEAD")}, cancellable = true)
   private void legacyui$darkModeContainerText(CallbackInfo ci) {
      if (LegacyTheme.darkMode()) {
         Container upper = (Container)LegacySettings.readField(this, "upperChestInventory");
         Container lower = (Container)LegacySettings.readField(this, "lowerChestInventory");
         LegacyGuiLabels.draw(this, lower.getNameTranslationKey(), 8, upper.getNameTranslationKey());
         ci.cancel();
      }
   }
}
