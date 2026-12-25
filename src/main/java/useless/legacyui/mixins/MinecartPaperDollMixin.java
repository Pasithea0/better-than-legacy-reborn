package useless.legacyui.mixins;

import net.minecraft.client.render.entity.EntityRendererMinecart;
import net.minecraft.core.entity.vehicle.EntityMinecart;

import org.joml.Vector3dc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import useless.legacyui.gui.PaperDoll;

@Mixin(
        value = {EntityRendererMinecart.class},
        remap = false)
public class MinecartPaperDollMixin {
    @Redirect(
            method = {
                "render(Lnet/minecraft/client/render/tessellator/TessellatorGeneral;Lnet/minecraft/core/entity/vehicle/EntityMinecart;DDDFF)V"
            },
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/core/entity/vehicle/EntityMinecart;getPos(DDD)Lorg/joml/Vector3dc;"))
    private Vector3dc legacyui$ignoreRailsInPaperDoll(
            EntityMinecart minecart, double x, double y, double z) {
        return PaperDoll.drawingPaperDoll ? null : minecart.getPos(x, y, z);
    }
}
