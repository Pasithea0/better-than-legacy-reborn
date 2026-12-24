package useless.legacyui;

import com.google.common.collect.ImmutableMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class LegacyMixinPlugin implements IMixinConfigPlugin {
   private static final Supplier<Boolean> TRUE = () -> true;
   private static final Map<String, Supplier<Boolean>> CONDITIONS = ImmutableMap.of(
      "useless.legacyui.Mixins.Modded.NoNameDyes.GuiBleacherMixin",
      (Supplier<Boolean>)() -> FabricLoader.getInstance().isModLoaded("nonamedyes"),
      "useless.legacyui.Mixins.Modded.PotatoLogistics.GuiFilterMixin",
      (Supplier<Boolean>)() -> FabricLoader.getInstance().isModLoaded("potatologistics")
   );

   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      return CONDITIONS.getOrDefault(mixinClassName, TRUE).get();
   }

   public void onLoad(String mixinPackage) {
   }

   public String getRefMapperConfig() {
      return null;
   }

   public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
   }

   public List<String> getMixins() {
      return null;
   }

   public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }

   public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
   }
}
