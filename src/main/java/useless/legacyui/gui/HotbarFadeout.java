package useless.legacyui.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.renderer.GLRenderer;

import useless.legacyui.settings.LegacySettings;

/**
 * Turns the alpha value for the HUD bars that fade out while the player is idle: hotbar, health,
 * armour, oxygen and fire.
 */
public final class HotbarFadeout {
    private static final float DELAY_MILLIS = 10000.0F;
    private static final float FADE_DURATION_MILLIS = 1000.0F;
    private static int prevItem = -1;
    private static long timeHotbarLastActive = 0L;

    private HotbarFadeout() {}

    public static float alpha() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen != null) {
            return 1.0F;
        } else if (!(Boolean) LegacySettings.ENABLE_HUD_FADEOUT.value) {
            return 1.0F;
        } else {
            if (mc.thePlayer.inventory.getCurrentSlot() != prevItem) {
                timeHotbarLastActive = System.currentTimeMillis();
            }

            prevItem = mc.thePlayer.inventory.getCurrentSlot();
            long currentTime = System.currentTimeMillis();
            float fadeDelay = (Float) LegacySettings.HUD_FADEOUT_DELAY.value * DELAY_MILLIS;
            float idleTime = (float) (currentTime - timeHotbarLastActive);
            return idleTime <= fadeDelay
                    ? 1.0F
                    : Math.max(
                            1.0F - (idleTime - fadeDelay) / FADE_DURATION_MILLIS,
                            (Float) LegacySettings.HUD_FADEOUT_ALPHA.value);
        }
    }

    public static void apply(float red, float green, float blue) {
        GLRenderer.setColor4f(red, green, blue, alpha());
    }
}
