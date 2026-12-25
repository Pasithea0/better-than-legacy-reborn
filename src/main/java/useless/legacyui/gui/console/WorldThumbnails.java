package useless.legacyui.gui.console;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texture.TextureBuffered;
import net.minecraft.core.world.save.LevelStorage;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import useless.legacyui.LegacyUI;
import useless.legacyui.mixins.console.LevelStorageBaseAccessor;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

public final class WorldThumbnails {
    public static final String FILE_NAME = "legacyui_thumbnail.png";
    public static final int WIDTH = 192;
    public static final int HEIGHT = 108;
    private static boolean captureRequested = false;
    private static final Map<String, WorldThumbnails.CachedTexture> TEXTURES = new HashMap<>();

    private WorldThumbnails() {}

    public static void requestCapture() {
        captureRequested = true;
    }

    public static void captureIfRequested(Minecraft mc) {
        if (captureRequested) {
            captureRequested = false;
            if (mc.currentWorld != null && !mc.isMultiplayerWorld()) {
                LevelStorage storage = mc.currentWorld.getLevelStorage();
                if (storage instanceof LevelStorageBaseAccessor) {
                    File directory =
                            ((LevelStorageBaseAccessor) storage).legacyui$getSaveDirectory();
                    if (directory != null && directory.isDirectory()) {
                        try {
                            int[] viewport = new int[4];
                            GL11.glGetIntegerv(2978, viewport);
                            int width = viewport[2];
                            int height = viewport[3];
                            if (width <= 0 || height <= 0) {
                                return;
                            }

                            ByteBuffer pixels = BufferUtils.createByteBuffer(width * height * 4);
                            GL11.glPixelStorei(3333, 1);
                            GL11.glReadPixels(
                                    viewport[0], viewport[1], width, height, 6408, 5121, pixels);
                            int cropHeight = Math.min(height, width * 9 / 16);
                            int cropWidth = cropHeight * 16 / 9;
                            int cropX = (width - cropWidth) / 2;
                            int cropY = (height - cropHeight) / 2;
                            BufferedImage full = new BufferedImage(cropWidth, cropHeight, 1);

                            for (int y = 0; y < cropHeight; y++) {
                                int row = cropY + cropHeight - 1 - y;

                                for (int x = 0; x < cropWidth; x++) {
                                    int index = (row * width + cropX + x) * 4;
                                    int r = pixels.get(index) & 255;
                                    int g = pixels.get(index + 1) & 255;
                                    int b = pixels.get(index + 2) & 255;
                                    full.setRGB(x, y, r << 16 | g << 8 | b);
                                }
                            }

                            BufferedImage thumbnail = new BufferedImage(192, 108, 1);
                            Graphics2D graphics = thumbnail.createGraphics();
                            graphics.setRenderingHint(
                                    RenderingHints.KEY_INTERPOLATION,
                                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                            graphics.setRenderingHint(
                                    RenderingHints.KEY_RENDERING,
                                    RenderingHints.VALUE_RENDER_QUALITY);
                            graphics.drawImage(full, 0, 0, 192, 108, null);
                            graphics.dispose();
                            ImageIO.write(
                                    thumbnail,
                                    "png",
                                    new File(directory, "legacyui_thumbnail.png"));
                        } catch (Exception var19) {
                            LegacyUI.LOGGER.warn("Couldn't save the world thumbnail", var19);
                        }
                    }
                }
            }
        }
    }

    public static File fileFor(Minecraft mc, String worldDirName) {
        return new File(
                new File(new File(mc.getMinecraftDir(), "saves"), worldDirName),
                "legacyui_thumbnail.png");
    }

    public static TextureBuffered textureFor(Minecraft mc, String worldDirName) {
        File file = fileFor(mc, worldDirName);
        if (!file.isFile()) {
            return null;
        } else {
            WorldThumbnails.CachedTexture cached = TEXTURES.get(worldDirName);
            if (cached != null && cached.lastModified == file.lastModified()) {
                return cached.texture;
            } else {
                if (cached != null) {
                    cached.texture.delete();
                }

                try {
                    BufferedImage image = ImageIO.read(file);
                    if (image == null) {
                        return null;
                    } else {
                        TextureBuffered texture = new TextureBuffered(image, false, false, false);
                        TEXTURES.put(
                                worldDirName,
                                new WorldThumbnails.CachedTexture(texture, file.lastModified()));
                        return texture;
                    }
                } catch (Exception var6) {
                    LegacyUI.LOGGER.warn(
                            "Couldn't load the world thumbnail of {}", worldDirName, var6);
                    TEXTURES.remove(worldDirName);
                    return null;
                }
            }
        }
    }

    public static void freeTextures() {
        for (WorldThumbnails.CachedTexture cached : TEXTURES.values()) {
            cached.texture.delete();
        }

        TEXTURES.clear();
    }

    private static final class CachedTexture {
        final TextureBuffered texture;
        final long lastModified;

        CachedTexture(TextureBuffered texture, long lastModified) {
            this.texture = texture;
            this.lastModified = lastModified;
        }
    }
}
