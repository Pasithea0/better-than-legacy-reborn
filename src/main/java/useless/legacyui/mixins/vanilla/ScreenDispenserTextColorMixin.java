package useless.legacyui.mixins.vanilla;

import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.container.ScreenDispenser;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.gui.LegacyGuiLabels;
import useless.legacyui.gui.LegacyTheme;

@Mixin(
        value = {ScreenDispenser.class},
        remap = false)
public abstract class ScreenDispenserTextColorMixin extends Screen {
    @Inject(
            method = {"drawGuiContainerForegroundLayer()V"},
            at = {@At("HEAD")},
            cancellable = true)
    private void legacyui$darkModeDispenserText(CallbackInfo ci) {
        if (LegacyTheme.darkMode()) {
            LegacyGuiLabels.draw(
                    this, "gui.dispenser.label.dispenser", 60, "gui.dispenser.label.inventory");
            ci.cancel();
        }
    }
}
