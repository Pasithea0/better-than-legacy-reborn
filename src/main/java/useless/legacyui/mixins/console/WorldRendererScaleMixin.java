package useless.legacyui.mixins.console;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.ScreenPause;
import net.minecraft.client.gui.hud.HudIngame;
import net.minecraft.client.input.InputType;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.renderer.GLRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.gui.console.MenuScale;
import useless.legacyui.gui.console.SharpText;
import useless.legacyui.gui.console.WorldThumbnails;
import useless.legacyui.settings.LegacySettings;

@Mixin(
        value = {WorldRenderer.class},
        remap = false)
public class WorldRendererScaleMixin {
    @Inject(
            method = {"updateCameraAndRender"},
            at = {
                @At(
                        value = "INVOKE",
                        target = "Lnet/minecraft/client/gui/hud/HudIngame;renderGameOverlay(FZII)V")
            })
    private void legacyui$captureWorldPicture(float partialTick, CallbackInfo ci) {
        WorldThumbnails.captureIfRequested(Minecraft.getMinecraft());
    }

    @Redirect(
            method = {"updateCameraAndRender"},
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/hud/HudIngame;renderGameOverlay(FZII)V"))
    private void legacyui$hideHudWhilePaused(
            HudIngame hud, float partialTick, boolean flag, int mouseX, int mouseY) {
        if (!(Boolean) LegacySettings.ENABLE_CONSOLE_MENUS.value
                || !legacyui$isInPauseMenu(Minecraft.getMinecraft().currentScreen)) {
            hud.renderGameOverlay(partialTick, flag, mouseX, mouseY);
        }
    }

    private static boolean legacyui$isInPauseMenu(Screen screen) {
        for (int depth = 0; screen != null && depth < 16; depth++) {
            if (screen instanceof ScreenPause) {
                return true;
            }

            screen = screen.getParentScreen();
        }

        return false;
    }

    @Redirect(
            method = {"updateCameraAndRender"},
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Screen;render(IIF)V"))
    private void legacyui$renderScaled(Screen screen, int mx, int my, float partialTick) {
        if (!MenuScale.isScaled(screen)) {
            screen.render(mx, my, partialTick);
        } else {
            float scale = MenuScale.get(screen);
            boolean controller = Minecraft.getMinecraft().inputType == InputType.CONTROLLER;
            int virtualX = controller ? mx : Math.round((float) mx / scale);
            int virtualY = controller ? my : Math.round((float) my / scale);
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

    @Redirect(
            method = {"updateCameraAndRender"},
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/client/gui/Screen;drawControllerCursor()V"))
    private void legacyui$cursorScaled(Screen screen) {
        if (!MenuScale.isScaled(screen)) {
            screen.drawControllerCursor();
        } else {
            float scale = MenuScale.get(screen);
            GLRenderer.pushFrame();
            GLRenderer.modelM4f().scale(scale, scale, 1.0F);
            screen.drawControllerCursor();
            GLRenderer.popFrame();
        }
    }
}
