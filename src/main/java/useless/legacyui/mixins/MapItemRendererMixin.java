package useless.legacyui.mixins;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.MapItemRenderer;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import net.minecraft.core.player.gamemode.Gamemodes;
import net.minecraft.core.util.helper.Color;
import net.minecraft.core.util.helper.MathHelper;
import net.minecraft.core.world.saveddata.maps.ItemMapSavedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import useless.legacyui.helper.InventoryHelper;
import useless.legacyui.settings.LegacySettings;

@Mixin(
   value = {MapItemRenderer.class},
   remap = false
)
public class MapItemRendererMixin {
   @Inject(
      method = {"renderMap"},
      at = {@At("TAIL")}
   )
   private void renderInject(TessellatorGeneral tessellator, ItemMapSavedData mapdata, CallbackInfo ci) {
      Minecraft mc = Minecraft.getMinecraft();
      Player player = mc.thePlayer;
      if ((Boolean)LegacySettings.COORDS_ON_MAPS.value
         && (InventoryHelper.inInventory(player.inventory.mainInventory, new ItemStack(Items.TOOL_COMPASS)) || player.getGamemode() == Gamemodes.CREATIVE)) {
         GLRenderer.modelM4f().translate(0.0F, 0.0F, -0.4F);
         mc.font
            .render(String.format("X: %s, Y: %s, Z: %s", MathHelper.round(player.x), MathHelper.round(player.y), MathHelper.round(player.z)), 0, 0)
            .setColor(Color.floatToIntARGB(1.0F, 1.0F, 1.0F, 1.0F))
            .call();
      }
   }
}
