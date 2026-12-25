package useless.legacyui.gui.screens;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.container.ScreenContainerAbstract;
import net.minecraft.core.InventoryAction;

public final class ContainerDrop {
    private ContainerDrop() {}

    public static boolean dropHeldOutsideFrame(ScreenContainerAbstract screen, int x, int y) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null && mc.thePlayer.inventory.getHeldItemStack() != null) {
            int left = (screen.width - screen.xSize) / 2;
            int top = (screen.height - screen.ySize) / 2;
            boolean outside =
                    x < left || y < top || x >= left + screen.xSize || y >= top + screen.ySize;
            if (!outside) {
                return false;
            } else {
                mc.playerController.handleInventoryMouseClick(
                        screen.inventorySlots.containerId,
                        InventoryAction.DROP_HELD_STACK,
                        null,
                        mc.thePlayer);
                return true;
            }
        } else {
            return false;
        }
    }
}
