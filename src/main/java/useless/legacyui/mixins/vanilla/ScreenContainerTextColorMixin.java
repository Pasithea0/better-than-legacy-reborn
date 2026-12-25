package useless.legacyui.mixins.vanilla;

import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.container.ScreenContainer;
import net.minecraft.core.player.inventory.container.Container;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.gui.LegacyGuiLabels;
import useless.legacyui.gui.LegacyTheme;
import useless.legacyui.mixins.accessors.ScreenContainerAccessor;

@Mixin(
        value = {ScreenContainer.class},
        remap = false)
public abstract class ScreenContainerTextColorMixin extends Screen {
    @Inject(
            method = {"drawGuiContainerForegroundLayer()V"},
            at = {@At("HEAD")},
            cancellable = true)
    private void legacyui$darkModeContainerText(CallbackInfo ci) {
        if (LegacyTheme.darkMode()) {
            ScreenContainerAccessor accessor = (ScreenContainerAccessor) (Object) this;
            Container upper = accessor.legacyui$getUpperChestInventory();
            Container lower = accessor.legacyui$getLowerChestInventory();
            LegacyGuiLabels.draw(
                    this, lower.getNameTranslationKey(), 8, upper.getNameTranslationKey());
            ci.cancel();
        }
    }
}
