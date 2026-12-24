package useless.legacyui.mixins.lang;

import java.util.Properties;
import net.minecraft.core.lang.Language;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
   value = {Language.class},
   remap = false
)
public interface LanguageAccessor {
   @Accessor("entries")
   Properties legacyui$getEntries();
}
