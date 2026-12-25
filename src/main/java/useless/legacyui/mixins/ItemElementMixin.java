package useless.legacyui.mixins;

import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ItemElement;
import net.minecraft.client.render.TextureManager;
import net.minecraft.client.render.font.FontRenderer;
import net.minecraft.client.render.item.model.ItemModel;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.slot.Slot;
import net.minecraft.core.util.helper.LightIndexHelper;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.gui.slots.IHighlightable;
import useless.legacyui.gui.slots.IResizable;

@Mixin(
        value = {ItemElement.class},
        remap = false,
        priority = 2000)
public class ItemElementMixin extends Gui {
    @Redirect(
            method = {
                "render(Lnet/minecraft/core/item/ItemStack;IIZLnet/minecraft/core/player/inventory/slot/Slot;)V"
            },
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/render/item/model/ItemModel;renderGui(Lnet/minecraft/client/render/tessellator/TessellatorGeneral;Lnet/minecraft/core/entity/Entity;Lnet/minecraft/core/item/ItemStack;IIBF)V"))
    private void drawItemRedirect(
            ItemModel model,
            TessellatorGeneral tessellator,
            Entity holder,
            ItemStack itemstack,
            int x,
            int y,
            byte lightIndex,
            float partialTick,
            @Local(name = {"slot"}) Slot slot,
            @Local(name = {"discovered"}) boolean discovered) {
        float renderScale;
        if (slot instanceof IResizable) {
            renderScale = (float) ((IResizable) slot).getWidth() / 18.0F;
        } else {
            renderScale = 1.0F;
        }

        boolean notCraftable =
                slot instanceof IHighlightable
                        && ((IHighlightable) slot).isHighlighted()
                        && !((IHighlightable) slot).drawStandardHighlight();
        boolean fadeOut = discovered && notCraftable;
        boolean revealUndiscoveredCraftable = !discovered && !notCraftable;
        if (fadeOut) {
            GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 0.35F);
        }

        byte usedLightIndex =
                revealUndiscoveredCraftable ? LightIndexHelper.lightIndex2i(15, 15) : lightIndex;
        int newX = (int) ((float) x * (1.0F / renderScale));
        int newY = (int) ((float) y * (1.0F / renderScale));
        GLRenderer.pushFrame();
        GLRenderer.modelM4f().scale(renderScale, renderScale, renderScale);
        GLRenderer.modelM4f().translate((float) newX, (float) newY, 0.0F);
        model.renderGui(tessellator, holder, itemstack, 0, 0, usedLightIndex, partialTick);
        if (fadeOut) {
            GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    @Redirect(
            method = {
                "render(Lnet/minecraft/core/item/ItemStack;IIZLnet/minecraft/core/player/inventory/slot/Slot;)V"
            },
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/render/item/model/ItemModel;renderItemOverlayIntoGUI(Lnet/minecraft/client/render/tessellator/TessellatorGeneral;Lnet/minecraft/client/render/font/FontRenderer;Lnet/minecraft/client/render/TextureManager;Lnet/minecraft/core/item/ItemStack;IILjava/lang/String;F)V"))
    private void drawTextRedirect(
            ItemModel model,
            TessellatorGeneral tessellator,
            FontRenderer font,
            TextureManager textureManager,
            ItemStack itemstack,
            int x,
            int y,
            String s,
            float alpha,
            @Local(name = {"discovered"}) boolean discovered,
            @Local(name = {"slot"}) Slot slot) {
        boolean newlyCraftable =
                !discovered
                        && slot instanceof IHighlightable
                        && !((IHighlightable) slot).isHighlighted();
        String overlayText;
        if (discovered) {
            overlayText = null;
        } else if (newlyCraftable) {
            overlayText = "!!!";
        } else {
            overlayText = "?";
        }

        if (newlyCraftable) {
            GLRenderer.setColor4f(0.3F, 1.0F, 0.3F, 1.0F);
        }

        model.renderItemOverlayIntoGUI(
                tessellator, font, textureManager, itemstack, 0, 0, overlayText, alpha);
        if (newlyCraftable) {
            GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        }

        GLRenderer.popFrame();
    }

    @Redirect(
            method = {
                "render(Lnet/minecraft/core/item/ItemStack;IIZLnet/minecraft/core/player/inventory/slot/Slot;)V"
            },
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/gui/ItemElement;drawRect(IIIII)V"))
    private void drawRectRedirect(
            ItemElement guiRenderItem,
            int minX,
            int minY,
            int maxX,
            int maxY,
            int argb,
            @Local(name = {"slot"}) Slot slot,
            @Local(name = {"isSelected"}) boolean isSelected) {
        int slotSize;
        if (slot instanceof IResizable) {
            slotSize = ((IResizable) slot).getWidth();
        } else {
            slotSize = 18;
        }

        this.drawRect(minX, minY, minX + slotSize - 2, minY + slotSize - 2, -2130706433);
    }

    @Inject(
            method = {
                "render(Lnet/minecraft/core/item/ItemStack;IIZLnet/minecraft/core/player/inventory/slot/Slot;)V"
            },
            at = {
                @At(
                        value = "INVOKE",
                        target = "Lnet/minecraft/client/render/Lighting;disable()V",
                        shift = Shift.BEFORE)
            })
    private void drawHighlight(
            ItemStack itemStack, int x, int y, boolean isSelected, Slot slot, CallbackInfo ci) {
        if (slot instanceof IHighlightable
                && ((IHighlightable) slot).isHighlighted()
                && ((IHighlightable) slot).drawStandardHighlight()) {
            int slotSize;
            if (slot instanceof IResizable) {
                slotSize = ((IResizable) slot).getWidth();
            } else {
                slotSize = 18;
            }

            this.drawRect(
                    x,
                    y,
                    x + slotSize - 2,
                    y + slotSize - 2,
                    -2147483648 | ((IHighlightable) slot).getHighlightColor());
        }
    }
}
