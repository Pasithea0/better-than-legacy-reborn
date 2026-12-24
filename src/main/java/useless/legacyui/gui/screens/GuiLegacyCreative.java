package useless.legacyui.gui.screens;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.gui.container.ScreenInventory;
import net.minecraft.client.input.InputType;
import net.minecraft.client.input.controller.ControllerInput;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.texture.stitcher.IconCoordinate;
import net.minecraft.core.InventoryAction;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.lang.I18n;
import net.minecraft.core.util.helper.Color;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import useless.legacyui.LegacySoundManager;
import useless.legacyui.gui.IGuiController;
import useless.legacyui.gui.containers.LegacyContainerPlayerCreative;
import useless.legacyui.gui.elements.GuiButtonPrompt;
import useless.legacyui.gui.elements.GuiRegion;
import useless.legacyui.helper.KeyboardHelper;
import useless.legacyui.helper.RepeatInputHandler;
import useless.legacyui.settings.LegacySettings;
import useless.legacyui.sorting.LegacyCategoryManager;

public class GuiLegacyCreative extends ScreenInventory implements IGuiController {
   private final Player player;
   private int GUIx;
   private int GUIy;
   private static final int guiTextureWidth = 512;
   private static final int tabWidth = 35;
   public static int currentTab = 0;
   public static int currentRow = 0;
   private static float scrollProgress = 0.0F;
   public static LegacyContainerPlayerCreative container;
   protected GuiRegion scrollBar;
   protected GuiRegion bottomCreativeSlots;
   protected GuiRegion topCreativeSlots;
   protected ButtonElement clearButton;
   protected ButtonElement craftButton;
   protected ButtonElement[] tabButtons = new ButtonElement[8];
   protected ButtonElement lastPageButton;
   protected ButtonElement nextPageButton;
   public List<GuiButtonPrompt> prompts = new ArrayList<>();

   public GuiLegacyCreative(Player player) {
      super(player);
      this.player = player;
      container = (LegacyContainerPlayerCreative)player.containerMenu;
   }

   public void scrollTab(int direction) {
      if (direction > 0) {
         while (direction > 0) {
            this.selectTab(currentTab + 1);
            direction--;
         }
      } else if (direction < 0) {
         while (direction < 0) {
            this.selectTab(currentTab - 1);
            direction++;
         }
      }
   }

   public void selectTab(int value) {
      if (currentTab != value) {
         LegacySoundManager.play.focus(true);
      }

      currentTab = value;
      int tabAmount = LegacyCategoryManager.getCreativeCategories().size();
      if (currentTab > tabAmount - 1) {
         currentTab -= tabAmount;
      } else if (currentTab < 0) {
         currentTab += tabAmount;
      }

      currentTab = Math.min(currentTab, tabAmount - 1);
      this.selectRow(0);
      this.setContainerSlots();
   }

   public void selectRow(int value) {
      boolean doContainer = value != currentRow;
      currentRow = value;
      currentRow = Math.min(currentRow, LegacyContainerPlayerCreative.getTotalRows() - 6);
      currentRow = Math.max(currentRow, 0);
      if (doContainer) {
         this.setContainerSlots();
      }
   }

   public void handleInputs() {
      this.selectRow(currentRow + -Mouse.getDWheel());
      boolean shifted = Keyboard.isKeyDown(Keyboard.KEY_LSHIFT);
      if ((
            KeyboardHelper.repeatInput(GameSettings.KEY_RIGHT.getKeyCode(), 166, 150)
               || KeyboardHelper.repeatInput(GameSettings.KEY_LOOK_RIGHT.getKeyCode(), 166, 150)
         )
         && shifted) {
         this.scrollTab(1);
      }

      if ((
            KeyboardHelper.repeatInput(GameSettings.KEY_LEFT.getKeyCode(), 166, 150)
               || KeyboardHelper.repeatInput(GameSettings.KEY_LOOK_LEFT.getKeyCode(), 166, 150)
         )
         && shifted) {
         this.scrollTab(-1);
      }
   }

