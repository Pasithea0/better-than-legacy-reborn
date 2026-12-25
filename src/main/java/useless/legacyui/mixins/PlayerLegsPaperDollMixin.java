package useless.legacyui.mixins;

import net.minecraft.client.render.entity.MobRendererPlayer;
import net.minecraft.core.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.useless.dragonfly.models.entity.BoneTransform;
import org.useless.dragonfly.models.entity.StaticEntityModel;

import useless.legacyui.gui.PaperDoll;

@Mixin(
        value = {MobRendererPlayer.class},
        remap = false)
public class PlayerLegsPaperDollMixin {
    @Unique
    private static final String[] LEGACYUI$LEG_BONES =
            new String[] {"rightLeg", "leftLeg", "rightPant", "leftPant"};

    @Inject(
            method = {
                "setupAnimations(Lnet/minecraft/core/entity/player/Player;Lorg/useless/dragonfly/models/entity/StaticEntityModel;FI)Lorg/useless/dragonfly/models/entity/StaticEntityModel;"
            },
            at = {@At("RETURN")})
    private void legacyui$hideLegsInPaperDoll(
            Player player,
            StaticEntityModel model,
            float partialTick,
            int layer,
            CallbackInfoReturnable<StaticEntityModel> cir) {
        if (PaperDoll.hidePaperDollLegs) {
            StaticEntityModel result = (StaticEntityModel) cir.getReturnValue();
            if (result != null) {
                BoneTransform missing = result.getTransform("legacyui$missing");

                for (String bone : LEGACYUI$LEG_BONES) {
                    BoneTransform transform = result.getTransform(bone);
                    if (transform != null && transform != missing) {
                        transform.visible = false;
                    }
                }
            }
        }
    }
}
