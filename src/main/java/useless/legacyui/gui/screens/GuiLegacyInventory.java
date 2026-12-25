package useless.legacyui.gui.screens;

import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.gui.ListLayout;
import net.minecraft.client.gui.container.ScreenInventory;
import net.minecraft.client.input.controller.ControllerInput;
import net.minecraft.client.render.EntityRendererDispatcher;
import net.minecraft.client.render.Lighting;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.renderer.State;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.lang.I18n;
import net.minecraft.core.player.gamemode.Gamemodes;

import org.lwjgl.opengl.GL11;

import useless.legacyui.LegacySounds;
import useless.legacyui.gui.ControllerNavigable;
import useless.legacyui.gui.console.MenuScale;
import useless.legacyui.gui.elements.GuiButtonPrompt;
import useless.legacyui.mixins.gui.GuiInventoryAccessor;
import useless.legacyui.settings.LegacySettings;

import java.util.ArrayList;
import java.util.List;

public class GuiLegacyInventory extends ScreenInventory implements ControllerNavigable {
    private static int GUIx;
    private static int GUIy;
    protected ButtonElement craftButton;
    protected Player player;
    public List<GuiButtonPrompt> prompts = new ArrayList<>();

    public GuiLegacyInventory(Player player) {
        super(player);
        this.xSize = 176;
        this.ySize = 176;
        this.overlayButtonsLayout =
                new ListLayout(this)
                        .setAlign(0.5, 0.5)
                        .setVertical(false)
                        .setElementSize(11, 11)
                        .setOffset(-(this.xSize / 2), -(this.ySize / 2) - 10)
                        .setMargin(1);
        this.player = player;
        this.inventorySlots = Gamemodes.SURVIVAL.getInventoryMenu(player.inventory);
    }

    public void init() {
        super.init();
        GUIx = (this.width - this.xSize) / 2;
        GUIy = (this.height - this.ySize) / 2;
        ButtonElement armorButton = ((GuiInventoryAccessor) (Object) this).getArmorButton();
        if (armorButton != null) {
            armorButton.xPosition += 44;
            armorButton.yPosition -= 5;
        }

        this.craftButton = new ButtonElement(10, GUIx + 138, GUIy + 33, 20, 21, "");
        this.craftButton.visible = false;
        this.buttons.add(this.craftButton);
        I18n translator = I18n.getInstance();
        this.prompts.clear();
        this.prompts.add(
                new GuiButtonPrompt(
                        101,
                        50,
                        this.height - 30,
                        3,
                        translator.translateKey("legacyui.prompt.select"),
                        new int[] {0}));
        this.prompts.add(
                new GuiButtonPrompt(
                        102,
                        this.prompts.get(this.prompts.size() - 1).xPosition
                                + this.prompts.get(this.prompts.size() - 1).width
                                + 3,
                        this.height - 30,
                        3,
                        translator.translateKey("legacyui.prompt.back"),
                        new int[] {1}));
        this.prompts.add(
                new GuiButtonPrompt(
                        103,
                        this.prompts.get(this.prompts.size() - 1).xPosition
                                + this.prompts.get(this.prompts.size() - 1).width
                                + 3,
                        this.height - 30,
                        3,
                        translator.translateKey("legacyui.prompt.halfstack"),
                        new int[] {2}));
        this.prompts.add(
                new GuiButtonPrompt(
                        104,
                        this.prompts.get(this.prompts.size() - 1).xPosition
                                + this.prompts.get(this.prompts.size() - 1).width
                                + 3,
                        this.height - 30,
                        3,
                        translator.translateKey("legacyui.prompt.movestack"),
                        new int[] {3}));
        this.prompts.add(
                new GuiButtonPrompt(
                        105,
                        this.prompts.get(this.prompts.size() - 1).xPosition
                                + this.prompts.get(this.prompts.size() - 1).width
                                + 3,
                        this.height - 30,
                        3,
                        translator.translateKey("legacyui.prompt.sort"),
                        new int[] {8}));
    }

    protected void buttonClicked(ButtonElement guibutton) {
        super.buttonClicked(guibutton);
        if (guibutton == this.craftButton) {
            this.openCrafting();
        }
    }

    protected void openCrafting() {
        LegacySounds.setVolume(0.0F);
        this.removed();
        this.mc.displayScreen(new GuiLegacyCrafting(this.player, 4));
        LegacySounds.setVolume(1.0F);
    }

    protected void openCreative() {
        LegacySounds.setVolume(0.0F);
        this.removed();
        this.mc.displayScreen(new GuiLegacyCreative(this.player));
        LegacySounds.setVolume(1.0F);
    }