   protected void buttonClicked(ButtonElement guibutton) {
      super.buttonClicked(guibutton);
      boolean shifted = Keyboard.isKeyDown(Keyboard.KEY_LSHIFT);
      if (guibutton == this.clearButton) {
         if (this.mc.inputType == InputType.CONTROLLER) {
            boolean hotbarCleared = true;

            for (int i = 0; i < 9; i++) {
               hotbarCleared = hotbarCleared && this.player.inventory.mainInventory[i] == null;
            }

            if (hotbarCleared) {
               this.clearInventory();
            } else {
               this.clearHotbar();
            }
         } else if (shifted) {
            this.clearInventory();
         } else {
            this.clearHotbar();
         }
      }

      if (guibutton == this.craftButton) {
         this.openInventory();
      }

      for (int i = 0; i < this.tabButtons.length; i++) {
         if (this.tabButtons[i] == guibutton) {
            this.selectTab(getPageNumber() * 8 + i);
         }
      }

      if (guibutton == this.nextPageButton) {
         this.selectPage(getPageNumber() + 1);
      }

      if (guibutton == this.lastPageButton) {
         this.selectPage(getPageNumber() - 1);
      }
   }

   private void clearInventory() {
      for (int i = 0; i < container.getCreativeSlotsStart(); i++) {
         this.mc.playerController.handleInventoryMouseClick(container.containerId, InventoryAction.CREATIVE_DELETE, new int[]{i}, this.player);
      }
   }

   private void clearHotbar() {
      for (int i = container.getCreativeSlotsStart() - 9; i < container.getCreativeSlotsStart(); i++) {
         this.mc.playerController.handleInventoryMouseClick(container.containerId, InventoryAction.CREATIVE_DELETE, new int[]{i}, this.player);
      }
   }

   protected void openInventory() {
      LegacySoundManager.volume = 0.0F;
      this.removed();
      this.mc.displayScreen(new GuiLegacyInventory(this.player));
      LegacySoundManager.volume = 1.0F;
   }

   public void setContainerSlots() {
      for (int i = 0; i < this.tabButtons.length; i++) {
         this.tabButtons[i].enabled = getPageNumber() * 8 + i < LegacyCategoryManager.getCreativeCategories().size();
      }

      container.setSlots();
   }

   public void init() {
      super.init();

      for (ButtonElement button : this.buttons) {
         button.visible = false;
         button.enabled = false;
      }

      this.buttons.clear();
      this.xSize = 273;
      this.ySize = 184;
      this.GUIx = (this.width - this.xSize) / 2;
      this.GUIy = (this.height - this.ySize) / 2;

      for (int i = 0; i < this.tabButtons.length; i++) {
         this.tabButtons[i] = new ButtonElement(this.buttons.size() + 2, this.GUIx + 34 * i, this.GUIy, 34, 24, "");
         this.tabButtons[i].mute();
         this.tabButtons[i].visible = false;
         this.buttons.add(this.tabButtons[i]);
      }

      this.scrollBar = new GuiRegion(100, this.GUIx + 251, this.GUIy + 43, 15, 112);
      this.bottomCreativeSlots = new GuiRegion(101, this.GUIx + 11, this.GUIy + 135, 234, 18);
      this.topCreativeSlots = new GuiRegion(101, this.GUIx + 11, this.GUIy + 45, 234, 18);
      this.clearButton = new ButtonElement(this.buttons.size() + 1, this.GUIx + 221, this.GUIy + 158, 20, 20, "X");
      this.clearButton.visible = false;
      this.buttons.add(this.clearButton);
      this.craftButton = new ButtonElement(this.buttons.size() + 1, this.GUIx + 31, this.GUIy + 158, 20, 20, "");
      this.craftButton.visible = false;
      this.buttons.add(this.craftButton);
      this.nextPageButton = new ButtonElement(this.buttons.size() + 1, this.GUIx + this.xSize + 2, this.GUIy + 4, 20, 20, ">");
      this.nextPageButton.visible = LegacyCategoryManager.getCreativeCategories().size() > 8;
      this.buttons.add(this.nextPageButton);
      this.lastPageButton = new ButtonElement(this.buttons.size() + 1, this.GUIx - 22, this.GUIy + 4, 20, 20, "<");
      this.lastPageButton.visible = LegacyCategoryManager.getCreativeCategories().size() > 8;
      this.buttons.add(this.lastPageButton);
      I18n translator = I18n.getInstance();
      this.prompts.clear();
      this.prompts.add(new GuiButtonPrompt(101, 50, this.height - 30, 3, translator.translateKey("legacyui.prompt.select"), new int[]{0}));
      this.prompts
         .add(
            new GuiButtonPrompt(
               102,
               this.prompts.get(this.prompts.size() - 1).xPosition + this.prompts.get(this.prompts.size() - 1).width + 3,
               this.height - 30,
               3,
               translator.translateKey("legacyui.prompt.takestack"),
               new int[]{2}
            )
         );
      this.prompts
         .add(
            new GuiButtonPrompt(
               103,
               this.prompts.get(this.prompts.size() - 1).xPosition + this.prompts.get(this.prompts.size() - 1).width + 3,
               this.height - 30,
               3,
               translator.translateKey("legacyui.prompt.back"),
               new int[]{1}
            )
         );
      this.prompts
         .add(
            new GuiButtonPrompt(
               104,
               this.prompts.get(this.prompts.size() - 1).xPosition + this.prompts.get(this.prompts.size() - 1).width + 3,
               this.height - 30,
               3,
               translator.translateKey("legacyui.prompt.tabselect"),
               new int[]{9, 10}
            )
         );
      this.selectTab(0);
      this.selectRow(0);
      this.setContainerSlots();
   }

