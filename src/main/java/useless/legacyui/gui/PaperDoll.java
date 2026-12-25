package useless.legacyui.gui;

import net.minecraft.client.render.EntityRendererDispatcher;
import net.minecraft.client.render.Lighting;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.State;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.vehicle.EntityBoat;
import net.minecraft.core.entity.vehicle.EntityMinecart;

import useless.legacyui.settings.LegacySettings;

/**
 * Owns the HUD paper doll: its draw passes, the vehicle pass and the flags other mixins read while
 * it renders.
 */
public final class PaperDoll {
    public static boolean hidePaperDollLegs = false;
    public static boolean drawingPaperDoll = false;

    private PaperDoll() {}

    public static void drawPaperDoll(boolean drawRight, float partialTicks) {
        if (EntityRendererDispatcher.instance.textureManager != null) {
            GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GLRenderer.enableState(State.DEPTH_TEST);
            GLRenderer.pushFrame();
            int width = Draw.mc.resolution.getScaledWidthScreenCoords();
            float scale = LegacySettings.getPaperDollScale();
            float x = 15.0F + 15.0F * scale;
            float xOff = drawRight ? (float) width - x : x;
            float yOff = (float) (Draw.mc.thePlayer.isSneaking() ? 10 : 15) + 54.0F * scale;
            GLRenderer.modelM4f().translate(xOff, yOff, 0.0F);
            float f1 = 30.0F * scale;
            GLRenderer.modelM4f().scale(-f1, f1, f1);
            GLRenderer.modelM4f().rotate((float) Math.toRadians(180.0), 0.0F, 0.0F, 1.0F);
            float oYawOff = Draw.mc.thePlayer.yBodyRot;
            float oYawOffO = Draw.mc.thePlayer.yBodyRotO;
            float oYRot = Draw.mc.thePlayer.yRot;
            float oYRotO = Draw.mc.thePlayer.yRotO;
            float oXRot = Draw.mc.thePlayer.xRot;
            float oXRotO = Draw.mc.thePlayer.xRotO;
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

            float pitch =
                    (Boolean) LegacySettings.PAPER_DOLL_NO_PITCH.value
                            ? 0.0F
                            : oXRotO + (oXRot - oXRotO) * partialTicks;
            Draw.mc.thePlayer.yBodyRot = Draw.mc.thePlayer.yBodyRotO = drawRight ? 15.0F : -15.0F;
            Draw.mc.thePlayer.yRot =
                    Draw.mc.thePlayer.yRotO = Draw.mc.thePlayer.yBodyRot + headOffset;
            Draw.mc.thePlayer.xRot = Draw.mc.thePlayer.xRotO = pitch;
            Draw.mc.thePlayer.entityBrightness = 1.0F;
            GLRenderer.modelM4f().translate(0.0F, Draw.mc.thePlayer.heightOffset, 0.0F);
            EntityRendererDispatcher.instance.viewLerpYaw = 180.0F;
            hidePaperDollLegs =
                    Draw.mc.thePlayer.vehicle instanceof EntityMinecart
                            || Draw.mc.thePlayer.vehicle instanceof EntityBoat;

            try {
                EntityRendererDispatcher.instance.renderEntityWithPosYaw(
                        GLRenderer.getTessellator(), Draw.mc.thePlayer, 0.0, 0.0, 0.0, 0.0F, 1.0F);
            } finally {
                hidePaperDollLegs = false;
            }

            Draw.mc.thePlayer.entityBrightness = 0.0F;
            if (Draw.mc.thePlayer.vehicle instanceof Entity) {
                drawPaperDollVehicle(
                        (Entity) Draw.mc.thePlayer.vehicle, Draw.mc.thePlayer.yBodyRot);
            }

            Draw.mc.thePlayer.yBodyRot = oYawOff;
            Draw.mc.thePlayer.yBodyRotO = oYawOffO;
            Draw.mc.thePlayer.yRot = oYRot;
            Draw.mc.thePlayer.yRotO = oYRotO;
            Draw.mc.thePlayer.xRot = oXRot;
            Draw.mc.thePlayer.xRotO = oXRotO;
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
        float vehicleYaw =
                !(vehicle instanceof EntityMinecart) && !(vehicle instanceof EntityBoat)
                        ? yaw
                        : yaw + 90.0F;
        vehicle.yRot = vehicleYaw;
        vehicle.yRotO = vehicleYaw;
        drawingPaperDoll = true;

        try {
            EntityRendererDispatcher.instance.renderEntityWithPosYaw(
                    GLRenderer.getTessellator(),
                    vehicle,
                    0.0,
                    vehicle.y - Draw.mc.thePlayer.y,
                    0.0,
                    vehicleYaw,
                    1.0F);
        } finally {
            drawingPaperDoll = false;
        }

        vehicle.entityBrightness = oBrightness;
        vehicle.yRot = oYRot;
        vehicle.yRotO = oYRotO;
        if (vehicle instanceof Mob) {
            ((Mob) vehicle).yBodyRot = oBodyRot;
            ((Mob) vehicle).yBodyRotO = oBodyRotO;
        }
    }
}
