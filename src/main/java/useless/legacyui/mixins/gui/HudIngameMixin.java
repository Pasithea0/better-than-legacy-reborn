package useless.legacyui.mixins.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.container.ScreenContainerAbstract;
import net.minecraft.client.gui.hud.HudIngame;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.State;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import net.minecraft.core.player.gamemode.Gamemodes;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.gui.Draw;
import useless.legacyui.gui.PaperDoll;
import useless.legacyui.settings.LegacySettings;

@Mixin(
        value = {HudIngame.class},
        remap = false)
public class HudIngameMixin {
    @Shadow protected Minecraft mc;
    @Unique private static long legacyui$paperDollLastActive = 0L;

    @Inject(
            method = {"renderGameOverlay(FZII)V"},
            at = {@At("TAIL")})
    private void paperDoll(
            float partialTicks, boolean flag, int mouseX, int mouseY, CallbackInfo ci) {
        if (!(Boolean) LegacySettings.HIDE_HOTBAR_IN_GUIS.value
                || !(this.mc.currentScreen instanceof ScreenContainerAbstract)) {
            boolean moving =
                    this.mc.thePlayer.isSprinting()
                            || this.mc.thePlayer.isSneaking()
                            || this.mc.thePlayer.vehicle != null
                            || this.mc.thePlayer.hasNoPhysics();
            long now = System.currentTimeMillis();
            if (moving) {
                legacyui$paperDollLastActive = now;
            }

            boolean lingering =
                    (float) (now - legacyui$paperDollLastActive)
                            <= LegacySettings.getPaperDollLingerSeconds() * 1000.0F;
            if ((Boolean) LegacySettings.ENABLE_PAPER_DOLL.value
                    && (moving || lingering)
                    && GameSettings.IMMERSIVE_MODE.drawHotbar()
                    && !(Boolean) GameSettings.SHOW_DEBUG_SCREEN.value) {
                boolean clock = false;
                boolean compass = false;
                boolean rotaryCalendar = false;
                if (this.mc.thePlayer.getGamemode() == Gamemodes.CREATIVE) {
                    clock = true;
                    compass = true;
                    rotaryCalendar = true;
                } else {
                    for (int iinv = 0;
                            iinv < this.mc.thePlayer.inventory.getContainerSize();
                            iinv++) {
                        ItemStack item = this.mc.thePlayer.inventory.getItem(iinv);
                        if (item != null) {
                            if (item.itemID == Items.TOOL_CLOCK.id) {
                                clock = true;
                            }

                            if (item.itemID == Items.TOOL_COMPASS.id) {
                                compass = true;
                            }

                            if (item.itemID == Items.TOOL_CALENDAR.id) {
                                rotaryCalendar = true;
                            }
                        }
                    }
                }

                boolean drawRight = clock && (Boolean) GameSettings.TIME_IN_OVERLAY.value;
                drawRight =
                        drawRight
                                || compass
                                        && ((Boolean) GameSettings.COORDS_IN_OVERLAY.value
                                                || (Boolean)
                                                        GameSettings.DIRECTION_IN_OVERLAY.value);
                drawRight =
                        drawRight
                                || rotaryCalendar
                                        && ((Boolean) GameSettings.SEASON_IN_OVERLAY.value
                                                || (Boolean) GameSettings.WEATHER_IN_OVERLAY.value);
                PaperDoll.drawPaperDoll(drawRight, partialTicks);
            }

            GLRenderer.disableState(State.BLEND);
            GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            Draw.blockAlpha = 1.0F;
        }
    }
}
