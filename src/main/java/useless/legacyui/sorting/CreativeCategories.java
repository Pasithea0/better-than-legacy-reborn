package useless.legacyui.sorting;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogicAlgae;
import net.minecraft.core.block.BlockLogicBedrock;
import net.minecraft.core.block.BlockLogicButton;
import net.minecraft.core.block.BlockLogicCactus;
import net.minecraft.core.block.BlockLogicChest;
import net.minecraft.core.block.BlockLogicClay;
import net.minecraft.core.block.BlockLogicCobweb;
import net.minecraft.core.block.BlockLogicDispenser;
import net.minecraft.core.block.BlockLogicDoor;
import net.minecraft.core.block.BlockLogicFarmland;
import net.minecraft.core.block.BlockLogicFence;
import net.minecraft.core.block.BlockLogicFenceChainlink;
import net.minecraft.core.block.BlockLogicFenceGate;
import net.minecraft.core.block.BlockLogicFlower;
import net.minecraft.core.block.BlockLogicFurnace;
import net.minecraft.core.block.BlockLogicGlass;
import net.minecraft.core.block.BlockLogicGlowStone;
import net.minecraft.core.block.BlockLogicGrass;
import net.minecraft.core.block.BlockLogicIce;
import net.minecraft.core.block.BlockLogicJukebox;
import net.minecraft.core.block.BlockLogicLadder;
import net.minecraft.core.block.BlockLogicLamp;
import net.minecraft.core.block.BlockLogicLayerBase;
import net.minecraft.core.block.BlockLogicLeavesBase;
import net.minecraft.core.block.BlockLogicLever;
import net.minecraft.core.block.BlockLogicLog;
import net.minecraft.core.block.BlockLogicMesh;
import net.minecraft.core.block.BlockLogicMobSpawner;
import net.minecraft.core.block.BlockLogicMoss;
import net.minecraft.core.block.BlockLogicMotionSensor;
import net.minecraft.core.block.BlockLogicMud;
import net.minecraft.core.block.BlockLogicNote;
import net.minecraft.core.block.BlockLogicPathDirt;
import net.minecraft.core.block.BlockLogicPressurePlate;
import net.minecraft.core.block.BlockLogicPumpkin;
import net.minecraft.core.block.BlockLogicRail;
import net.minecraft.core.block.BlockLogicRedstone;
import net.minecraft.core.block.BlockLogicSign;
import net.minecraft.core.block.BlockLogicSlab;
import net.minecraft.core.block.BlockLogicSnow;
import net.minecraft.core.block.BlockLogicSoulSand;
import net.minecraft.core.block.BlockLogicSpikes;
import net.minecraft.core.block.BlockLogicSponge;
import net.minecraft.core.block.BlockLogicStairs;
import net.minecraft.core.block.BlockLogicStone;
import net.minecraft.core.block.BlockLogicTNT;
import net.minecraft.core.block.BlockLogicTorch;
import net.minecraft.core.block.BlockLogicTorchRedstone;
import net.minecraft.core.block.BlockLogicTrapDoor;
import net.minecraft.core.block.BlockLogicTrommel;
import net.minecraft.core.block.BlockLogicWool;
import net.minecraft.core.block.BlockLogicWorkbench;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.piston.BlockLogicPistonBase;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemArmor;
import net.minecraft.core.item.ItemBoat;
import net.minecraft.core.item.ItemBow;
import net.minecraft.core.item.ItemBucket;
import net.minecraft.core.item.ItemDoor;
import net.minecraft.core.item.ItemFireStriker;
import net.minecraft.core.item.ItemFishingRod;
import net.minecraft.core.item.ItemFlag;
import net.minecraft.core.item.ItemFood;
import net.minecraft.core.item.ItemHandCannonLoaded;
import net.minecraft.core.item.ItemHandCannonUnloaded;
import net.minecraft.core.item.ItemLabel;
import net.minecraft.core.item.ItemMinecart;
import net.minecraft.core.item.ItemPaintBrush;
import net.minecraft.core.item.ItemPainting;
import net.minecraft.core.item.ItemQuiver;
import net.minecraft.core.item.ItemQuiverEndless;
import net.minecraft.core.item.ItemSaddle;
import net.minecraft.core.item.ItemSign;
import net.minecraft.core.item.ItemWandSpawner;
import net.minecraft.core.item.Items;
import net.minecraft.core.item.tool.ItemTool;
import net.minecraft.core.item.tool.ItemToolShears;
import net.minecraft.core.item.tool.ItemToolSword;

import useless.legacyui.LegacyUI;
import useless.legacyui.sorting.item.ItemCategoryBuilder;

