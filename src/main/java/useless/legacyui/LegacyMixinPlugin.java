package useless.legacyui;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public final class LegacyMixinPlugin implements IMixinConfigPlugin {
    private static final Supplier<Boolean> TRUE = () -> true;

    /**
     * Guards keyed by the mixin's full class name exactly as it is written in legacyui.mixins.json
     * ({@code package} + entry). A mixin that must only apply when another mod is present is
     * registered here with the mod id check it needs, for example:
     *
     * <pre>
     * "useless.legacyui.mixins.modded.nonamedyes.GuiBleacherMixin",
     * (Supplier&lt;Boolean&gt;)() -&gt; FabricLoader.getInstance().isModLoaded("nonamedyes")
     * </pre>
     *
     * Mixins with no entry apply unconditionally.
     */
    private static final Map<String, Supplier<Boolean>> CONDITIONS = Map.of();

    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return CONDITIONS.getOrDefault(mixinClassName, TRUE).get();
    }

    public void onLoad(String mixinPackage) {}

    public String getRefMapperConfig() {
        return null;
    }

    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

    public List<String> getMixins() {
        return null;
    }

    public void preApply(
            String targetClassName,
            ClassNode targetClass,
            String mixinClassName,
            IMixinInfo mixinInfo) {}

    public void postApply(
            String targetClassName,
            ClassNode targetClass,
            String mixinClassName,
            IMixinInfo mixinInfo) {}
}