    public void render(int mx, int my, float partialTick) {
        super.render(mx, my, partialTick);
        this.mc.textureManager.loadTexture(LegacySettings.guiTexture("legacyinventory")).bind();
        this.drawTexturedModalRect(
                this.craftButton.xPosition,
                this.craftButton.yPosition,
                177,
                this.craftButton.isHovered(mx, my) ? 77 : 54,
                this.craftButton.width,
                this.craftButton.height);

        for (GuiButtonPrompt prompt : this.prompts) {
            prompt.drawPrompt(this.mc, mx, my);
        }
    }

    protected void drawGuiContainerForegroundLayer() {}

    protected void drawGuiContainerBackgroundLayer(float renderPartialTick) {
        this.mc.textureManager.loadTexture(LegacySettings.guiTexture("legacyinventory")).bind();
        this.drawTexturedModalRect(GUIx, GUIy, 0, 0, this.xSize, this.ySize);
        this.renderPlayerDoll();
        this.drawStringNoShadow(
                this.fontRenderer,
                I18n.getInstance().translateKey("legacyui.guilabel.inventory"),
                GUIx + 8,
                GUIy + 82,
                LegacySettings.guiTextColor());
    }

    private void renderPlayerDoll() {
        GLRenderer.enableState(State.DEPTH_TEST);
        GLRenderer.pushFrame();
        float guiScale =
                (float) this.mc.resolution.getScale()
                        * (MenuScale.isScaled(this) ? MenuScale.get(this) : 1.0F);
        int boxX = GUIx + 55;
        int boxYTop = GUIy;
        int boxWidth = 80;
        int boxHeight = 82;
        int windowHeight = this.mc.resolution.getHeightScreenCoords();
        int scissorX = Math.round((float) boxX * guiScale);
        int scissorY = Math.round((float) windowHeight - (float) (boxYTop + 82) * guiScale);
        int scissorW = Math.round(80.0F * guiScale);
        int scissorH = Math.round(82.0F * guiScale);
        GL11.glEnable(3089);
        GL11.glScissor(scissorX, scissorY, scissorW, scissorH);
        GLRenderer.modelM4f().translate((float) (GUIx + 51 + 44), (float) (GUIy + 75 - 5), 50.0F);
        float f1 = 30.0F;
        GLRenderer.modelM4f().scale(-30.0F, 30.0F, 30.0F);
        GLRenderer.modelM4f().rotate((float) Math.toRadians(180.0), 0.0F, 0.0F, 1.0F);
        float f2 = this.mc.thePlayer.yBodyRot;
        float f3 = this.mc.thePlayer.yRot;
        float f4 = this.mc.thePlayer.xRot;
        float f5 = (float) (GUIx + 51 + 44) - this.xSize_lo;
        float f6 = (float) (GUIy + 75 - 50 - 5) - this.ySize_lo;
        GLRenderer.modelM4f().rotate((float) Math.toRadians(135.0), 0.0F, 1.0F, 0.0F);
        Lighting.enableLight();
        GLRenderer.modelM4f().rotate((float) Math.toRadians(-135.0), 0.0F, 1.0F, 0.0F);
        GLRenderer.modelM4f()
                .rotate(
                        (float)
                                Math.toRadians(
                                        (double)
                                                (-((float) Math.atan((double) (f6 / 40.0F)))
                                                        * 20.0F)),
                        1.0F,
                        0.0F,
                        0.0F);
        this.mc.thePlayer.yBodyRot = (float) Math.atan((double) (f5 / 40.0F)) * 20.0F;
        this.mc.thePlayer.yRot = (float) Math.atan((double) (f5 / 40.0F)) * 40.0F;
        this.mc.thePlayer.xRot = -((float) Math.atan((double) (f6 / 40.0F))) * 20.0F;
        this.mc.thePlayer.entityBrightness = 1.0F;
        GLRenderer.modelM4f().translate(0.0F, this.mc.thePlayer.heightOffset, 0.0F);
        EntityRendererDispatcher.instance.viewLerpYaw = 180.0F;
        boolean shadows = EntityRenderer.renderShadows;
        EntityRenderer.renderShadows = false;
        EntityRendererDispatcher.instance.renderEntityWithPosYaw(
                GLRenderer.getTessellator(), this.mc.thePlayer, 0.0, 0.0, 0.0, 0.0F, 1.0F);
        EntityRenderer.renderShadows = shadows;
        this.mc.thePlayer.entityBrightness = 0.0F;
        this.mc.thePlayer.yBodyRot = f2;
        this.mc.thePlayer.yRot = f3;
        this.mc.thePlayer.xRot = f4;
        GL11.glDisable(3089);
        GLRenderer.popFrame();
        Lighting.disable();
    }

    public void guiSpecificControllerInput(ControllerInput controllerInput) {
        super.guiSpecificControllerInput(controllerInput);
    }

    @Override
    public boolean playDefaultPressSound() {
        return true;
    }

    @Override
    public boolean enableDefaultSnapping() {
        return true;
    }
}
