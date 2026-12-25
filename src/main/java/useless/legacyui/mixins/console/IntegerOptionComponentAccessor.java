package useless.legacyui.mixins.console;

import net.minecraft.client.gui.options.components.IntegerOptionComponent;
import net.minecraft.client.option.OptionInteger;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
        value = {IntegerOptionComponent.class},
        remap = false)
public interface IntegerOptionComponentAccessor {
    @Accessor("option")
    OptionInteger legacyui$getIntegerOption();
}
