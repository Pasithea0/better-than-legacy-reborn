package useless.legacyui.gui.screens.options;

import net.minecraft.core.util.helper.ITranslatable;

public enum PanoramaTime implements ITranslatable {
   RANDOM,
   DAY,
   NIGHT;

   public String getTranslationKey() {
      return this.name().toLowerCase();
   }
}
