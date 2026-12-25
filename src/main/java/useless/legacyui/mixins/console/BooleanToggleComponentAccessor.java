package useless.legacyui.mixins.console;

import net.minecraft.client.gui.options.components.BooleanToggleComponent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

@Mixin(
        value = {BooleanToggleComponent.class},
        remap = false)
public interface BooleanToggleComponentAccessor {
    @Accessor("getter")
    BooleanSupplier legacyui$getGetter();

    @Accessor("setter")
    Consumer<Boolean> legacyui$getSetter();
}
