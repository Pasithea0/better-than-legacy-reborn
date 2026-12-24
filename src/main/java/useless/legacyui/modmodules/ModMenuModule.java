package useless.legacyui.modmodules;

import io.github.prospector.modmenu.api.ModMenuApi;
import java.util.function.Function;
import net.minecraft.client.gui.Screen;
import useless.legacyui.gui.screens.options.GuiOptionsPageLegacy;

public class ModMenuModule implements ModMenuApi {
   public String getModId() {
      return "legacyui";
   }

   public Function<Screen, ? extends Screen> getConfigScreenFactory() {
      return GuiOptionsPageLegacy::legacyOptionsScreen;
   }
}
