package useless.legacyui.mixins.console;

import net.minecraft.client.gui.options.components.ToggleableOptionComponent;
import net.minecraft.client.option.OptionToggleable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
        value = {ToggleableOptionComponent.class},
        remap = false)
public interface ToggleableOptionComponentAccessor {
    @Accessor("option")
    OptionToggleable<?> legacyui$getToggleableOption();

    @Accessor("applyOnRelease")
    boolean legacyui$isApplyOnRelease();
}
