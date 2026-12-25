package useless.legacyui.mixins.riding;

import com.mojang.nbt.tags.CompoundTag;

import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.entity.vehicle.EntityBoat;
import net.minecraft.core.entity.vehicle.EntityMinecart;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
        value = {Entity.class},
        remap = false)
public class VehicleSaveMixin {
    @Shadow public Entity passenger;

    @Inject(
            method = {"save"},
            at = {@At("HEAD")},
            cancellable = true)
    private void legacyui$savedWithRider(CompoundTag tag, CallbackInfoReturnable<Boolean> cir) {
        if ((((Object) this) instanceof EntityMinecart || ((Object) this) instanceof EntityBoat)
                && this.passenger instanceof Player) {
            cir.setReturnValue(false);
        }
    }
}
