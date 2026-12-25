package useless.legacyui.mixins.console;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.keyboard.ScreenKeyboard;
import net.minecraft.client.input.InputType;
import net.minecraft.client.render.renderer.GLRenderer;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.gui.console.MenuScale;
import useless.legacyui.gui.console.SharpText;

@Mixin(
        value = {ScreenKeyboard.class},
        remap = false)
public class ScreenKeyboardScaleMixin {
    @Shadow @Final public Screen parent;

    @Inject(
            method = {"opened"},
            at = {@At("TAIL")})
    private void legacyui$keepParentVirtualSize(int width, int height, CallbackInfo ci) {
        if (this.parent != null && MenuScale.isScaled(this.parent)) {
            this.parent.width = MenuScale.toVirtual(this.parent, width);
            this.parent.height = MenuScale.toVirtual(this.parent, height);
        }
    }

    @Redirect(
            method = {"render"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Screen;render(IIF)V"))
    private void legacyui$renderParentScaled(Screen screen, int mx, int my, float partialTick) {
        if (!MenuScale.isScaled(screen)) {
            screen.render(mx, my, partialTick);
        } else {
            float scale = MenuScale.get(screen);
            boolean controller = Minecraft.getMinecraft().inputType == InputType.CONTROLLER;
            int virtualX = controller ? -1 : Math.round((float) mx / scale);
            int virtualY = controller ? -1 : Math.round((float) my / scale);
            GLRenderer.pushFrame();
            GLRenderer.modelM4f().scale(scale, scale, 1.0F);
            SharpText.active = true;

            try {
                screen.render(virtualX, virtualY, partialTick);
            } finally {
                SharpText.active = false;
                GLRenderer.popFrame();
            }
        }
    }
}
