package useless.legacyui.mixins.console;

import net.minecraft.client.gui.ScrolledSelectionList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(
        value = {ScrolledSelectionList.class},
        remap = false)
public interface ScrolledSelectionListAccessor {
    @Accessor("amountScrolled")
    float legacyui$getAmountScrolled();

    @Accessor("amountScrolled")
    void legacyui$setAmountScrolled(float var1);

    @Accessor("x0")
    int legacyui$getX0();

    @Accessor("x1")
    int legacyui$getX1();

    @Accessor("y0")
    int legacyui$getY0();

    @Accessor("y1")
    int legacyui$getY1();

    @Accessor("itemHeight")
    int legacyui$getItemHeight();

    @Accessor("headerHeight")
    int legacyui$getHeaderHeight();

    @Accessor("renderHeader")
    boolean legacyui$isRenderHeader();

    @Invoker("getItemCount")
    int legacyui$getItemCount();

    @Invoker("selectItem")
    void legacyui$selectItem(int var1, boolean var2);

    @Invoker("isSelectedItem")
    boolean legacyui$isSelectedItem(int var1);

    @Invoker("capYPosition")
    void legacyui$capYPosition();
}
