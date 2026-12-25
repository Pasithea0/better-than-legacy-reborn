package useless.legacyui.mixins.console;

import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.ScreenStats;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
        value = {ScreenStats.class},
        remap = false)
public interface ScreenStatsAccessor {
    @Accessor("parent")
    Screen legacyui$getStatsParent();
}
