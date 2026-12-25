package useless.legacyui.mixins.console;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.options.components.BooleanOptionComponent;
import net.minecraft.client.gui.options.components.OptionsComponent;
import net.minecraft.client.gui.options.components.ShortcutComponent;
import net.minecraft.client.gui.options.data.OptionsPages;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.gui.console.GuiControllerMapping;
import useless.legacyui.settings.LegacySettings;

import java.util.List;

@Mixin(
        value = {OptionsPages.class},
        remap = false)
public class OptionsPagesMappingMixin {
    @Inject(
            method = {"init"},
            at = {@At("TAIL")})
    private static void legacyui$addMappingButton(CallbackInfo ci) {
        for (OptionsComponent component : OptionsPages.CONTROLS.getComponents()) {
            if (component instanceof OptionsCategoryAccessor category
                    && "gui.options.page.controls.category.controller"
                            .equals(category.legacyui$getCategoryTranslationKey())) {
                List<OptionsComponent> children = category.legacyui$getComponents();
                int index = 0;

                for (int i = 0; i < children.size(); i++) {
                    if (children.get(i) instanceof ShortcutComponent) {
                        index = i + 1;
                    }
                }

                children.add(
                        index,
                        new ShortcutComponent(
                                "legacyui.controllerMapping.title",
                                () -> {
                                    Minecraft mc = Minecraft.getMinecraft();
                                    mc.displayScreen(new GuiControllerMapping(mc.currentScreen));
                                }));
                children.add(index + 1, new BooleanOptionComponent(LegacySettings.DOUBLE_JUMP_FLY));
                return;
            }
        }
    }
}
