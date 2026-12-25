package useless.legacyui.mixins.multiplayer;

import net.minecraft.client.net.handler.PacketHandlerClient;
import net.minecraft.client.player.controller.PlayerControllerMP;
import net.minecraft.core.InventoryAction;
import net.minecraft.core.net.packet.Packet;
import net.minecraft.core.net.packet.PacketContainerClick;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import useless.legacyui.gui.screens.GuiLegacyCreative;
import useless.legacyui.settings.LegacySettings;

@Mixin(
        value = {PlayerControllerMP.class},
        remap = false)
public class PlayerControllerMPMixin {
    @Redirect(
            method = {
                "handleInventoryMouseClick(ILnet/minecraft/core/InventoryAction;[ILnet/minecraft/core/entity/player/Player;)Lnet/minecraft/core/item/ItemStack;"
            },
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/net/handler/PacketHandlerClient;addToSendQueue(Lnet/minecraft/core/net/packet/Packet;)V"))
    private void getCorrectCreativeItem(PacketHandlerClient instance, Packet packet) {
        if ((Boolean) LegacySettings.ENABLE_LEGACY_INVENTORY_CREATIVE.value) {
            PacketContainerClick packetContainerClick = (PacketContainerClick) packet;
            int[] args = packetContainerClick.args;
            if (packetContainerClick.action == InventoryAction.CREATIVE_GRAB
                    || packetContainerClick.action == InventoryAction.CREATIVE_MOVE) {
                args[0] = GuiLegacyCreative.container.getCreativeSlotsStart();
            }

            instance.addToSendQueue(
                    new PacketContainerClick(
                            packetContainerClick.window_Id,
                            packetContainerClick.action,
                            args,
                            packetContainerClick.stateId,
                            packetContainerClick.changedSlots,
                            packetContainerClick.carriedItem));
        } else {
            instance.addToSendQueue(packet);
        }
    }
}
