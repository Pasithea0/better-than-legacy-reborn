package useless.legacyui.gui.elements;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiElement;

public class GuiRegion extends Gui implements GuiElement {
    public int width;
    public int height;
    public int xPosition;
    public int yPosition;
    public int id;

    public GuiRegion(int id, int xPosition, int yPosition, int width, int height) {
        this.id = id;
        this.xPosition = xPosition;
        this.yPosition = yPosition;
        this.width = width;
        this.height = height;
    }

    public boolean isHovered(int mouseX, int mouseY) {
        return mouseX >= this.xPosition
                && mouseY >= this.yPosition
                && mouseX < this.xPosition + this.width
                && mouseY < this.yPosition + this.height;
    }

    public void setX(int newX) {
        this.xPosition = newX;
    }

    public void setY(int newY) {
        this.yPosition = newY;
    }

    public void setWidth(int newWidth) {
        this.width = newWidth;
    }

    public void setHeight(int newHeight) {
        this.height = newHeight;
    }

    public int getX() {
        return this.xPosition;
    }

    public int getY() {
        return this.yPosition;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }
}
