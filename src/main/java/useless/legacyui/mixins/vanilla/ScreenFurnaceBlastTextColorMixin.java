package useless.legacyui.mixins.vanilla;

import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.container.ScreenFurnaceBlast;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.gui.LegacyGuiLabels;
import useless.legacyui.gui.LegacyTheme;

@Mixin(
        value = {ScreenFurnaceBlast.class},
        remap = false)
public abstract class ScreenFurnaceBlastTextColorMixin extends Screen {
    @Inject(
            method = {"drawGuiContainerForegroundLayer()V"},
            at = {@At("HEAD")},
            cancellable = true)
    private void legacyui$darkModeFurnaceBlastText(CallbackInfo ci) {
        if (LegacyTheme.darkMode()) {
            LegacyGuiLabels.draw(
                    this,
                    "gui.furnace.blast.label.blast_furnace",
                    60,
                    "gui.furnace.label.inventory");
            ci.cancel();
        }
    }
}