   public void render(int mx, int my, float partialTick) {
      this.handleInputs();
      if (this.scrollBar.isHovered(mx, my) && Mouse.isButtonDown(0)) {
         scrollProgress = (float)(my - this.scrollBar.getY()) / (float)(Object)this.scrollBar.getHeight();
         this.selectRow(Math.round((float)(LegacyContainerPlayerCreative.getTotalRows() - LegacyContainerPlayerCreative.slotsTall) * scrollProgress));
         if (LegacyContainerPlayerCreative.getTotalRows() <= LegacyContainerPlayerCreative.slotsTall) {
            scrollProgress = 0.0F;
         }

         this.setContainerSlots();
      }

      if (this.mc.inputType == InputType.CONTROLLER
         && this.scrollBar.isHovered((int)(Object)this.mc.controllerInput.cursorX, (int)(Object)this.mc.controllerInput.cursorY)
         && this.mc.controllerInput.buttonA.isPressed()) {
         scrollProgress = (float)((this.mc.controllerInput.cursorY - (double)(Object)this.scrollBar.getY()) / (double)(Object)this.scrollBar.getHeight());
         this.selectRow(Math.round((float)(LegacyContainerPlayerCreative.getTotalRows() - LegacyContainerPlayerCreative.slotsTall) * scrollProgress));
         if (LegacyContainerPlayerCreative.getTotalRows() <= LegacyContainerPlayerCreative.slotsTall) {
            scrollProgress = 0.0F;
         }

         this.setContainerSlots();
      }

      super.render(mx, my, partialTick);
      GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.textureManager.loadTexture(LegacySettings.guiTexture("legacycreative")).bind();
      UtilGui.drawTexturedModalRect(
         this,
         (double)(Object)this.craftButton.xPosition,
         (double)(Object)this.craftButton.yPosition,
         this.craftButton.isHovered(mx, my) ? (double)(186 + this.craftButton.width) : 186.0,
         184.0,
         (double)(Object)this.craftButton.width,
         (double)(Object)this.craftButton.height,
         0.001953125
      );
      UtilGui.drawTexturedModalRect(
         this,
         (double)(Object)this.clearButton.xPosition,
         (double)(Object)this.clearButton.yPosition,
         this.clearButton.isHovered(mx, my) ? (double)(146 + this.clearButton.width) : 146.0,
         184.0,
         (double)(Object)this.clearButton.width,
         (double)(Object)this.clearButton.height,
         0.001953125
      );
      this.drawStringCenteredShadow(
         this.fontRenderer,
         this.clearButton.displayString,
         this.clearButton.xPosition + this.clearButton.width / 2,
         this.clearButton.yPosition + 6,
         ((Color)LegacySettings.GUI_PROMPT_COLOR.value).value
      );

      for (GuiButtonPrompt prompt : this.prompts) {
         prompt.drawPrompt(this.mc, mx, my);
      }
   }

   protected void drawGuiContainerForegroundLayer() {
   }

