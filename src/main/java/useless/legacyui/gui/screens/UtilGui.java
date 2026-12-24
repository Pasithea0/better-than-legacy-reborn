package useless.legacyui.gui.screens;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.render.EntityRendererDispatcher;
import net.minecraft.client.render.Lighting;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.State;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.vehicle.EntityBoat;
import net.minecraft.core.entity.vehicle.EntityMinecart;
import org.lwjgl.opengl.GL11;
import useless.legacyui.gui.console.MenuScale;
import useless.legacyui.gui.console.SharpText;
import useless.legacyui.gui.screens.options.LegacyPanoramaVersion;
import useless.legacyui.gui.screens.options.PanoramaSource;
import useless.legacyui.gui.screens.options.PanoramaTime;
import useless.legacyui.settings.LegacySettings;

public class UtilGui {
   public static Minecraft mc = Minecraft.getMinecraft();
   public static final int tabScrollRepeatDelay = 166;
   public static final int tabScrollInitialDelay = 150;
   public static final int verticalScrollRepeatDelay = 166;
   public static final int verticalScrollInitialDelay = 150;
   public static final int repeatCraftDelay = 100;
   public static final int initialCraftDelay = 300;
   public static float blockAlpha = 1.0F;
   private static float lastOffset = -1.0F;
   private static int scrollsCompleted = 0;
   private static long fadeTime = 0L;
   private static long prevTime = -1L;
   private static boolean changedPano = false;
   private static final int BTA_PANO_COUNT = 9;
   public static String currentPano = null;
   private static final Random random = new Random();
   private static boolean night = random.nextBoolean();
   public static boolean hidePaperDollLegs = false;
   public static boolean drawingPaperDoll = false;
   private static int prevItem = -1;
   private static long timeHotbarLastActive = 0L;

   public static void drawTexturedModalRect(Gui gui, double x, double y, double u, double v, double width, double height, double scale) {
      TessellatorGeneral tessellator = GLRenderer.getTessellator();
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(x + 0.0, y + height, (double)gui.zLevel, (u + 0.0) * scale, (v + height) * scale);
      tessellator.addVertexWithUV(x + width, y + height, (double)gui.zLevel, (u + width) * scale, (v + height) * scale);
      tessellator.addVertexWithUV(x + width, y + 0.0, (double)gui.zLevel, (u + width) * scale, (v + 0.0) * scale);
      tessellator.addVertexWithUV(x + 0.0, y + 0.0, (double)gui.zLevel, (u + 0.0) * scale, (v + 0.0) * scale);
      tessellator.draw();
   }

   public static void drawTexturedStretched(
      Gui gui, double x, double y, double width, double height, double u, double v, double uWidth, double vHeight, double scale
   ) {
      if (!(width <= 0.0) && !(height <= 0.0)) {
         TessellatorGeneral tessellator = GLRenderer.getTessellator();
         tessellator.startDrawingQuads();
         tessellator.addVertexWithUV(x, y + height, (double)gui.zLevel, u * scale, (v + vHeight) * scale);
         tessellator.addVertexWithUV(x + width, y + height, (double)gui.zLevel, (u + uWidth) * scale, (v + vHeight) * scale);
         tessellator.addVertexWithUV(x + width, y, (double)gui.zLevel, (u + uWidth) * scale, v * scale);
         tessellator.addVertexWithUV(x, y, (double)gui.zLevel, u * scale, v * scale);
         tessellator.draw();
      }
   }

   public static void drawNineSlice(Gui gui, int x, int y, int width, int height, int u, int v, int uWidth, int vHeight, int corner, double scale) {
      if (SharpText.active) {
         drawNineSliceInset(gui, x, y, width, height, u, v, uWidth, vHeight, corner, scale, 0.25);
      } else {
         drawNineSliceInset(gui, x, y, width, height, u, v, uWidth, vHeight, corner, scale, 0.0);
      }
   }

