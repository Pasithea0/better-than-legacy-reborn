package useless.legacyui.mixins.vanilla;

import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.container.ScreenTrommel;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.gui.LegacyGuiLabels;
import useless.legacyui.gui.LegacyTheme;

@Mixin(
        value = {ScreenTrommel.class},
        remap = false)
public abstract class ScreenTrommelTextColorMixin extends Screen {
    @Inject(
            method = {"drawGuiContainerForegroundLayer()V"},
            at = {@At("HEAD")},
            cancellable = true)
    private void legacyui$darkModeTrommelText(CallbackInfo ci) {
        if (LegacyTheme.darkMode()) {
            LegacyGuiLabels.draw(
                    this, "gui.trommel.label.trommel", 60, "gui.trommel.label.inventory");
            ci.cancel();
        }
    }
}
