package useless.legacyui.mixins.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.world.WorldClient;
import net.minecraft.core.entity.player.Player;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.gui.Panorama;

@Mixin(
        value = {Minecraft.class},
        remap = false)
public class MinecraftPanoramaMixin {
    @Shadow public WorldClient currentWorld;

    @Inject(
            method = {
                "changeWorld(Lnet/minecraft/client/world/WorldClient;Ljava/lang/String;Lnet/minecraft/core/entity/player/Player;)V"
            },
            at = {@At("HEAD")})
    private void legacyui$newPanoramaOnLeave(
            WorldClient world, String message, Player player, CallbackInfo ci) {
        if (world == null && this.currentWorld != null) {
            Panorama.newPanoramaSession();
        }
    }
}