   private static void drawNineSliceInset(
      Gui gui, int x, int y, int width, int height, int u0, int v0, int uWidth0, int vHeight0, int corner, double scale, double inset
   ) {
      double u = (double)u0 + inset;
      double v = (double)v0 + inset;
      double uWidth = (double)uWidth0 - 2.0 * inset;
      double vHeight = (double)vHeight0 - 2.0 * inset;
      int c = Math.min(corner, Math.min(width, height) / 2);
      int innerW = width - 2 * c;
      int innerH = height - 2 * c;
      double innerU = uWidth - (double)(2 * corner);
      double innerV = vHeight - (double)(2 * corner);
      double right = u + uWidth - (double)corner;
      double bottom = v + vHeight - (double)corner;
      drawTexturedStretched(gui, (double)x, (double)y, (double)c, (double)c, u, v, (double)c, (double)c, scale);
      drawTexturedStretched(gui, (double)(x + c), (double)y, (double)innerW, (double)c, u + (double)corner, v, innerU, (double)c, scale);
      drawTexturedStretched(gui, (double)(x + width - c), (double)y, (double)c, (double)c, right + (double)corner - (double)c, v, (double)c, (double)c, scale);
      drawTexturedStretched(gui, (double)x, (double)(y + c), (double)c, (double)innerH, u, v + (double)corner, (double)c, innerV, scale);
      drawTexturedStretched(
         gui, (double)(x + c), (double)(y + c), (double)innerW, (double)innerH, u + (double)corner, v + (double)corner, innerU, innerV, scale
      );
      drawTexturedStretched(
         gui,
         (double)(x + width - c),
         (double)(y + c),
         (double)c,
         (double)innerH,
         right + (double)corner - (double)c,
         v + (double)corner,
         (double)c,
         innerV,
         scale
      );
      drawTexturedStretched(gui, (double)x, (double)(y + height - c), (double)c, (double)c, u, bottom + (double)corner - (double)c, (double)c, (double)c, scale);
      drawTexturedStretched(
         gui,
         (double)(x + c),
         (double)(y + height - c),
         (double)innerW,
         (double)c,
         u + (double)corner,
         bottom + (double)corner - (double)c,
         innerU,
         (double)c,
         scale
      );
      drawTexturedStretched(
         gui,
         (double)(x + width - c),
         (double)(y + height - c),
         (double)c,
         (double)c,
         right + (double)corner - (double)c,
         bottom + (double)corner - (double)c,
         (double)c,
         (double)c,
         scale
      );
   }

   public static void newPanoramaSession() {
      night = random.nextBoolean();
      pickPanorama();
   }

   public static void pickPanorama() {
      List<String> bta = new ArrayList<>();

      for (int i = 0; i < 9; i++) {
         bta.add("/assets/legacyui/panoramas/pn_" + i + ".png");
      }

      List<String> legacy = new ArrayList<>();
      LegacyPanoramaVersion version = (LegacyPanoramaVersion)LegacySettings.LEGACY_PANORAMA_VERSION.value;
      PanoramaTime time = (PanoramaTime)LegacySettings.LEGACY_PANORAMA_TIME.value;
      boolean useNight = time == PanoramaTime.NIGHT || time == PanoramaTime.RANDOM && night;

      for (LegacyPanoramaVersion v : LegacyPanoramaVersion.values()) {
         if (v != LegacyPanoramaVersion.RANDOM && (version == LegacyPanoramaVersion.RANDOM || v == version)) {
            legacy.add("/assets/legacyui/panoramas/legacy/" + v.getTranslationKey() + (useNight ? "_night.png" : "_day.png"));
         }
      }

      PanoramaSource source = (PanoramaSource)LegacySettings.PANORAMA_SOURCE.value;
      if (source != PanoramaSource.MIXED) {
         List<String> candidates = source == PanoramaSource.LEGACY ? legacy : bta;
         if (candidates.size() > 1) {
            candidates.remove(currentPano);
         }

         currentPano = candidates.get(random.nextInt(candidates.size()));
      } else {
         bta.remove(currentPano);
         legacy.remove(currentPano);
         boolean useLegacy = bta.isEmpty() || !legacy.isEmpty() && random.nextBoolean();
         List<String> candidates = useLegacy ? legacy : bta;
         currentPano = candidates.get(random.nextInt(candidates.size()));
      }
   }

   public static void drawMainMenuBackground(Screen gui) {
      float scale = MenuScale.isScaled(gui) ? MenuScale.get(gui) : 1.0F;
      GLRenderer.pushFrame();
      GLRenderer.modelM4f().scale(1.0F / scale, 1.0F / scale, 1.0F);
      mc.mainMenuBackground.draw();
      GLRenderer.popFrame();
   }

