package useless.legacyui.mixins.console;

import net.minecraft.client.gui.options.components.DifficultyOptionComponent;
import net.minecraft.client.option.OptionEnum;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(
        value = {DifficultyOptionComponent.class},
        remap = false)
public interface DifficultyOptionComponentAccessor {
    @Accessor("option")
    OptionEnum<?> legacyui$getDifficultyOption();

    @Invoker("canSetDifficulty")
    boolean legacyui$canSetDifficulty();

    @Invoker("getDisplayString")
    String legacyui$getDifficultyDisplayString();
}
