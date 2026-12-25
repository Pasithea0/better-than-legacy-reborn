package useless.legacyui.mixins.console;

import net.minecraft.client.gui.options.components.KeyBindingComponent;
import net.minecraft.client.option.KeyBinding;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.input.ControllerMapping;

@Mixin(
        value = {KeyBindingComponent.class},
        remap = false)
public class KeyBindingComponentMixin {
    @Inject(
            method = {"<init>(Lnet/minecraft/client/option/KeyBinding;Ljava/lang/String;)V"},
            at = {@At("TAIL")})
    private void legacyui$register(KeyBinding keyBinding, String translationKey, CallbackInfo ci) {
        ControllerMapping.registerKeyBinding(
                keyBinding, ((ButtonComponentAccessor) (Object) this).legacyui$getTranslationKey());
    }
}
