package useless.legacyui.mixins.console;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.ScreenMainMenu;
import net.minecraft.client.render.window.GameWindow;

import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.gui.console.GuiLegacyIntro;
import useless.legacyui.settings.LegacySettings;

@Mixin(
        value = {Minecraft.class},
        remap = false)
public class MinecraftIntroMixin {
    @Shadow public GameWindow gameWindow;

    @Inject(
            method = {"loadScreen"},
            at = {@At("HEAD")},
            cancellable = true)
    private void legacyui$blackLoadScreen(CallbackInfo ci) {
        if ((Boolean) LegacySettings.ENABLE_LEGACY_INTRO.value) {
            ci.cancel();
            GL11.glViewport(
                    0, 0, this.gameWindow.getWidthPixels(), this.gameWindow.getHeightPixels());
            GL11.glClearColor(0.0F, 0.0F, 0.0F, 1.0F);
            GL11.glClear(16640);
            this.gameWindow.update();
        }
    }

    @ModifyVariable(
            method = {"displayScreen"},
            at = @At("HEAD"),
            argsOnly = true)
    private Screen legacyui$introBeforeMainMenu(Screen screen) {
        if (screen instanceof ScreenMainMenu
                && !GuiLegacyIntro.played
                && (Boolean) LegacySettings.ENABLE_LEGACY_INTRO.value) {
            GuiLegacyIntro.played = true;
            return new GuiLegacyIntro(screen);
        } else {
            return screen;
        }
    }
}
