package useless.legacyui.gui.screens;

import net.minecraft.client.gui.DrawableSurfaceElement;
import net.minecraft.client.util.helper.Colors;
import net.minecraft.core.block.entity.TileEntityFlag;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import net.minecraft.core.net.command.TextFormatting;

import org.lwjgl.opengl.GL11;

/**
 * Pixel canvas of the legacy flag editor: the 24x16 flag grid, where it sits on screen and the drag
 * state of the stroke that is currently being painted.
 *
 * <p>The canvas owns drawing and pixel storage only. Strokes are applied by {@link GuiLegacyFlag}
 * through the drawable editors, which is why the drag state is written by the screen's input
 * dispatch.
 */
public class FlagCanvas {
    static final int CANVAS_SCALE = 4;
    static final int CANVAS_WIDTH = 24;
    static final int CANVAS_HEIGHT = 16;
    private final GuiLegacyFlag screen;
    private final TileEntityFlag tileEntity;
    private final DrawableSurfaceElement flagSurface;
    private final DrawableSurfaceElement drawOverlaySurface;
    int canvasX = 0;
    int canvasY = 0;
    int pixelX = 0;
    int pixelY = 0;
    boolean isDrawing = false;
    int xLast = 0;
    int yLast = 0;
    int mouseButton;

    public FlagCanvas(
            GuiLegacyFlag screen,
            TileEntityFlag tileEntity,
            DrawableSurfaceElement flagSurface,
            DrawableSurfaceElement drawOverlaySurface) {
        this.screen = screen;
        this.tileEntity = tileEntity;
        this.flagSurface = flagSurface;
        this.drawOverlaySurface = drawOverlaySurface;
    }

    public void renderCanvas() {
        int[] colors = new int[5];

        for (int i = 1; i < 4; i++) {
            ItemStack stack = this.tileEntity.getItem(35 + i);
            if (stack != null && stack.getItem() == Items.DYE) {
                colors[i] =
                        Colors.allFlagColors[TextFormatting.get(15 - stack.getMetadata()).id]
                                .getARGB();
            }
        }

        colors[4] = -1;
        this.flagSurface.colors = colors;
        this.drawOverlaySurface.colors = colors;
        GL11.glEnable(3042);
        GL11.glBlendFunc(769, 768);
        this.flagSurface.render(this.canvasX, this.canvasY);
        GL11.glDisable(3042);
        this.drawOverlaySurface.render(this.canvasX, this.canvasY);
    }

    public Byte getPixelValue(int x, int y) {
        if (x < 0 || x >= 24) {
            return (byte) 0;
        } else {
            return y >= 0 && y < 16 ? this.tileEntity.flagColors[x + 24 * y] : (byte) 0;
        }
    }

    public boolean setPixelValue(int x, int y, Byte value) {
        if (x < 0 || x >= 24) {
            return false;
        } else if (y >= 0 && y < 16) {
            this.tileEntity.flagColors[x + 24 * y] = value;
            return true;
        } else {
            return false;
        }
    }

    public void snapToPixel(int x, int y) {
        this.pixelX =
                (int) ((this.screen.mc.controllerInput.cursorX - (double) this.canvasX) / 4.0);
        this.pixelY =
                (int) ((this.screen.mc.controllerInput.cursorY - (double) this.canvasY) / 4.0);
        this.pixelX += x;
        this.pixelY += y;
        if (this.pixelX > 24 - 1) {
            this.pixelX -= 24;
        } else if (this.pixelX < 0) {
            this.pixelX += 24;
        }

        if (this.pixelY > 16 - 1) {
            this.pixelY -= 16;
        } else if (this.pixelY < 0) {
            this.pixelY += 16;
        }

        this.screen.mc.controllerInput.cursorX =
                (double) (this.canvasX + this.pixelX * 4) + 4.0 / 2.0;
        this.screen.mc.controllerInput.cursorY =
                (double) (this.canvasY + this.pixelY * 4) + 4.0 / 2.0;
    }
}
