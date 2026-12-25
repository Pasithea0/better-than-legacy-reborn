package useless.legacyui.mixins.console;

import net.minecraft.client.gui.options.components.FloatOptionComponent;
import net.minecraft.client.option.OptionFloat;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
        value = {FloatOptionComponent.class},
        remap = false)
public interface FloatOptionComponentAccessor {
    @Accessor("option")
    OptionFloat legacyui$getFloatOption();

    @Accessor("minValue")
    float legacyui$getMinValue();

    @Accessor("maxValue")
    float legacyui$getMaxValue();
}
