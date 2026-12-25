package useless.legacyui.mixins.console;

import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.achievements.ScreenAchievements;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
        value = {ScreenAchievements.class},
        remap = false)
public interface ScreenAchievementsAccessor {
    @Accessor("parent")
    Screen legacyui$getAchievementsParent();
}
