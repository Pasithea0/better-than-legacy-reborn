package useless.legacyui.mixins.console;

import java.io.File;
import net.minecraft.core.world.save.LevelStorageBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
   value = {LevelStorageBase.class},
   remap = false
)
public interface LevelStorageBaseAccessor {
   @Accessor("saveDirectory")
   File legacyui$getSaveDirectory();
}
