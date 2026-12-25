package useless.legacyui.gui.console;

import net.minecraft.client.gui.Screen;
import net.minecraft.client.input.controller.Button;
import net.minecraft.client.input.controller.ControllerInput;
import net.minecraft.client.render.renderer.BlendFactor;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.State;
import net.minecraft.client.sound.SoundCategoryHelper;
import net.minecraft.client.sound.SoundEngine;
import net.minecraft.core.sound.SoundCategory;

import org.lwjgl.opengl.GL11;

import useless.legacyui.LegacyUI;
import useless.legacyui.gui.Draw;
import useless.legacyui.settings.IntroSong;
import useless.legacyui.settings.LegacySettings;

import java.net.URL;

public class GuiLegacyIntro extends Screen {
    private static final String PATH = "/assets/legacyui/textures/gui/intro/";
    private static final String BACKGROUND = "/assets/legacyui/textures/gui/intro/white.png";
    private static final String[] LOGOS = new String[] {"eula", "microsoft", "mojang", "4j"};
    private static final float LOGO_DURATION = 2600.0F;
    private static final float FADE_IN = 0.1F;
    private static final float FADE_OUT = 0.1F;
    private static final String MUSIC_PATH = "/assets/legacyui/music/";
    public static boolean played = false;
    private final Screen next;
    private long startTime = -1L;
    private boolean finished = false;
    private boolean musicStarted = false;

    public GuiLegacyIntro(Screen next) {
        this.next = next;
    }

    public void render(int mouseX, int mouseY, float partialTick) {
        if (this.startTime == -1L) {
            this.startTime = System.currentTimeMillis();
        }

        if (!this.musicStarted) {
            this.startMusic();
        }

        float timer = (float) (System.currentTimeMillis() - this.startTime) / 2600.0F;
        if (timer >= (float) LOGOS.length) {
            this.finish();
        } else {
            GLRenderer.disableState(State.DEPTH_TEST);
            GLRenderer.enableState(State.BLEND);
            GLRenderer.setBlendFunc(BlendFactor.SRC_ALPHA, BlendFactor.ONE_MINUS_SRC_ALPHA);
            GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.bind("/assets/legacyui/textures/gui/intro/white.png");
            Draw.drawTexturedStretched(
                    this,
                    0.0,
                    0.0,
                    (double) this.width,
                    (double) this.height,
                    0.0,
                    0.0,
                    1.0,
                    1.0,
                    1.0);
            int index = (int) timer;
            float left = (float) (index + 1) - timer;
            float alpha;
            if (left <= 0.1F) {
                alpha = left / 0.1F;
            } else if (left > 0.9F) {
                alpha = (1.0F - left) / 0.1F;
            } else {
                alpha = 1.0F;
            }

            GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, Math.max(0.0F, Math.min(1.0F, alpha)));
            this.bind("/assets/legacyui/textures/gui/intro/" + LOGOS[index] + ".png");
            double logoWidth = (double) this.height * 16.0 / 9.0;
            Draw.drawTexturedStretched(
                    this,
                    ((double) this.width - logoWidth) / 2.0,
                    0.0,
                    logoWidth,
                    (double) this.height,
                    0.0,
                    0.0,
                    1.0,
                    1.0,
                    1.0);
            GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    private void startMusic() {
        if (!(Boolean) LegacySettings.ENABLE_INTRO_MUSIC.value) {
            this.musicStarted = true;
        } else {
            try {
                Object soundSystem = SoundEngine.class.getMethod("getSoundSystem").invoke(null);
                if (soundSystem == null) {
                    return;
                }

                this.musicStarted = true;
                float volume = SoundCategoryHelper.getEffectiveVolume(SoundCategory.MUSIC);
                String file = ((IntroSong) LegacySettings.INTRO_SONG.value).file;
                URL url = GuiLegacyIntro.class.getResource("/assets/legacyui/music/" + file);
                if (volume <= 0.0F || url == null) {
                    return;
                }

                Class<?> type = soundSystem.getClass();
                type.getMethod("stop", String.class).invoke(soundSystem, "BgMusic");
                type.getMethod(
                                "backgroundMusic",
                                String.class,
                                URL.class,
                                String.class,
                                boolean.class)
                        .invoke(soundSystem, "BgMusic", url, file, false);
                type.getMethod("setVolume", String.class, float.class)
                        .invoke(soundSystem, "BgMusic", volume);
                type.getMethod("play", String.class).invoke(soundSystem, "BgMusic");
            } catch (Exception var6) {
                this.musicStarted = true;
                LegacyUI.LOGGER.warn("Could not play the intro music", var6);
            }
        }
    }

    private void bind(String texture) {
        this.mc.textureManager.loadTexture(texture).bind();
        GL11.glTexParameteri(3553, 10241, 9729);
        GL11.glTexParameteri(3553, 10240, 9729);
        GL11.glTexParameteri(3553, 10242, 33071);
        GL11.glTexParameteri(3553, 10243, 33071);
    }

    private void finish() {
        if (!this.finished) {
            this.finished = true;
            played = true;
            this.mc.displayScreen(this.next);
        }
    }

    public void keyPressed(char eventCharacter, int eventKey, int mx, int my) {
        this.finish();
    }

    public void mouseClicked(int x, int y, int button) {
        this.finish();
    }

    public void guiSpecificControllerInput(ControllerInput controller) {
        if (controller.buttonA.pressedThisFrame()
                || controller.buttonB.pressedThisFrame()
                || controller.buttonStart.pressedThisFrame()) {
            for (Button button : controller.buttons) {
                if (button.isPressed()) {
                    button.cancelButtonPress();
                }
            }

            this.finish();
        }
    }

    public void drawControllerCursor() {}

    public void playControllerButtonSound(ControllerInput controller) {}
}
