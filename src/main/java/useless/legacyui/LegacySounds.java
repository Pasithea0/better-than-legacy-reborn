package useless.legacyui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.sound.SoundEngine;
import net.minecraft.core.sound.SoundCategory;

import useless.legacyui.settings.LegacySettings;

import java.util.Random;

/**
 * Plays the legacy GUI sounds ({@code ui.*}) with the legacy volume and pitch rules.
 *
 * <p>The {@link SoundEngine} is not valid for the whole game lifetime: BTA creates it in {@code
 * Minecraft.startGame()} and swaps in a new one in {@code forceReload()} after a language or
 * resource pack reload. A cached engine reference is therefore null before the game starts and
 * points at a discarded engine after a reload, so the engine is resolved from {@link
 * Minecraft#sndManager} on every call. When no engine is available yet the call is a silent no-op
 * instead of throwing.
 */
public class LegacySounds {
    private static final Random rand = new Random();
    private static float volume = 1.0F;

    private LegacySounds() {}

    public static void setVolume(float newVolume) {
        volume = newVolume;
    }

    private static float getPitch(boolean randomPitch) {
        return randomPitch && (Boolean) LegacySettings.USE_RANDOM_PITCH.value
                ? 1.0F + (rand.nextFloat() - 0.5F) / 16.0F
                : 1.0F;
    }

    private static void play(String sound, boolean randomPitch) {
        SoundEngine sndManager = Minecraft.getMinecraft().sndManager;
        if (sndManager == null) {
            return;
        }

        sndManager.playSound(sound, SoundCategory.GUI_SOUNDS, volume, getPitch(randomPitch));
    }

    public static void press(boolean randomPitch) {
        play("ui.ui_click", randomPitch);
    }

    public static void back(boolean randomPitch) {
        play("ui.ui_back", randomPitch);
    }

    public static void craft(boolean randomPitch) {
        play("ui.crafting_made", randomPitch);
    }

    public static void craftFail(boolean randomPitch) {
        play("ui.crafting_fail", randomPitch);
    }

    public static void focus(boolean randomPitch) {
        play("ui.ui_focus", randomPitch);
    }

    public static void scroll(boolean randomPitch) {
        play("ui.ui_scroll", randomPitch);
    }
}
