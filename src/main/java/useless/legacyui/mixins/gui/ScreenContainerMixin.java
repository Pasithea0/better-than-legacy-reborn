package useless.legacyui.mixins.gui;

import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.container.ScreenContainer;
import net.minecraft.client.gui.container.ScreenContainerAbstract;
import net.minecraft.client.input.controller.ControllerInput;
import net.minecraft.core.InventoryAction;
import net.minecraft.core.player.inventory.menu.MenuAbstract;
import net.minecraft.core.player.inventory.slot.Slot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import useless.legacyui.LegacySounds;
import useless.legacyui.gui.screens.GuiLegacyCrafting;
import useless.legacyui.gui.screens.GuiLegacyCreative;
import useless.legacyui.gui.slots.SlotResizable;
import useless.legacyui.settings.LegacySettings;

@Mixin(
        value = {ScreenContainerAbstract.class},
        remap = false)
public class ScreenContainerMixin extends Screen {
    @Shadow public int xSize;
    @Shadow public int ySize;
    @Shadow public MenuAbstract inventorySlots;

    @Inject(
            method = {"getIsMouseOverSlot(Lnet/minecraft/core/player/inventory/slot/Slot;II)Z"},
            at = {@At("HEAD")},
            cancellable = true)
    private void hoverAccountsForResizable(
            Slot slot, int x, int y, CallbackInfoReturnable<Boolean> cir) {
        int GUIx = (this.width - this.xSize) / 2;
        int GUIy = (this.height - this.ySize) / 2;
        x -= GUIx;
        y -= GUIy;
        int slotSize = 16;
        if (slot instanceof SlotResizable) {
            slotSize = ((SlotResizable) slot).getWidth();
        }

        cir.setReturnValue(
                x >= slot.x - 1
                        && x < slot.x + slotSize - 2 + 1
                        && y >= slot.y - 1
                        && y < slot.y + slotSize - 2 + 1);
    }

    @Inject(
            method = {"controllerInput"},
            at = {@At("HEAD")})
    private void legacyui$sortWithRightStick(ControllerInput controllerInput, CallbackInfo ci) {
        if (!(((Object) this) instanceof GuiLegacyCrafting)
                && !(((Object) this) instanceof GuiLegacyCreative)) {
            if (controllerInput.joyRight.getButton().pressedThisFrame()
                    && this.mc.thePlayer != null) {
                Slot slot =
                        controllerInput.getSlotAtCursor((ScreenContainerAbstract) (Object) this);
                if (slot == null
                        && ((Object) this) instanceof ScreenContainer
                        && !this.inventorySlots.slots.isEmpty()) {
                    slot = (Slot) this.inventorySlots.slots.get(0);
                }

                if (slot == null) {
                    slot = this.inventorySlots.getSlotFor(this.mc.thePlayer.inventory, 9);
                }

                if (slot != null) {
                    this.mc.playerController.handleInventoryMouseClick(
                            this.inventorySlots.containerId,
                            InventoryAction.SORT,
                            new int[] {slot.index},
                            this.mc.thePlayer);
                }
            }
        }
    }

    @Inject(
            method = {"removed"},
            at = {@At("HEAD")})
    private void closingSound(CallbackInfo cbi) {
        if ((Boolean) LegacySettings.USE_LEGACY_SOUNDS.value) {
            LegacySounds.back(false);
        }
    }
}
