package useless.legacyui.mixins.console;

import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.ScreenPhotoMode;
import net.minecraft.client.gui.SliderElement;
import net.minecraft.client.input.controller.Button;
import net.minecraft.client.input.controller.ControllerInput;
import net.minecraft.core.lang.I18n;

import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.gui.console.PhotoModeMenu;
import useless.legacyui.settings.LegacySettings;

@Mixin(
        value = {ScreenPhotoMode.class},
        remap = false)
public abstract class ScreenPhotoModeConsoleMixin extends Screen {
    private static final float TRIGGER_ROTATION_SPEED = 0.015625F;
    @Shadow private ButtonElement buttonRotateLeft;
    @Shadow private ButtonElement buttonRotateRight;
    @Shadow private ButtonElement buttonCenterScreen;
    @Shadow private SliderElement sliderTimeOfDay;
    @Shadow private ButtonElement buttonSeason;
    @Shadow private ButtonElement buttonTakeScreenshot;
    @Shadow private ButtonElement buttonExit;
    @Shadow private SliderElement sliderFog;
    @Shadow private SliderElement sliderTilt;
    @Shadow private ButtonElement buttonShaders;
    @Shadow private SliderElement sliderIntensity;
    @Shadow private ButtonElement buttonShowPlayer;
    @Shadow protected float iRotationGoal;
    @Shadow protected boolean shouldScreenshot;
    @Shadow protected boolean showHelpText;
    @Unique private PhotoModeMenu legacyui$menu;
    @Unique private boolean legacyui$screenshotFrame = false;

    @Shadow
    protected abstract void buttonClicked(@NotNull ButtonElement var1);

    @Inject(
            method = {"init"},
            at = {@At("TAIL")})
    private void legacyui$buildMenu(CallbackInfo ci) {
        this.legacyui$menu = null;
        if ((Boolean) LegacySettings.ENABLE_CONSOLE_MENUS.value) {
            this.showHelpText = false;
            PhotoModeMenu menu =
                    new PhotoModeMenu(
                            this::buttonClicked,
                            () -> this.buttonClicked(this.buttonExit),
                            () -> this.buttonClicked(this.buttonTakeScreenshot));
            menu.addButton(this.buttonCenterScreen);
            menu.addButton(this.buttonShowPlayer);
            menu.addSlider(this.sliderTilt);
            if (this.buttons.contains(this.sliderTimeOfDay)) {
                menu.addSlider(this.sliderTimeOfDay);
            }

            if (this.buttons.contains(this.sliderFog)) {
                menu.addSlider(this.sliderFog);
            }

            if (this.buttons.contains(this.buttonSeason)) {
                menu.addButton(this.buttonSeason);
            }

            menu.addButton(this.buttonShaders);
            menu.addSlider(this.sliderIntensity);
            menu.addButton(this.buttonTakeScreenshot);
            menu.addAction(
                    I18n.getInstance().translateKey("legacyui.menu.photo_exit"),
                    () -> this.buttonClicked(this.buttonExit));
            menu.finish(this.width, this.height);

            for (ButtonElement button : this.buttons) {
                button.xPosition = -10000;
            }

            this.legacyui$menu = menu;
        }
    }

    @Inject(
            method = {"render"},
            at = {@At("HEAD")})
    private void legacyui$rotateWithTriggers(int mx, int my, float partialTick, CallbackInfo ci) {
        this.legacyui$screenshotFrame = this.shouldScreenshot;
        if (this.legacyui$menu != null && this.mc.controllerInput != null) {
            if (this.mc.controllerInput.buttonLeftTrigger.isPressed()) {
                this.iRotationGoal += 0.015625F;
            }

            if (this.mc.controllerInput.buttonRightTrigger.isPressed()) {
                this.iRotationGoal -= 0.015625F;
            }
        }
    }

    @Redirect(
            method = {"render"},
            at =
                    @At(
                            value = "FIELD",
                            target =
                                    "Lnet/minecraft/client/input/controller/ControllerInput;buttonLeftTrigger:Lnet/minecraft/client/input/controller/Button;"))
    private Button legacyui$tiltWithRightBumper(ControllerInput controller) {
        return this.legacyui$menu != null
                ? controller.buttonRightShoulder
                : controller.buttonLeftTrigger;
    }

    @Inject(
            method = {"render"},
            at = {
                @At(
                        value = "INVOKE",
                        target = "Lnet/minecraft/client/gui/Screen;render(IIF)V",
                        shift = Shift.AFTER)
            })
    private void legacyui$keepSliderValues(int mx, int my, float partialTick, CallbackInfo ci) {
        if (this.legacyui$menu != null) {
            this.legacyui$menu.restoreSliderValues();
        }
    }

    @Inject(
            method = {"render"},
            at = {@At("TAIL")})
    private void legacyui$drawMenu(int mx, int my, float partialTick, CallbackInfo ci) {
        if (this.legacyui$menu != null) {
            if (!this.legacyui$screenshotFrame) {
                this.legacyui$menu.render(mx, my);
            }

            this.legacyui$menu.endFrame();
        }
    }

    @Inject(
            method = {"guiSpecificControllerInput"},
            at = {@At("HEAD")},
            cancellable = true)
    private void legacyui$menuInput(ControllerInput controller, CallbackInfo ci) {
        if (this.legacyui$menu != null) {
            this.legacyui$menu.controllerInput(controller);
            ci.cancel();
        }
    }

    @Inject(
            method = {"mouseClicked"},
            at = {@At("HEAD")},
            cancellable = true)
    private void legacyui$menuClick(int mx, int my, int buttonNum, CallbackInfo ci) {
        if (this.legacyui$menu != null && buttonNum == 0 && this.legacyui$menu.contains(mx, my)) {
            this.legacyui$menu.mouseClicked(mx, my);
            ci.cancel();
        }
    }

    @Inject(
            method = {"mouseReleased"},
            at = {@At("HEAD")})
    private void legacyui$menuRelease(int mx, int my, int buttonNum, CallbackInfo ci) {
        if (this.legacyui$menu != null) {
            this.legacyui$menu.mouseReleased();
        }
    }
}
