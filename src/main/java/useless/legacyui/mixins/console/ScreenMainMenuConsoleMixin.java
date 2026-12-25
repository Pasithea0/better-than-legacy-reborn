package useless.legacyui.mixins.console;

import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.ScreenMainMenu;
import net.minecraft.client.render.font.FontRenderer;
import net.minecraft.core.lang.I18n;

import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.gui.console.ConsoleScreens;
import useless.legacyui.gui.elements.GuiButtonPrompt;
import useless.legacyui.settings.LegacySettings;

import java.util.ArrayList;
import java.util.List;

@Mixin(
        value = {ScreenMainMenu.class},
        remap = false)
public abstract class ScreenMainMenuConsoleMixin extends Screen {
    @Unique private boolean legacyui$laidOut = false;
    @Shadow private String splashText;
    @Unique private static final int[] legacyui$EXTRA_BUTTONS = new int[] {5, 6, 7, 8, 11};
    @Unique private GuiButtonPrompt legacyui$selectPrompt;

    @Redirect(
            method = {"render"},
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/ScreenMainMenu;drawTexturedModalRect(IIIIIIDD)V"))
    private void legacyui$drawLogo(
            ScreenMainMenu screen,
            int x,
            int y,
            int u,
            int v,
            int w,
            int h,
            double uScale,
            double vScale) {
        if (!(Boolean) LegacySettings.ENABLE_CONSOLE_MENUS.value) {
            screen.drawTexturedModalRect(x, y, u, v, w, h, uScale, vScale);
        } else {
            ConsoleScreens.drawLogo(screen, this.width / 2, 23);
        }
    }

    @Inject(
            method = {"render"},
            at = {@At("HEAD")})
    private void legacyui$hideExtras(int mx, int my, float partialTick, CallbackInfo ci) {
        boolean show = (Boolean) LegacySettings.SHOW_MAIN_MENU_EXTRAS.value;

        for (int id : legacyui$EXTRA_BUTTONS) {
            ButtonElement button = ConsoleScreens.findButton(this, id);
            if (button != null) {
                button.visible = show;
                button.enabled = show;
            }
        }
    }

    @Redirect(
            method = {"render"},
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lorg/joml/Matrix4f;translate(FFF)Lorg/joml/Matrix4f;",
                            ordinal = 0))
    private Matrix4f legacyui$splashPosition(Matrix4f matrix, float x, float y, float z) {
        return !(Boolean) LegacySettings.ENABLE_CONSOLE_MENUS.value
                ? matrix.translate(x, y, z)
                : matrix.translate(
                        (float) this.width / 2.0F
                                + (float) ConsoleScreens.logoWidth() / 2.0F
                                - 8.0F * LegacySettings.getLogoScale(),
                        (float) (23 + ConsoleScreens.logoHeight())
                                - 10.0F * LegacySettings.getLogoScale(),
                        z);
    }

    @Redirect(
            method = {"render"},
            at =
                    @At(
                            value = "INVOKE",
                            target = "Lorg/joml/Matrix4f;scale(FFF)Lorg/joml/Matrix4f;",
                            ordinal = 0))
    private Matrix4f legacyui$splashScale(Matrix4f matrix, float x, float y, float z) {
        float scale =
                (Boolean) LegacySettings.ENABLE_CONSOLE_MENUS.value
                        ? LegacySettings.getLogoScale()
                        : 1.0F;
        return matrix.scale(x * scale, y * scale, z * scale);
    }

    @Inject(
            method = {"render"},
            at = {@At("TAIL")})
    private void legacyui$drawPrompt(int mx, int my, float partialTick, CallbackInfo ci) {
        if ((Boolean) LegacySettings.ENABLE_CONSOLE_MENUS.value) {
            if (this.legacyui$selectPrompt == null
                    || this.legacyui$selectPrompt.yPosition != this.height - 30) {
                this.legacyui$selectPrompt =
                        new GuiButtonPrompt(
                                200,
                                50,
                                this.height - 30,
                                3,
                                I18n.getInstance().translateKey("legacyui.prompt.select"),
                                new int[] {0});
            }

            this.legacyui$selectPrompt.drawPrompt(this.mc, mx, my);
        }
    }

    @Redirect(
            method = {"render"},
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/gui/ScreenMainMenu;drawStringShadow(Lnet/minecraft/client/render/font/FontRenderer;Ljava/lang/CharSequence;III)V"))
    private void legacyui$hideCornerTexts(
            ScreenMainMenu screen, FontRenderer font, CharSequence text, int x, int y, int color) {
        if ((Boolean) LegacySettings.SHOW_MAIN_MENU_EXTRAS.value) {
            screen.drawStringShadow(font, text, x, y, color);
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
        if ((Boolean) LegacySettings.ENABLE_CONSOLE_MENUS.value) {
            if (!this.legacyui$laidOut) {
                this.legacyui$laidOut = true;
                ButtonElement mods = ConsoleScreens.findButton(this, 100);
                if (mods != null) {
                    mods.visible = false;
                    mods.enabled = false;
                }

                ButtonElement language = ConsoleScreens.findButton(this, 9);
                if (language != null) {
                    language.setTextures(
                            "minecraft:gui/widgets/button/button",
                            "minecraft:gui/widgets/button/button_highlighted",
                            "minecraft:gui/widgets/button/button_disabled");
                    language.displayString =
                            I18n.getInstance().translateKey("legacyui.menu.language");
                }

                ButtonElement play = ConsoleScreens.findButton(this, 1);
                if (play != null) {
                    play.displayString = I18n.getInstance().translateKey("legacyui.menu.play_game");
                }

                ButtonElement multiplayer = ConsoleScreens.findButton(this, 2);
                if (multiplayer != null) {
                    multiplayer.visible = false;
                    multiplayer.enabled = false;
                }

                List<ButtonElement> column = new ArrayList<>();

                for (int id : new int[] {1, 3, 9, 0, 4}) {
                    ButtonElement button = ConsoleScreens.findButton(this, id);
                    if (button != null) {
                        column.add(button);
                    }
                }

                ConsoleScreens.layoutColumn(
                        this, column, this.height / 3 + 5, ConsoleScreens.logoBottom());
                ButtonElement support = ConsoleScreens.findButton(this, 11);
                if (support != null && !column.isEmpty()) {
                    ButtonElement last = column.get(column.size() - 1);
                    support.xPosition = last.xPosition - support.width - 4;
                    support.yPosition = last.yPosition;
                }
            }
        }
    }
}
