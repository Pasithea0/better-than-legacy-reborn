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
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.LegacyUI;
import useless.legacyui.helper.InventoryHelper;
import useless.legacyui.settings.LegacySettings;

@Mixin(
        value = {MapItemRenderer.class},
        remap = false)
public class MapItemRendererMixin {
    @Unique private static boolean legacyui$reportedOverlayFailure = false;

    /**
     * TAIL of renderMap runs in the middle of the first person item pass, inside the frame that
     * ItemModelMap.renderFirstPerson pushes and pops around renderMap, with the world projection
     * and the map/hand matrix still current. Nothing between here and the game loop catches
     * anything: an exception thrown from this method reaches Minecraft.onMinecraftCrash, which
     * unloads the world and drops the player to the title screen. Every step therefore has to be
     * able to fail on its own.
     */
    @Inject(
            method = {"renderMap"},
            at = {@At("TAIL")})
    private void renderInject(
            TessellatorGeneral tessellator, ItemMapSavedData mapdata, CallbackInfo ci) {
        try {
            Minecraft mc = Minecraft.getMinecraft();
            Player player = mc.thePlayer;
            if (player == null
                    || mc.font == null
                    || !(Boolean) LegacySettings.COORDS_ON_MAPS.value) {
                return;
            }
            if (player.getGamemode() != Gamemodes.CREATIVE
                    && !InventoryHelper.inInventory(
                            player.inventory.mainInventory, new ItemStack(Items.TOOL_COMPASS))) {
                return;
            }
            String label =
                    String.format(
                            "X: %s, Y: %s, Z: %s",
                            MathHelper.round(player.x),
                            MathHelper.round(player.y),
                            MathHelper.round(player.z));
            // Own the frame the offset lives in: renderMap wraps every matrix change it makes
            // the same way, and an unwrapped translate would depend on the caller popping it.
            GLRenderer.pushFrame();
            try {
                GLRenderer.modelM4f().translate(0.0F, 0.0F, -0.4F);
                mc.font
                        .render(label, 0, 0)
                        .setColor(Color.floatToIntARGB(1.0F, 1.0F, 1.0F, 1.0F))
                        .call();
            } finally {
                GLRenderer.popFrame();
            }
        } catch (RuntimeException | LinkageError e) {
            // The readout is cosmetic; skip it and let the map keep rendering.
            if (!legacyui$reportedOverlayFailure) {
                legacyui$reportedOverlayFailure = true;
                LegacyUI.LOGGER.warn(
                        "Legacy UI: skipping the map coordinate overlay: {}", e.toString());
            }
        }
    }
}
