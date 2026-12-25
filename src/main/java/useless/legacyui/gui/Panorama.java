package useless.legacyui.gui;

import net.minecraft.client.gui.Screen;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.tessellator.TessellatorGeneral;

import org.lwjgl.opengl.GL11;

import useless.legacyui.gui.console.MenuScale;
import useless.legacyui.settings.LegacyPanoramaVersion;
import useless.legacyui.settings.LegacySettings;
import useless.legacyui.settings.PanoramaSource;
import useless.legacyui.settings.PanoramaTime;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Owns the panorama/main-menu background: session picking, scrolling and fade state, and the
 * background draw calls.
 */
public final class Panorama {
    private static float lastOffset = -1.0F;
    private static int scrollsCompleted = 0;
    private static long fadeTime = 0L;
    private static long prevTime = -1L;
    private static boolean changedPano = false;
    private static final int BTA_PANO_COUNT = 9;
    public static String currentPano = null;
    private static final Random random = new Random();
    private static boolean night = random.nextBoolean();

    private Panorama() {}

    /**
     * Registers the panorama option change hooks. Called once from the mod entrypoint so the
     * settings package stays free of any GUI dependency.
     */
    public static void installPanoramaHooks() {
        LegacySettings.PANORAMA_SOURCE.addOnChangeCallback((mc, option) -> pickPanorama());
        LegacySettings.LEGACY_PANORAMA_VERSION.addOnChangeCallback((mc, option) -> pickPanorama());
        LegacySettings.LEGACY_PANORAMA_TIME.addOnChangeCallback((mc, option) -> pickPanorama());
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
        LegacyPanoramaVersion version =
                (LegacyPanoramaVersion) LegacySettings.LEGACY_PANORAMA_VERSION.value;
        PanoramaTime time = (PanoramaTime) LegacySettings.LEGACY_PANORAMA_TIME.value;
        boolean useNight = time == PanoramaTime.NIGHT || time == PanoramaTime.RANDOM && night;

        for (LegacyPanoramaVersion v : LegacyPanoramaVersion.values()) {
            if (v != LegacyPanoramaVersion.RANDOM
                    && (version == LegacyPanoramaVersion.RANDOM || v == version)) {
                legacy.add(
                        "/assets/legacyui/panoramas/legacy/"
                                + v.getTranslationKey()
                                + (useNight ? "_night.png" : "_day.png"));
            }
        }

        PanoramaSource source = (PanoramaSource) LegacySettings.PANORAMA_SOURCE.value;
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
        Draw.mc.mainMenuBackground.draw();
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
        float screenAspectRatio = (float) gui.width / (float) gui.height;
        float finalAspectRatio = (float) gui.width / 820.0F / ((float) gui.height / 144.0F);
        Draw.mc.textureManager.loadTexture(currentPano).bind();
        GL11.glTexParameteri(3553, 10243, 33071);
        GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        tessellator.startDrawingQuads();
        float brightness = (Float) LegacySettings.MAIN_MENU_BRIGHTNESS.value;
        int scrollLength = 1000 * ((Integer) LegacySettings.PANORAMA_SCROLL_LENGTH.value + 1) * 15;
        float offset =
                (float) (System.currentTimeMillis() % (long) scrollLength) / (float) scrollLength;
        if (lastOffset == -1.0F) {
            lastOffset = offset;
        }

        if (offset < lastOffset && LegacySettings.PANORAMA_SOURCE.value == PanoramaSource.MIXED) {
            scrollsCompleted++;
        }

        if (scrollsCompleted > 0) {
            fadeTime += deltaTime;
            float fadeFactor = Math.abs((500.0F - (float) fadeTime) / 500.0F);
            tessellator.setColor4f(
                    brightness * fadeFactor,
                    brightness * fadeFactor,
                    brightness * fadeFactor,
                    1.0F);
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
            tessellator.addVertexWithUV(
                    0.0,
                    (double) gui.height,
                    0.0,
                    (double) (0.5F + offset - finalAspectRatio / 2.0F),
                    1.0);
            tessellator.addVertexWithUV(
                    (double) gui.width,
                    (double) gui.height,
                    0.0,
                    (double) (0.5F + offset + finalAspectRatio / 2.0F),
                    1.0);
            tessellator.addVertexWithUV(
                    (double) gui.width,
                    0.0,
                    0.0,
                    (double) (0.5F + offset + finalAspectRatio / 2.0F),
                    0.0);
            tessellator.addVertexWithUV(
                    0.0, 0.0, 0.0, (double) (0.5F + offset - finalAspectRatio / 2.0F), 0.0);
        } else {
            tessellator.addVertexWithUV(
                    0.0, (double) gui.height, 0.0, 0.0, (double) (0.5F + 0.5F / finalAspectRatio));
            tessellator.addVertexWithUV(
                    (double) gui.width,
                    (double) gui.height,
                    0.0,
                    1.0,
                    (double) (0.5F + 0.5F / finalAspectRatio));
            tessellator.addVertexWithUV(
                    (double) gui.width, 0.0, 0.0, 1.0, (double) (0.5F - 0.5F / finalAspectRatio));
            tessellator.addVertexWithUV(
                    0.0, 0.0, 0.0, 0.0, (double) (0.5F - 0.5F / finalAspectRatio));
        }

        tessellator.draw();
        GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }
}
