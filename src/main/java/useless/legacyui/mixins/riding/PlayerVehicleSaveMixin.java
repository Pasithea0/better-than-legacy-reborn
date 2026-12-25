package useless.legacyui.mixins.riding;

import com.mojang.nbt.tags.CompoundTag;

import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.EntityDispatcher;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.entity.vehicle.EntityBoat;
import net.minecraft.core.entity.vehicle.EntityMinecart;
import net.minecraft.core.util.collection.NamespaceID;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
        value = {Player.class},
        remap = false)
public abstract class PlayerVehicleSaveMixin {
    @Shadow private CompoundTag pendingVehicleTag;

    @Inject(
            method = {"addAdditionalSaveData"},
            at = {@At("TAIL")})
    private void legacyui$saveVehicle(CompoundTag tag, CallbackInfo ci) {
        Player self = (Player) (Object) this;
        if (self.vehicle instanceof EntityMinecart || self.vehicle instanceof EntityBoat) {
            Entity vehicle = (Entity) self.vehicle;
            NamespaceID id = vehicle.getDispatcherId();
            if (id != null) {
                CompoundTag vehicleTag = new CompoundTag();
                vehicleTag.putString("id", id.toString());
                vehicle.saveWithoutId(vehicleTag);
                tag.put("Vehicle", vehicleTag);
            }
        }
    }

    @Inject(
            method = {"tick"},
            at = {@At("HEAD")})
    private void legacyui$loadVehicle(CallbackInfo ci) {
        Player self = (Player) (Object) this;
        if (this.pendingVehicleTag != null && self.world != null && !self.world.isClientSide) {
            Entity vehicle =
                    EntityDispatcher.getInstance()
                            .createEntityFromNBT(this.pendingVehicleTag, self.world);
            if (vehicle instanceof EntityMinecart || vehicle instanceof EntityBoat) {
                this.pendingVehicleTag = null;
                self.world.entityJoinedWorld(vehicle);
                self.startRiding(vehicle);
            }
        }
    }
}
