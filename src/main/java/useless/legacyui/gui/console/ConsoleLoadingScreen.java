package useless.legacyui.gui.console;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.State;
import net.minecraft.client.render.tessellator.TessellatorGeneral;

import useless.legacyui.gui.Panorama;
import useless.legacyui.settings.LegacySettings;

import java.util.ArrayList;
import java.util.List;

public final class ConsoleLoadingScreen {
    private static final Gui GUI = new Gui();
    private static final int BAR_WIDTH = 320;
    private static final int BAR_HEIGHT = 10;
    private static final int TIP_MAX_WIDTH = 300;
    private static Screen panoramaScreen;

    private ConsoleLoadingScreen() {}

    public static void render(
            Minecraft mc,
            String title,
            String stage,
            String tip,
            int progress,
            String backgroundPath) {
        mc.renderer.beginRenderGame(1.0F);
        int width = mc.resolution.getScaledWidthScreenCoords();
        int height = mc.resolution.getScaledHeightScreenCoords();
        GLRenderer.disableState(State.DEPTH_TEST);
        GLRenderer.projectionM4f()
                .identity()
                .ortho(
                        0.0F,
                        (float) mc.resolution.getExactScaledWidthScreenCoords(),
                        (float) mc.resolution.getExactScaledHeightScreenCoords(),
                        0.0F,
                        100.0F,
                        300.0F);
        GLRenderer.viewM4f().identity().translate(0.0F, 0.0F, -200.0F);
        GLRenderer.modelM4f().identity();
        drawBackground(mc, width, height, backgroundPath);
        if (title != null && !title.isEmpty()) {
            GLRenderer.pushFrame();
            GLRenderer.modelM4f()
                    .translate((float) width / 2.0F, (float) height / 2.0F - 30.0F, 0.0F);
            GLRenderer.modelM4f().scale(2.0F, 2.0F, 1.0F);
            mc.font.renderCentered(title, 0, 0).setShadow().call();
            GLRenderer.popFrame();
        }

        int barWidth = Math.min(320, width - 20);
        int barX = (width - barWidth) / 2;
        int barY = height / 2 + 15;
        if (stage != null && !stage.isEmpty()) {
            mc.font.render(stage, barX + 1, barY - 11).setShadow().setColor(14737632).call();
        }

        if (progress >= 0) {
            GUI.drawRect(barX, barY, barX + barWidth, barY + 10, -9737365);
            int fill = Math.round((float) ((barWidth - 2) * Math.min(100, progress)) / 100.0F);
            if (fill > 0) {
                GUI.drawRect(barX + 1, barY + 1, barX + 1 + fill, barY + 10 - 1, -16711936);
            }
        }

        if (tip != null && !tip.isEmpty()) {
            List<String> lines = wrap(mc, tip, Math.min(300, width - 40));
            int boxWidth = Math.min(300, width - 40) + 16;
            int boxHeight = lines.size() * 10 + 12;
            int boxX = (width - boxWidth) / 2;
            int spaceTop = barY + 10 + 8;
            int boxY = spaceTop + Math.max(0, (height - spaceTop - boxHeight) / 2);
            GUI.drawRect(boxX, boxY, boxX + boxWidth, boxY + boxHeight, -1610612736);
            int lineY = boxY + 6;

            for (String line : lines) {
                mc.font.renderCentered(line, width / 2, lineY).setShadow().call();
                lineY += 10;
            }
        }

        mc.renderer.endRenderGame(1.0F);
        mc.gameWindow.update();
    }

    private static void drawBackground(Minecraft mc, int width, int height, String backgroundPath) {
        if ((Boolean) LegacySettings.ENABLE_PANORAMA.value
                && Panorama.currentPano != null
                && !(Boolean) GameSettings.ALPHA_MENU.value) {
            if (panoramaScreen == null) {
                panoramaScreen = new Screen() {};
            }

            panoramaScreen.width = width;
            panoramaScreen.height = height;
            Panorama.drawPanorama(panoramaScreen);
            GUI.drawRect(0, 0, width, height, 1610612736);
        } else {
            TessellatorGeneral t = GLRenderer.getTessellator();
            mc.textureManager.loadTexture(backgroundPath).bind();
            GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            float f = 32.0F;
            t.startDrawingQuads();
            t.setColorOpaque1i(4210752);
            t.addVertexWithUV(0.0, (double) height, 0.0, 0.0, (double) ((float) height / 32.0F));
            t.addVertexWithUV(
                    (double) width,
                    (double) height,
                    0.0,
                    (double) ((float) width / 32.0F),
                    (double) ((float) height / 32.0F));
            t.addVertexWithUV((double) width, 0.0, 0.0, (double) ((float) width / 32.0F), 0.0);
            t.addVertexWithUV(0.0, 0.0, 0.0, 0.0, 0.0);
            t.draw();
        }
    }

    private static List<String> wrap(Minecraft mc, String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();

        for (String word : text.split(" ")) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (line.length() > 0 && mc.font.stringWidth(candidate) > maxWidth) {
                lines.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(candidate);
            }
        }

        if (line.length() > 0) {
            lines.add(line.toString());
        }

        return lines;
    }
}