/**
 * The seven built-in creative tab builders, in declaration order.
 *
 * <p>Content only: registering them is {@code api.LegacyUIPlugin}'s job, and building them into
 * tabs happens in {@link CategoryRegistry#build()}.
 */
public final class CreativeCategories {
    private CreativeCategories() {}

    // creative

    public static final ItemCategoryBuilder equipment =
            new ItemCategoryBuilder(LegacyUI.MOD_ID)
                    .addClass(ItemTool.class)
                    .addClass(ItemToolSword.class)
                    .addClass(ItemFishingRod.class)
                    .addClass(ItemBow.class)
                    .addItem(Items.AMMO_ARROW)
                    .addItem(Items.AMMO_ARROW_GOLD)
                    .addItem(Items.AMMO_ARROW_PURPLE)
                    .addClass(ItemHandCannonLoaded.class)
                    .addClass(ItemHandCannonUnloaded.class)
                    .addItem(Items.AMMO_CHARGE_EXPLOSIVE)
                    .addClass(ItemFireStriker.class)
                    .addClass(ItemBucket.class)
                    .addClass(ItemLabel.class)
                    .addClass(ItemToolShears.class)
                    .addItem(Items.TOOL_COMPASS)
                    .addItem(Items.TOOL_CLOCK)
                    .addItem(Items.TOOL_CALENDAR)
                    .addItem(Items.MAP)
                    .addClass(ItemArmor.class)
                    .addItem(Items.ARMOR_BOOTS_ICESKATES)
                    .addClass(ItemQuiver.class)
                    .addClass(ItemQuiverEndless.class)
                    .addClass(ItemPaintBrush.class)
                    .addClass(ItemWandSpawner.class)
                    .addItem(Items.JAR)
                    .setIcon("legacyui:gui/icon/tools")
                    .setTranslationKey("equipment");
    public static final ItemCategoryBuilder food =
            new ItemCategoryBuilder(LegacyUI.MOD_ID)
                    .addClass(ItemFood.class)
                    .addItem(Items.FOOD_CAKE)
                    .addItem(Items.FOOD_PUMPKIN_PIE)
                    .setIcon("legacyui:gui/icon/health")
                    .setTranslationKey("food");
    public static final ItemCategoryBuilder redstoneTransit =
            new ItemCategoryBuilder(LegacyUI.MOD_ID)
                    .addClass(BlockLogicRail.class)
                    .addClass(BlockLogicRedstone.class, true)
                    .addItem(Items.DUST_REDSTONE)
                    .addClass(BlockLogicTorchRedstone.class)
                    .addClass(BlockLogicTNT.class)
                    .addClass(BlockLogicDispenser.class)
                    .addItem(Blocks.DISPENSER_COBBLE_STONE)
                    .addItem(Blocks.ACTIVATOR)
                    .addClass(BlockLogicNote.class)
                    .addClass(BlockLogicSpikes.class)
                    .addClass(BlockLogicMesh.class)
                    .addItem(Items.REPEATER)
                    .addClass(ItemMinecart.class)
                    .addClass(ItemBoat.class)
                    .addClass(ItemSaddle.class)
                    .addClass(BlockLogicPistonBase.class)
                    .addClass(BlockLogicMotionSensor.class)
                    .addClass(BlockLogicDoor.class, true)
                    .addClass(ItemDoor.class, true)
                    .addClass(BlockLogicTrapDoor.class, true)
                    .addClass(BlockLogicLamp.class)
                    .addClass(BlockLogicLever.class)
                    .addClass(BlockLogicButton.class)
                    .addClass(BlockLogicPressurePlate.class)
                    .addClass(BlockLogicSpikes.class)
                    .addItem(Items.BASKET)
                    .setIcon("legacyui:gui/icon/redstonerail")
                    .setTranslationKey("redstone");
    public static final ItemCategoryBuilder natural =
            new ItemCategoryBuilder(LegacyUI.MOD_ID)
                    .addClass(BlockLogicLeavesBase.class)
                    .addClass(BlockLogicPathDirt.class)
                    .addClass(BlockLogicLog.class)
                    .addClass(BlockLogicMud.class)
                    .addClass(BlockLogicFlower.class)
                    .addClass(BlockLogicStone.class)
                    .addClass(BlockLogicLayerBase.class)
                    .addClass(BlockLogicMoss.class)
                    .addClass(BlockLogicAlgae.class)
                    .addClass(BlockLogicSoulSand.class)
                    .addItem(Blocks.COBBLE_NETHERRACK)
                    .addItem(Blocks.PUMPKIN)
                    .addClass(BlockLogicIce.class)
                    .addItem(Blocks.OBSIDIAN)
                    .addClass(BlockLogicGlowStone.class)
                    .addClass(BlockLogicBedrock.class)
                    .addClass(BlockLogicClay.class)
                    .addClass(BlockLogicSnow.class)
                    .addClass(BlockLogicSponge.class)
                    .addClass(BlockLogicCactus.class)
                    .addClass(BlockLogicCobweb.class)
                    .excludeItem(Blocks.SPIKES.asItem())
                    .addItem(Blocks.MARBLE)
                    .addItem(Blocks.SLATE)
                    .addItem(Blocks.SANDSTONE)
                    .addClass(BlockLogicGrass.class)
                    .addItem(Blocks.DIRT)
                    .addItem(Blocks.DIRT_SCORCHED)
                    .addItem(Blocks.DIRT_SCORCHED_RICH)
                    .addClass(BlockLogicFarmland.class)
                    .addItem(Blocks.BONESHALE)
                    .addKeyword("tile.ore.")
                    .setIcon("legacyui:gui/icon/grass")
                    .excludeItem(Blocks.DISPENSER_COBBLE_STONE.asItem())
                    .excludeItem(Blocks.ACTIVATOR.asItem())
                    .setTranslationKey("natural");
    public static final ItemCategoryBuilder otherBlocks =
            new ItemCategoryBuilder(LegacyUI.MOD_ID)
                    .excludeItem(Blocks.TORCH_REDSTONE_IDLE.asItem())
                    .excludeItem(Blocks.TORCH_REDSTONE_ACTIVE.asItem())
                    .excludeItem(Blocks.LEVER_COBBLE_STONE.asItem())
                    .excludeItem(Blocks.PRESSURE_PLATE_STONE.asItem())
                    .excludeItem(Blocks.PRESSURE_PLATE_COBBLE_STONE.asItem())
                    .excludeItem(Blocks.PRESSURE_PLATE_PLANKS_OAK.asItem())
                    .excludeItem(Blocks.PRESSURE_PLATE_PLANKS_OAK_PAINTED.asItem())
                    .addClass(BlockLogicWool.class)
                    .addClass(BlockLogicFence.class)
                    .addClass(BlockLogicFenceGate.class)
                    .addClass(BlockLogicFenceChainlink.class)
                    .addClass(BlockLogicTorch.class)
                    .addClass(BlockLogicLadder.class)
                    .addClass(BlockLogicSlab.class)
                    .addClass(BlockLogicStairs.class)
                    .addClass(BlockLogicGlass.class)
                    .addClass(BlockLogicPumpkin.class)
                    .addClass(BlockLogicTrommel.class)
                    .addClass(BlockLogicWorkbench.class)
                    .addClass(BlockLogicChest.class)
                    .addClass(BlockLogicSign.class)
                    .addClass(BlockLogicFurnace.class)
                    .addClass(BlockLogicJukebox.class)
                    .addClass(ItemSign.class)
                    .addClass(ItemPainting.class)
                    .addClass(ItemFlag.class)
                    .addItem(Items.ROPE)
                    .addItem(Items.SEAT)
                    .addClass(BlockLogicDoor.class, true)
                    .addClass(ItemDoor.class, false)
                    .addClass(BlockLogicTrapDoor.class, true)
                    .addClass(BlockLogicMobSpawner.class)
                    .addItem(Blocks.MOBSPAWNER_DEACTIVATED)
                    .addItem(Blocks.PERMAICE)
                    .addItem(Blocks.PILLAR_MARBLE)
                    .addItem(Items.BED)
                    .addItem(Items.LANTERN_FIREFLY_RED)
                    .addItem(Items.LANTERN_FIREFLY_BLUE)
                    .addItem(Items.LANTERN_FIREFLY_GREEN)
                    .addItem(Items.LANTERN_FIREFLY_ORANGE)
                    .addKeyword("tile.block.")
                    .addKeyword(".polished")
                    .addKeyword(".cobble.")
                    .addKeyword(".planks.")
                    .addKeyword("tile.brick.")
                    .excludeItem(Blocks.DISPENSER_COBBLE_STONE.asItem())
                    .excludeItem(Blocks.ACTIVATOR.asItem())
                    .setIcon("legacyui:gui/icon/bricks")
                    .setTranslationKey("construction");
    public static final ItemCategoryBuilder misc =
            new ItemCategoryBuilder(LegacyUI.MOD_ID)
                    .addClass(Block.class)
                    .addClass(Item.class)
                    .excludeModdedItems()
                    .setIcon("legacyui:gui/icon/painting")
                    .setTranslationKey("misc");
    public static final ItemCategoryBuilder modded =
            new ItemCategoryBuilder(LegacyUI.MOD_ID)
                    .isDebug()
                    .setIcon("legacyui:gui/icon/modded")
                    .setTranslationKey("modded")
                    .isModded();
}
