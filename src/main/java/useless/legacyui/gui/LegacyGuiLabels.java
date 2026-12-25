package useless.legacyui.gui;

import net.minecraft.client.gui.Screen;
import net.minecraft.core.lang.I18n;
import useless.legacyui.settings.LegacySettings;

/**
 * Shared label drawing for the dark-mode container screen mixins: the title row at the
 * screen's own x offset, the inventory row measured from the screen's ySize.
 */
public final class LegacyGuiLabels {
   private LegacyGuiLabels() {
   }

   public static void draw(Screen screen, String titleKey, int titleX, String inventoryKey) {
      I18n i18n = I18n.getInstance();
      int color = LegacyTheme.textColor();
      screen.drawStringNoShadow(screen.fontRenderer, i18n.translateKey(titleKey), titleX, 6, color);
      screen.drawStringNoShadow(
         screen.fontRenderer, i18n.translateKey(inventoryKey), 8, LegacySettings.readYSize(screen) - 96 + 2, color
      );
   }
}
