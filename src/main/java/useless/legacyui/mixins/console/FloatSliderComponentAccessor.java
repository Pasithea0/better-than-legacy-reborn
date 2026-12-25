package useless.legacyui.mixins.console;

import net.minecraft.client.gui.options.components.FloatSliderComponent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

@Mixin(
        value = {FloatSliderComponent.class},
        remap = false)
public interface FloatSliderComponentAccessor {
    @Accessor("getter")
    Supplier<Float> legacyui$getFloatGetter();

    @Accessor("setter")
    Consumer<Float> legacyui$getFloatSetter();

    @Accessor("minValue")
    float legacyui$getSliderMin();

    @Accessor("maxValue")
    float legacyui$getSliderMax();

    @Accessor("formatter")
    Function<Float, String> legacyui$getFormatter();
}
