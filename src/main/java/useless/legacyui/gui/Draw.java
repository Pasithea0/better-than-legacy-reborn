package useless.legacyui.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.tessellator.TessellatorGeneral;

import useless.legacyui.gui.console.SharpText;

/**
 * Owns the GUI drawing primitives (textured rectangle, stretched texture, nine-slice) and the
 * shared Minecraft handle.
 */
public final class Draw {
    public static Minecraft mc = Minecraft.getMinecraft();
    public static float blockAlpha = 1.0F;

    private Draw() {}

    public static void drawTexturedModalRect(
            Gui gui,
            double x,
            double y,
            double u,
            double v,
            double width,
            double height,
            double scale) {
        TessellatorGeneral tessellator = GLRenderer.getTessellator();
        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(
                x + 0.0, y + height, (double) gui.zLevel, (u + 0.0) * scale, (v + height) * scale);
        tessellator.addVertexWithUV(
                x + width,
                y + height,
                (double) gui.zLevel,
                (u + width) * scale,
                (v + height) * scale);
        tessellator.addVertexWithUV(
                x + width, y + 0.0, (double) gui.zLevel, (u + width) * scale, (v + 0.0) * scale);
        tessellator.addVertexWithUV(
                x + 0.0, y + 0.0, (double) gui.zLevel, (u + 0.0) * scale, (v + 0.0) * scale);
        tessellator.draw();
    }

    public static void drawTexturedStretched(
            Gui gui,
            double x,
            double y,
            double width,
            double height,
            double u,
            double v,
            double uWidth,
            double vHeight,
            double scale) {
        if (!(width <= 0.0) && !(height <= 0.0)) {
            TessellatorGeneral tessellator = GLRenderer.getTessellator();
            tessellator.startDrawingQuads();
            tessellator.addVertexWithUV(
                    x, y + height, (double) gui.zLevel, u * scale, (v + vHeight) * scale);
            tessellator.addVertexWithUV(
                    x + width,
                    y + height,
                    (double) gui.zLevel,
                    (u + uWidth) * scale,
                    (v + vHeight) * scale);
            tessellator.addVertexWithUV(
                    x + width, y, (double) gui.zLevel, (u + uWidth) * scale, v * scale);
            tessellator.addVertexWithUV(x, y, (double) gui.zLevel, u * scale, v * scale);
            tessellator.draw();
        }
    }

    public static void drawNineSlice(
            Gui gui,
            int x,
            int y,
            int width,
            int height,
            int u,
            int v,
            int uWidth,
            int vHeight,
            int corner,
            double scale) {
        if (SharpText.active) {
            drawNineSliceInset(
                    gui, x, y, width, height, u, v, uWidth, vHeight, corner, scale, 0.25);
        } else {
            drawNineSliceInset(gui, x, y, width, height, u, v, uWidth, vHeight, corner, scale, 0.0);
        }
    }

    private static void drawNineSliceInset(
            Gui gui,
            int x,
            int y,
            int width,
            int height,
            int u0,
            int v0,
            int uWidth0,
            int vHeight0,
            int corner,
            double scale,
            double inset) {
        double u = (double) u0 + inset;
        double v = (double) v0 + inset;
        double uWidth = (double) uWidth0 - 2.0 * inset;
        double vHeight = (double) vHeight0 - 2.0 * inset;
        int c = Math.min(corner, Math.min(width, height) / 2);
        int innerW = width - 2 * c;
        int innerH = height - 2 * c;
        double innerU = uWidth - (double) (2 * corner);
        double innerV = vHeight - (double) (2 * corner);
        double right = u + uWidth - (double) corner;
        double bottom = v + vHeight - (double) corner;
        drawTexturedStretched(
                gui,
                (double) x,
                (double) y,
                (double) c,
                (double) c,
                u,
                v,
                (double) c,
                (double) c,
                scale);
        drawTexturedStretched(
                gui,
                (double) (x + c),
                (double) y,
                (double) innerW,
                (double) c,
                u + (double) corner,
                v,
                innerU,
                (double) c,
                scale);
        drawTexturedStretched(
                gui,
                (double) (x + width - c),
                (double) y,
                (double) c,
                (double) c,
                right + (double) corner - (double) c,
                v,
                (double) c,
                (double) c,
                scale);
        drawTexturedStretched(
                gui,
                (double) x,
                (double) (y + c),
                (double) c,
                (double) innerH,
                u,
                v + (double) corner,
                (double) c,
                innerV,
                scale);
        drawTexturedStretched(
                gui,
                (double) (x + c),
                (double) (y + c),
                (double) innerW,
                (double) innerH,
                u + (double) corner,
                v + (double) corner,
                innerU,
                innerV,
                scale);
        drawTexturedStretched(
                gui,
                (double) (x + width - c),
                (double) (y + c),
                (double) c,
                (double) innerH,
                right + (double) corner - (double) c,
                v + (double) corner,
                (double) c,
                innerV,
                scale);
        drawTexturedStretched(
                gui,
                (double) x,
                (double) (y + height - c),
                (double) c,
                (double) c,
                u,
                bottom + (double) corner - (double) c,
                (double) c,
                (double) c,
                scale);
        drawTexturedStretched(
                gui,
                (double) (x + c),
                (double) (y + height - c),
                (double) innerW,
                (double) c,
                u + (double) corner,
                bottom + (double) corner - (double) c,
                innerU,
                (double) c,
                scale);
        drawTexturedStretched(
                gui,
                (double) (x + width - c),
                (double) (y + height - c),
                (double) c,
                (double) c,
                right + (double) corner - (double) c,
                bottom + (double) corner - (double) c,
                (double) c,
                (double) c,
                scale);
    }
}
