package useless.legacyui.mixins.console;

import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.ScreenPause;
import net.minecraft.client.render.font.FontRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.gui.console.ConsoleScreens;
import useless.legacyui.settings.LegacySettings;

import java.util.ArrayList;
import java.util.List;

@Mixin(
        value = {ScreenPause.class},
        remap = false)
public abstract class ScreenPauseConsoleMixin extends Screen {
    @Unique private boolean legacyui$laidOut = false;

    @Inject(
            method = {"render"},
            at = {@At("TAIL")})
    private void legacyui$drawLogo(int mx, int my, float partialTick, CallbackInfo ci) {
        if ((Boolean) LegacySettings.ENABLE_CONSOLE_MENUS.value && this.mc.currentWorld != null) {
            ConsoleScreens.drawLogo(this, this.width / 2, 23);
        }
    }

    @Redirect(
            method = {"render"},
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/ScreenPause;drawStringCenteredShadow(Lnet/minecraft/client/render/font/FontRenderer;Ljava/lang/CharSequence;III)V"))
    private void legacyui$hideTitleAndScore(
            ScreenPause screen, FontRenderer font, CharSequence text, int x, int y, int color) {
        if (!(Boolean) LegacySettings.ENABLE_CONSOLE_MENUS.value) {
            screen.drawStringCenteredShadow(font, text, x, y, color);
        }
    }

    @Inject(
            method = {"init"},
            at = {@At("HEAD")})
    private void legacyui$resetLayout(CallbackInfo ci) {
        this.legacyui$laidOut = false;
    }

    @Inject(
            method = {"render"},
            at = {@At("HEAD")})
    private void legacyui$consoleLayout(int mx, int my, float partialTick, CallbackInfo ci) {
        if (!this.legacyui$laidOut && (Boolean) LegacySettings.ENABLE_CONSOLE_MENUS.value) {
            this.legacyui$laidOut = true;
            ButtonElement mods = ConsoleScreens.findButton(this, 100);
            if (mods != null) {
                mods.visible = false;
                mods.enabled = false;
            }

            ButtonElement photoMode = ConsoleScreens.findButton(this, 7);
            if (photoMode != null) {
                photoMode.visible = false;
                photoMode.enabled = false;
            }

            List<ButtonElement> column = new ArrayList<>();

            for (int id : new int[] {4, 11, 5, 6, 0, 1}) {
                ButtonElement button = ConsoleScreens.findButton(this, id);
                if (button != null) {
                    column.add(button);
                }
            }

            ConsoleScreens.layoutColumn(
                    this, column, this.height / 3 + 5, ConsoleScreens.logoBottom());
            ButtonElement support = ConsoleScreens.findButton(this, 10);
            if (support != null) {
                support.visible = false;
                support.enabled = false;
            }
        }
    }
}
