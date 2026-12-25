package useless.legacyui.mixins.vanilla;

import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.container.ScreenActivator;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.gui.LegacyGuiLabels;
import useless.legacyui.gui.LegacyTheme;

@Mixin(
        value = {ScreenActivator.class},
        remap = false)
public abstract class ScreenActivatorTextColorMixin extends Screen {
    @Inject(
            method = {"drawGuiContainerForegroundLayer()V"},
            at = {@At("HEAD")},
            cancellable = true)
    private void legacyui$darkModeActivatorText(CallbackInfo ci) {
        if (LegacyTheme.darkMode()) {
            LegacyGuiLabels.draw(
                    this, "gui.activator.label.activator", 60, "gui.activator.label.inventory");
            ci.cancel();
        }
    }
}
