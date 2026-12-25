package useless.legacyui.mixins.console;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.LoadingScreenRenderer;
import net.minecraft.core.MinecraftError;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.gui.console.ConsoleLoadingScreen;
import useless.legacyui.settings.LegacySettings;

@Mixin(
        value = {LoadingScreenRenderer.class},
        remap = false)
public class LoadingScreenConsoleMixin {
    @Shadow @Final private Minecraft minecraft;
    @Shadow private String stage;
    @Shadow private String title;
    @Shadow private String tip;
    @Shadow private long startTime;
    @Shadow private boolean canStop;
    @Shadow private String backgroundPath;

    @Inject(
            method = {"progressStagePercentage"},
            at = {@At("HEAD")},
            cancellable = true)
    private void legacyui$consoleLoading(int progress, CallbackInfo ci) {
        if ((Boolean) LegacySettings.ENABLE_CONSOLE_MENUS.value) {
            ci.cancel();
            if (!this.minecraft.running && !this.canStop) {
                throw new MinecraftError();
            } else {
                long time = System.currentTimeMillis();
                if (time - this.startTime >= 20L) {
                    this.startTime = time;
                    ConsoleLoadingScreen.render(
                            this.minecraft,
                            this.title,
                            this.stage,
                            this.tip,
                            progress,
                            this.backgroundPath);
                }
            }
        }
    }
}