   public static void drawPanorama(Screen gui) {
      if (prevTime == -1L) {
         prevTime = System.currentTimeMillis();
      }

      long deltaTime = System.currentTimeMillis() - prevTime;
      prevTime = System.currentTimeMillis();
      TessellatorGeneral tessellator = GLRenderer.getTessellator();
      float imageWidth = 820.0F;
      float imageHeight = 144.0F;
      float imageAspectRatio = 5.6944447F;
      float screenAspectRatio = (float)gui.width / (float)gui.height;
      float finalAspectRatio = (float)gui.width / 820.0F / ((float)gui.height / 144.0F);
      mc.textureManager.loadTexture(currentPano).bind();
      GL11.glTexParameteri(3553, 10243, 33071);
      GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      tessellator.startDrawingQuads();
      float brightness = (Float)LegacySettings.MAIN_MENU_BRIGHTNESS.value;
      int scrollLength = 1000 * ((Integer)LegacySettings.PANORAMA_SCROLL_LENGTH.value + 1) * 15;
      float offset = (float)(System.currentTimeMillis() % (long)scrollLength) / (float)scrollLength;
      if (lastOffset == -1.0F) {
         lastOffset = offset;
      }

      if (offset < lastOffset && LegacySettings.PANORAMA_SOURCE.value == PanoramaSource.MIXED) {
         scrollsCompleted++;
      }

      if (scrollsCompleted > 0) {
         fadeTime += deltaTime;
         float fadeFactor = Math.abs((500.0F - (float)fadeTime) / 500.0F);
         tessellator.setColor4f(brightness * fadeFactor, brightness * fadeFactor, brightness * fadeFactor, 1.0F);
         if (500L <= fadeTime && fadeTime < 1000L) {
            if (!changedPano) {
               changedPano = true;
               pickPanorama();
            }
         } else if (fadeTime >= 1000L) {
            changedPano = false;
            scrollsCompleted = 0;
            fadeTime = 0L;
         }
      } else {
         tessellator.setColor4f(brightness, brightness, brightness, 1.0F);
      }

      lastOffset = offset;
      if (screenAspectRatio < 5.6944447F) {
         tessellator.addVertexWithUV(0.0, (double)gui.height, 0.0, (double)(0.5F + offset - finalAspectRatio / 2.0F), 1.0);
         tessellator.addVertexWithUV((double)gui.width, (double)gui.height, 0.0, (double)(0.5F + offset + finalAspectRatio / 2.0F), 1.0);
         tessellator.addVertexWithUV((double)gui.width, 0.0, 0.0, (double)(0.5F + offset + finalAspectRatio / 2.0F), 0.0);
         tessellator.addVertexWithUV(0.0, 0.0, 0.0, (double)(0.5F + offset - finalAspectRatio / 2.0F), 0.0);
      } else {
         tessellator.addVertexWithUV(0.0, (double)gui.height, 0.0, 0.0, (double)(0.5F + 0.5F / finalAspectRatio));
         tessellator.addVertexWithUV((double)gui.width, (double)gui.height, 0.0, 1.0, (double)(0.5F + 0.5F / finalAspectRatio));
         tessellator.addVertexWithUV((double)gui.width, 0.0, 0.0, 1.0, (double)(0.5F - 0.5F / finalAspectRatio));
         tessellator.addVertexWithUV(0.0, 0.0, 0.0, 0.0, (double)(0.5F - 0.5F / finalAspectRatio));
      }

      tessellator.draw();
      GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public static void drawPaperDoll(boolean drawRight, float partialTicks) {
      if (EntityRendererDispatcher.instance.textureManager != null) {
         GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GLRenderer.enableState(State.DEPTH_TEST);
         GLRenderer.pushFrame();
         int width = mc.resolution.getScaledWidthScreenCoords();
         float scale = LegacySettings.getPaperDollScale();
         float x = 15.0F + 15.0F * scale;
         float xOff = drawRight ? (float)width - x : x;
         float yOff = (float)(mc.thePlayer.isSneaking() ? 10 : 15) + 54.0F * scale;
         GLRenderer.modelM4f().translate(xOff, yOff, 0.0F);
         float f1 = 30.0F * scale;
         GLRenderer.modelM4f().scale(-f1, f1, f1);
         GLRenderer.modelM4f().rotate((float)Math.toRadians(180.0), 0.0F, 0.0F, 1.0F);
         float oYawOff = mc.thePlayer.yBodyRot;
         float oYawOffO = mc.thePlayer.yBodyRotO;
         float oYRot = mc.thePlayer.yRot;
         float oYRotO = mc.thePlayer.yRotO;
         float oXRot = mc.thePlayer.xRot;
         float oXRotO = mc.thePlayer.xRotO;
         Lighting.enableLight();
         float bodyYaw = oYawOffO + (oYawOff - oYawOffO) * partialTicks;
         float headYaw = oYRotO + (oYRot - oYRotO) * partialTicks;
         float headOffset = (headYaw - bodyYaw) % 360.0F;
         if (headOffset > 180.0F) {
            headOffset -= 360.0F;
         }

         if (headOffset < -180.0F) {
            headOffset += 360.0F;
         }

         float pitch = (Boolean)LegacySettings.PAPER_DOLL_NO_PITCH.value ? 0.0F : oXRotO + (oXRot - oXRotO) * partialTicks;
         mc.thePlayer.yBodyRot = mc.thePlayer.yBodyRotO = drawRight ? 15.0F : -15.0F;
         mc.thePlayer.yRot = mc.thePlayer.yRotO = mc.thePlayer.yBodyRot + headOffset;
         mc.thePlayer.xRot = mc.thePlayer.xRotO = pitch;
         mc.thePlayer.entityBrightness = 1.0F;
         GLRenderer.modelM4f().translate(0.0F, mc.thePlayer.heightOffset, 0.0F);
         EntityRendererDispatcher.instance.viewLerpYaw = 180.0F;
         hidePaperDollLegs = mc.thePlayer.vehicle instanceof EntityMinecart || mc.thePlayer.vehicle instanceof EntityBoat;

         try {
            EntityRendererDispatcher.instance.renderEntityWithPosYaw(GLRenderer.getTessellator(), mc.thePlayer, 0.0, 0.0, 0.0, 0.0F, 1.0F);
         } finally {
            hidePaperDollLegs = false;
         }

         mc.thePlayer.entityBrightness = 0.0F;
         if (mc.thePlayer.vehicle instanceof Entity) {
            drawPaperDollVehicle((Entity)mc.thePlayer.vehicle, mc.thePlayer.yBodyRot);
         }

         mc.thePlayer.yBodyRot = oYawOff;
         mc.thePlayer.yBodyRotO = oYawOffO;
         mc.thePlayer.yRot = oYRot;
         mc.thePlayer.yRotO = oYRotO;
         mc.thePlayer.xRot = oXRot;
         mc.thePlayer.xRotO = oXRotO;
         GLRenderer.popFrame();
         Lighting.disable();
      }
   }

   private static void drawPaperDollVehicle(Entity vehicle, float yaw) {
      float oYRot = vehicle.yRot;
      float oYRotO = vehicle.yRotO;
      float oBrightness = vehicle.entityBrightness;
      float oBodyRot = 0.0F;
      float oBodyRotO = 0.0F;
      if (vehicle instanceof Mob mob) {
         oBodyRot = mob.yBodyRot;
         oBodyRotO = mob.yBodyRotO;
         mob.yBodyRot = yaw;
         mob.yBodyRotO = yaw;
      }

      vehicle.entityBrightness = 1.0F;
      float vehicleYaw = !(vehicle instanceof EntityMinecart) && !(vehicle instanceof EntityBoat) ? yaw : yaw + 90.0F;
      vehicle.yRot = vehicleYaw;
      vehicle.yRotO = vehicleYaw;
      drawingPaperDoll = true;

      try {
         EntityRendererDispatcher.instance.renderEntityWithPosYaw(GLRenderer.getTessellator(), vehicle, 0.0, vehicle.y - mc.thePlayer.y, 0.0, vehicleYaw, 1.0F);
      } finally {
         drawingPaperDoll = false;
      }

      vehicle.entityBrightness = oBrightness;
      vehicle.yRot = oYRot;
      vehicle.yRotO = oYRotO;
      if (vehicle instanceof Mob) {
         ((Mob)vehicle).yBodyRot = oBodyRot;
         ((Mob)vehicle).yBodyRotO = oBodyRotO;
      }
   }

   public static float getHotbarAlpha() {
      if (mc.currentScreen != null) {
         return 1.0F;
      } else if (!(Boolean)LegacySettings.ENABLE_HUD_FADEOUT.value) {
         return 1.0F;
      } else {
         if (mc.thePlayer.inventory.getCurrentSlot() != prevItem) {
            timeHotbarLastActive = System.currentTimeMillis();
         }

         prevItem = mc.thePlayer.inventory.getCurrentSlot();
         long currentTime = System.currentTimeMillis();
         return (float)(currentTime - timeHotbarLastActive) <= (Float)LegacySettings.HUD_FADEOUT_DELAY.value * 10000.0F
            ? 1.0F
            : Math.max(
               1.0F - ((float)(currentTime - timeHotbarLastActive) - (Float)LegacySettings.HUD_FADEOUT_DELAY.value * 10000.0F) / 1000.0F,
               (Float)LegacySettings.HUD_FADEOUT_ALPHA.value
            );
      }
   }
}
