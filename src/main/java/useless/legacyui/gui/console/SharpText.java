package useless.legacyui.gui.console;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.renderer.GLRenderer;

import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class SharpText {
    public static boolean active = false;
    public static double centerAnchor = Double.NaN;

    private SharpText() {}

    public static double begin(double x, double y) {
        Matrix4f model = GLRenderer.modelM4f();
        float matrixScale = model.m00();
        int guiScale = Minecraft.getMinecraft().resolution.getScale();
        float pixelsPerUnit = (float) guiScale * matrixScale;
        int wholePixels = Math.max(1, Math.round(pixelsPerUnit));
        if (Math.abs((float) wholePixels - pixelsPerUnit) < 0.01F) {
            return Double.NaN;
        } else {
            double anchorX = Double.isNaN(centerAnchor) ? x : centerAnchor;
            Vector3f position =
                    model.transformPosition(new Vector3f((float) anchorX, (float) y, 0.0F));
            float snappedX = (float) Math.round(position.x * (float) guiScale) / (float) guiScale;
            float snappedY = (float) Math.round(position.y * (float) guiScale) / (float) guiScale;
            float factor = (float) wholePixels / pixelsPerUnit;
            GLRenderer.pushFrame();
            model.translate(
                    (float) anchorX + (snappedX - position.x) / matrixScale,
                    (float) y + (snappedY - position.y) / matrixScale,
                    0.0F);
            model.scale(factor, factor, 1.0F);
            return x - anchorX;
        }
    }

    public static float widthFactor() {
        if (!active) {
            return 1.0F;
        } else {
            int guiScale = Minecraft.getMinecraft().resolution.getScale();
            float pixelsPerUnit = (float) guiScale * GLRenderer.modelM4f().m00();
            return (float) Math.max(1, Math.round(pixelsPerUnit)) / pixelsPerUnit;
        }
    }

    public static void end() {
        GLRenderer.popFrame();
    }
}
