package useless.legacyui.mixins.console;

import net.minecraft.client.gui.options.components.BooleanOptionComponent;
import net.minecraft.client.option.OptionBoolean;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
        value = {BooleanOptionComponent.class},
        remap = false)
public interface BooleanOptionComponentAccessor {
    @Accessor("option")
    OptionBoolean legacyui$getBooleanOption();
}
