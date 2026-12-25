package useless.legacyui.mixins.console;

import net.minecraft.client.gui.options.components.KeyBindingComponent;
import net.minecraft.client.option.KeyBinding;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
        value = {KeyBindingComponent.class},
        remap = false)
public interface KeyBindingComponentAccessor {
    @Accessor("keyBinding")
    KeyBinding legacyui$getKeyBinding();
}
