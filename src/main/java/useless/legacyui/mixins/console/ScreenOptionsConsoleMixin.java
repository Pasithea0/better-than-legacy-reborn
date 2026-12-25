package useless.legacyui.mixins.console;

import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.options.ScreenOptions;
import net.minecraft.client.gui.options.data.OptionsPage;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.gui.console.IConsoleScreenOptions;

@Mixin(
        value = {ScreenOptions.class},
        remap = false)
public class ScreenOptionsConsoleMixin implements IConsoleScreenOptions {
    @Shadow private OptionsPage selectedPage;
    @Unique private boolean legacyui$overview = false;
    @Unique private boolean legacyui$classic = false;

    @Inject(
            method = {"<init>(Lnet/minecraft/client/gui/Screen;)V"},
            at = {@At("TAIL")})
    private void legacyui$markOverview(Screen parent, CallbackInfo ci) {
        this.legacyui$overview = true;
    }

    @Override
    public boolean legacyui$isOverview() {
        return this.legacyui$overview;
    }

    @Override
    public void legacyui$setClassic() {
        this.legacyui$classic = true;
    }

    @Override
    public boolean legacyui$isClassic() {
        return this.legacyui$classic;
    }

    @Override
    public OptionsPage legacyui$getSelectedPage() {
        return this.selectedPage;
    }
}
