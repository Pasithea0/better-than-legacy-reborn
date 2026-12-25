package useless.legacyui.mixins.components;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.container.ScreenContainerAbstract;
import net.minecraft.client.gui.hud.component.HudComponentHotbar;
import net.minecraft.client.render.TextureManager;
import net.minecraft.client.render.font.FontRenderer;
import net.minecraft.client.render.item.model.ItemModel;
import net.minecraft.client.render.tessellator.TessellatorGeneral;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import useless.legacyui.gui.HotbarFadeout;
import useless.legacyui.settings.LegacySettings;

@Mixin(
        value = {HudComponentHotbar.class},
        remap = false)
public class HudComponentHotbarMixin {
    @Redirect(
            method = {"render(Lnet/minecraft/client/gui/hud/HudIngame;IIF)V"},
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/render/renderer/GLRenderer;setColor4f(FFFF)V"))
    private void hotbarFadeout(float red, float green, float blue, float alpha) {
        HotbarFadeout.apply(red, green, blue);
    }

    @Redirect(
            method = {"renderInventorySlot(Lnet/minecraft/client/Minecraft;IIIF)V"},
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/render/item/model/ItemModel;renderGui(Lnet/minecraft/client/render/tessellator/TessellatorGeneral;Lnet/minecraft/core/entity/Entity;Lnet/minecraft/core/item/ItemStack;IIBF)V"))
    private void fadeIntoGUI(
            ItemModel instance,
            TessellatorGeneral tessellator,
            Entity holder,
            ItemStack itemstack,
            int x,
            int y,
            byte lightIndex,
            float partialTick) {
        HotbarFadeout.apply(1.0F, 1.0F, 1.0F);
        instance.renderGui(tessellator, holder, itemstack, x, y, lightIndex, partialTick);
    }

    @Redirect(
            method = {"renderInventorySlot(Lnet/minecraft/client/Minecraft;IIIF)V"},
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/render/item/model/ItemModel;renderItemOverlayIntoGUI(Lnet/minecraft/client/render/tessellator/TessellatorGeneral;Lnet/minecraft/client/render/font/FontRenderer;Lnet/minecraft/client/render/TextureManager;Lnet/minecraft/core/item/ItemStack;IILjava/lang/String;F)V"))
    private void fadeIntoGUIOverlay(
            ItemModel instance,
            TessellatorGeneral tessellator,
            FontRenderer font,
            TextureManager textureManager,
            ItemStack itemstack,
            int x,
            int y,
            String discoveredText,
            float alpha) {
        instance.renderItemOverlayIntoGUI(
                tessellator,
                font,
                textureManager,
                itemstack,
                x,
                y,
                discoveredText,
                HotbarFadeout.alpha());
    }

    @Inject(
            method = {"isVisible"},
            at = {@At("HEAD")},
            cancellable = true)
    private void dontRenderInGuiHotbar(CallbackInfoReturnable<Boolean> cir) {
        if ((Boolean) LegacySettings.HIDE_HOTBAR_IN_GUIS.value
                && Minecraft.getMinecraft().currentScreen instanceof ScreenContainerAbstract) {
            cir.setReturnValue(false);
        }
    }
}