   protected void drawGuiContainerBackgroundLayer(float renderPartialTick) {
      GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      this.mc.textureManager.loadTexture(LegacySettings.guiTexture("legacycreative")).bind();
      UtilGui.drawTexturedModalRect(this, (double)(Object)this.GUIx, (double)(Object)this.GUIy, 0.0, 0.0, (double)(Object)this.xSize, (double)(Object)this.ySize, 0.001953125);
      UtilGui.drawTexturedModalRect(
         this, (double)(this.GUIx + 34 * (currentTab % 8)), (double)(this.GUIy - 2), (double)(35 * (currentTab % 8)), 215.0, 35.0, 30.0, 0.001953125
      );
      float scrollProgressLimited = (float)currentRow / (float)(LegacyContainerPlayerCreative.getTotalRows() - LegacyContainerPlayerCreative.slotsTall);
      UtilGui.drawTexturedModalRect(
         this,
         (double)(Object)this.scrollBar.xPosition,
         (double)(this.scrollBar.yPosition + (int)((float)(this.scrollBar.height - 15) * scrollProgressLimited)),
         131.0,
         184.0,
         15.0,
         15.0,
         0.001953125
      );
      int iconAmountToDraw = Math.min(LegacyCategoryManager.getCreativeCategories().size() - getPageNumber() * 8, 8);

      for (int i = 0; i < iconAmountToDraw; i++) {
         boolean isSelected = currentTab % 8 == i;
         if (isSelected) {
            double x0 = (double)(this.GUIx + 3 + 34 * i);
            double y0 = (double)(this.GUIy - 1);
            IconCoordinate coordinate = LegacyCategoryManager.getCreativeCategories().get(getPageNumber() * 8 + i).iconCoordinate;
            this.drawIconTextureDouble(x0, y0, x0 + 28.8F, y0 + 28.8F, 0.0, 0.0, (double)coordinate.width, (double)coordinate.height, coordinate);
         } else {
            double x0 = (double)(Object)this.GUIx + 5.5 + (double)(34 * i);
            double y0 = (double)(this.GUIy + 2);
            IconCoordinate coordinate = LegacyCategoryManager.getCreativeCategories().get(getPageNumber() * 8 + i).iconCoordinate;
            this.drawIconTextureDouble(x0, y0, x0 + 24.0, y0 + 24.0, 0.0, 0.0, (double)coordinate.width, (double)coordinate.height, coordinate);
         }
      }

      this.drawStringCenteredNoShadow(
         this.fontRenderer,
         LegacyCategoryManager.getCreativeCategories().get(currentTab).getTranslatedKey(),
         this.GUIx + this.xSize / 2,
         this.GUIy + 32,
         LegacySettings.guiTextColor()
      );
   }

   public void guiSpecificControllerInput(ControllerInput controllerInput) {
      super.guiSpecificControllerInput(controllerInput);
      if (controllerInput.buttonRightShoulder.pressedThisFrame()
         || controllerInput.buttonRightShoulder.isPressed()
            && RepeatInputHandler.doRepeatInput(-2, 166)
            && controllerInput.buttonRightShoulder.getHoldTime() > 3) {
         RepeatInputHandler.manualSuccess(-2);
         this.scrollTab(1);
      }

      if (controllerInput.buttonLeftShoulder.pressedThisFrame()
         || controllerInput.buttonLeftShoulder.isPressed() && RepeatInputHandler.doRepeatInput(-2, 166) && controllerInput.buttonLeftShoulder.getHoldTime() > 3
         )
       {
         RepeatInputHandler.manualSuccess(-2);
         this.scrollTab(-1);
      }

      if (controllerInput.joyRight.getY() >= 0.8F) {
         this.selectRow(currentRow + 1);
      }

      if (controllerInput.joyRight.getY() <= -0.8F) {
         this.selectRow(currentRow - 1);
      }

      if (this.bottomCreativeSlots.isHovered((int)(Object)this.mc.controllerInput.cursorX, (int)(Object)this.mc.controllerInput.cursorY)
         && this.mc.controllerInput.digitalPad.down.pressedThisFrame()) {
         this.selectRow(currentRow + 1);
      }

      if (this.topCreativeSlots.isHovered((int)(Object)this.mc.controllerInput.cursorX, (int)(Object)this.mc.controllerInput.cursorY)
         && this.mc.controllerInput.digitalPad.up.pressedThisFrame()) {
         this.selectRow(currentRow - 1);
      }
   }

   @Override
   public boolean playDefaultPressSound() {
      return false;
   }

   @Override
   public boolean enableDefaultSnapping() {
      if (this.bottomCreativeSlots.isHovered((int)(Object)this.mc.controllerInput.cursorX, (int)(Object)this.mc.controllerInput.cursorY)
         && this.mc.controllerInput.digitalPad.down.pressedThisFrame()) {
         return false;
      } else {
         return this.topCreativeSlots.isHovered((int)(Object)this.mc.controllerInput.cursorX, (int)(Object)this.mc.controllerInput.cursorY)
            ? !this.mc.controllerInput.digitalPad.up.pressedThisFrame()
            : true;
      }
   }

   public static int getPageNumber() {
      return currentTab / 8;
   }

   public void selectPage(int pageNumber) {
      int desiredPage = pageNumber;
      if (pageNumber < 0) {
         desiredPage = LegacyCategoryManager.getCreativeCategories().size() / 8;
      }

      if (desiredPage > LegacyCategoryManager.getCreativeCategories().size() / 8) {
         desiredPage = 0;
      }

      this.selectTab(desiredPage * 8);
   }

   public void updateOverlayButtons() {
   }

   protected void checkForArmor() {
   }
}
