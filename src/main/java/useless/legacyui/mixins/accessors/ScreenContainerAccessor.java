package useless.legacyui.mixins.accessors;

import net.minecraft.client.gui.container.ScreenContainer;
import net.minecraft.core.player.inventory.container.Container;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
        value = {ScreenContainer.class},
        remap = false)
public interface ScreenContainerAccessor {
    @Accessor("upperChestInventory")
    Container legacyui$getUpperChestInventory();

    @Accessor("lowerChestInventory")
    Container legacyui$getLowerChestInventory();
}
