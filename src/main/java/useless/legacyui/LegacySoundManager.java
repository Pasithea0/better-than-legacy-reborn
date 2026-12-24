package useless.legacyui;

import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sound.SoundEngine;
import net.minecraft.core.sound.SoundCategory;
import useless.legacyui.settings.LegacySettings;

public class LegacySoundManager {
   public static Random rand = new Random();
   public static Minecraft mc = Minecraft.getMinecraft();
   public static SoundEngine sndManager;
   public static float volume = 1.0F;

   public static float getPitch(boolean randomPitch) {
      return randomPitch && (Boolean)LegacySettings.USE_RANDOM_PITCH.value ? 1.0F + (rand.nextFloat() - 0.5F) / 16.0F : 1.0F;
   }

   static {
      sndManager = mc.sndManager;
   }

   public static class play {
      public static void press(boolean randomPitch) {
         LegacySoundManager.sndManager.playSound("ui.ui_click", SoundCategory.GUI_SOUNDS, LegacySoundManager.volume, LegacySoundManager.getPitch(randomPitch));
      }

      public static void back(boolean randomPitch) {
         LegacySoundManager.sndManager.playSound("ui.ui_back", SoundCategory.GUI_SOUNDS, LegacySoundManager.volume, LegacySoundManager.getPitch(randomPitch));
      }

      public static void craft(boolean randomPitch) {
         LegacySoundManager.sndManager
            .playSound("ui.crafting_made", SoundCategory.GUI_SOUNDS, LegacySoundManager.volume, LegacySoundManager.getPitch(randomPitch));
      }

      public static void craftfail(boolean randomPitch) {
         LegacySoundManager.sndManager
            .playSound("ui.crafting_fail", SoundCategory.GUI_SOUNDS, LegacySoundManager.volume, LegacySoundManager.getPitch(randomPitch));
      }

      public static void focus(boolean randomPitch) {
         LegacySoundManager.sndManager.playSound("ui.ui_focus", SoundCategory.GUI_SOUNDS, LegacySoundManager.volume, LegacySoundManager.getPitch(randomPitch));
      }

      public static void scroll(boolean randomPitch) {
         LegacySoundManager.sndManager.playSound("ui.ui_scroll", SoundCategory.GUI_SOUNDS, LegacySoundManager.volume, LegacySoundManager.getPitch(randomPitch));
      }
   }
}
