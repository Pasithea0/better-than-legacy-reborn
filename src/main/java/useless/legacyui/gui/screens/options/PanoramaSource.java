package useless.legacyui.gui.screens.options;

import net.minecraft.core.util.helper.ITranslatable;

public enum PanoramaSource implements ITranslatable {
   LEGACY,
   BTA,
   MIXED;

   public String getTranslationKey() {
      return this.name().toLowerCase();
   }
}
