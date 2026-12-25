package useless.legacyui.mixins;

import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ItemElement;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.util.helper.ItemDragHandler;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.slot.Slot;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import useless.legacyui.gui.slots.IResizable;

@Mixin(
        value = {ItemDragHandler.class},
        remap = false)
public class ItemDragHandlerMixin extends Gui {
    @Shadow private ItemStack renderItemStack;

    @Inject(
            method = {
                "drawSlotOverlayWhileDragging(Lnet/minecraft/core/player/inventory/slot/Slot;)I"
            },
            at = {@At("HEAD")})
    private void drawSlotOverlayWhileDraggingInject(
            Slot slot, CallbackInfoReturnable<Integer> cbi) {}

    @Redirect(
            method = {
                "drawSlotOverlayWhileDragging(Lnet/minecraft/core/player/inventory/slot/Slot;)I"
            },
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/ItemElement;render(Lnet/minecraft/core/item/ItemStack;II)V"))
    private void drawSlotOverlayWhileDraggingInjectTail(
            ItemElement instance,
            ItemStack itemStack,
            int x,
            int y,
            @Local(name = {"slot"}) Slot slot) {
        float renderScale = 1.0F;
        if (slot instanceof IResizable) {
            int slotSize = ((IResizable) slot).getWidth();
            renderScale = (float) slotSize / 18.0F;
        }

        double newX = (double) slot.x * (1.0 / (double) renderScale);
        double newY = (double) slot.y * (1.0 / (double) renderScale);
        GLRenderer.pushFrame();
        GLRenderer.modelM4f().scale(renderScale, renderScale, renderScale);
        GLRenderer.modelM4f().translate((float) newX, (float) newY, 0.0F);
        instance.render(this.renderItemStack, 0, 0);
        GLRenderer.popFrame();
    }

    @Redirect(
            method = {
                "drawSlotOverlayWhileDragging(Lnet/minecraft/core/player/inventory/slot/Slot;)I"
            },
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/util/helper/ItemDragHandler;drawRectWidthHeight(IIIII)V"))
    private void drawBackground(
            ItemDragHandler guiItemDragHandler,
            int x,
            int y,
            int width,
            int height,
            int argb,
            @Local(name = {"slot"}) Slot slot) {
        int slotSize = 18;
        if (slot instanceof IResizable) {
            slotSize = ((IResizable) slot).getWidth();
        }

        this.drawRectWidthHeight(x, y, slotSize - 2, slotSize - 2, argb);
    }
}
