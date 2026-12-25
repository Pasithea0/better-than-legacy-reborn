package useless.legacyui.mixins.console;

import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.gui.options.components.ShortcutComponent;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(
        value = {ShortcutComponent.class},
        remap = false)
public interface ShortcutComponentAccessor {
    @Accessor("translationKey")
    String legacyui$getShortcutTranslationKey();

    @Accessor("action")
    Runnable legacyui$getAction();

    @Accessor("button")
    ButtonElement legacyui$getButton();
}
