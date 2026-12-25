package useless.legacyui.sorting;

import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogicButton;
import net.minecraft.core.block.BlockLogicButtonPainted;
import net.minecraft.core.block.BlockLogicChest;
import net.minecraft.core.block.BlockLogicDispenser;
import net.minecraft.core.block.BlockLogicFence;
import net.minecraft.core.block.BlockLogicFenceChainlink;
import net.minecraft.core.block.BlockLogicFenceGate;
import net.minecraft.core.block.BlockLogicIce;
import net.minecraft.core.block.BlockLogicLadder;
import net.minecraft.core.block.BlockLogicLamp;
import net.minecraft.core.block.BlockLogicLayerBase;
import net.minecraft.core.block.BlockLogicLever;
import net.minecraft.core.block.BlockLogicMesh;
import net.minecraft.core.block.BlockLogicNote;
import net.minecraft.core.block.BlockLogicPlanksPainted;
import net.minecraft.core.block.BlockLogicPressurePlate;
import net.minecraft.core.block.BlockLogicPressurePlatePainted;
import net.minecraft.core.block.BlockLogicPumpkin;
import net.minecraft.core.block.BlockLogicRail;
import net.minecraft.core.block.BlockLogicRedstone;
import net.minecraft.core.block.BlockLogicSlab;
import net.minecraft.core.block.BlockLogicSlabPainted;
import net.minecraft.core.block.BlockLogicSpikes;
import net.minecraft.core.block.BlockLogicSponge;
import net.minecraft.core.block.BlockLogicStairs;
import net.minecraft.core.block.BlockLogicTNT;
import net.minecraft.core.block.BlockLogicTorch;
import net.minecraft.core.block.BlockLogicWool;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.piston.BlockLogicPistonBase;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemBoat;
import net.minecraft.core.item.ItemBow;
import net.minecraft.core.item.ItemBucket;
import net.minecraft.core.item.ItemDye;
import net.minecraft.core.item.ItemFireStriker;
import net.minecraft.core.item.ItemFishingRod;
import net.minecraft.core.item.ItemFood;
import net.minecraft.core.item.ItemHandCannonLoaded;
import net.minecraft.core.item.ItemHandCannonUnloaded;
import net.minecraft.core.item.ItemLabel;
import net.minecraft.core.item.ItemMinecart;
import net.minecraft.core.item.ItemPaintBrush;
import net.minecraft.core.item.ItemPainting;
import net.minecraft.core.item.ItemQuiver;
import net.minecraft.core.item.ItemQuiverEndless;
import net.minecraft.core.item.ItemSign;
import net.minecraft.core.item.ItemSoup;
import net.minecraft.core.item.ItemStatue;
import net.minecraft.core.item.Items;
import net.minecraft.core.item.tool.ItemToolAxe;
import net.minecraft.core.item.tool.ItemToolHoe;
import net.minecraft.core.item.tool.ItemToolPickaxe;
import net.minecraft.core.item.tool.ItemToolShears;
import net.minecraft.core.item.tool.ItemToolShovel;
import net.minecraft.core.item.tool.ItemToolSword;
import net.minecraft.core.util.helper.DyeColor;

import useless.legacyui.LegacyUI;
import useless.legacyui.sorting.recipe.RecipeCategoryBuilder;
import useless.legacyui.sorting.recipe.RecipeGroupBuilder;

/**
 * The built-in recipe tabs: their category builders and every recipe group builder they own.
 *
 * <p>Flat on purpose. Fields are grouped by the old holder they came from ({@code recipeBasics} ->
 * {@code basics*}); {@code tools*} is declared before {@code armourCategory} because the armour
 * category reuses the tool groups.
 */
public final class RecipeCategories {
    private RecipeCategories() {}

    // recipeBasics

    public static final RecipeGroupBuilder basicsPlanks =
            new RecipeGroupBuilder()
                    .addItem(Blocks.PLANKS_OAK)
                    .addItemsWithMetaRange(Blocks.PLANKS_OAK_PAINTED.asItem(), 0, 16, false)
                    .skipDyeSynthesis();
    public static final RecipeGroupBuilder basicsTorches =
            new RecipeGroupBuilder()
                    .addClass(BlockLogicTorch.class)
                    .addItem(Items.STICK)
                    .excludeItem(Blocks.TORCH_REDSTONE_ACTIVE.asItem());
    public static final RecipeGroupBuilder basicsUtilityBlocks =
            new RecipeGroupBuilder()
                    .addItem(Blocks.WORKBENCH)
                    .addItem(Blocks.JUKEBOX)
                    .addItem(Blocks.FURNACE_BLAST_IDLE)
                    .addItem(Blocks.FURNACE_STONE_IDLE)
                    .addItem(Blocks.TROMMEL_IDLE);
    public static final RecipeGroupBuilder basicsChest =
            new RecipeGroupBuilder()
                    .addItem(Blocks.CHEST_PLANKS_OAK)
                    .addClass(BlockLogicChest.class)
                    .skipDyeSynthesis();
    public static final RecipeGroupBuilder basicsBed =
            new RecipeGroupBuilder().addItem(Items.BED).addItem(Items.SEAT);
    public static final RecipeGroupBuilder basicsFences =
            new RecipeGroupBuilder()
                    .addItem(Blocks.FENCE_PLANKS_OAK)
                    .addClass(BlockLogicFence.class)
                    .skipDyeSynthesis();
    public static final RecipeGroupBuilder basicsFencegates =
            new RecipeGroupBuilder()
                    .addItem(Blocks.FENCE_GATE_PLANKS_OAK)
                    .addClass(BlockLogicFenceGate.class)
                    .skipDyeSynthesis();
    public static final RecipeGroupBuilder basicsWoodStairs =
            new RecipeGroupBuilder()
                    .addItem(Blocks.STAIRS_PLANKS_OAK)
                    .addKeyword("stairs.planks")
                    .skipDyeSynthesis();
    public static final RecipeGroupBuilder basicsWoodSlabs =
            new RecipeGroupBuilder()
                    .addItem(Blocks.SLAB_PLANKS_OAK)
                    .addKeyword("slab.planks")
                    .skipDyeSynthesis();
    public static final RecipeGroupBuilder basicsLadders =
            new RecipeGroupBuilder()
                    .addItem(Blocks.LADDER_OAK)
                    .addItem(Items.ROPE)
                    .addClass(BlockLogicLadder.class)
                    .addClass(BlockLogicFenceChainlink.class);
    public static final RecipeGroupBuilder basicsDoors =
            new RecipeGroupBuilder().addItem(Items.DOOR_OAK).addKeyword("door").skipDyeSynthesis();
    public static final RecipeGroupBuilder basicsBooks =
            new RecipeGroupBuilder()
                    .addItem(Items.PAPER)
                    .addItem(Blocks.BOOKSHELF_PLANKS_OAK)
                    .addItem(Items.BOOK)
                    .addKeyword("paper");
    public static final RecipeGroupBuilder basicsWool =
            new RecipeGroupBuilder().addClass(BlockLogicWool.class).skipDyeSynthesis();
    public static final RecipeGroupBuilder basicsDisplay =
            new RecipeGroupBuilder()
                    .addItem(Items.SIGN)
                    .addClass(ItemSign.class)
                    .addClass(ItemPainting.class)
                    .skipDyeSynthesis();
    public static final RecipeCategoryBuilder basicsCategory =
            new RecipeCategoryBuilder(LegacyUI.MOD_ID)
                    .setTranslationKey("basics")
                    .setIcon("legacyui:gui/icon/planks")
                    .addRecipeGroupBuilders(
                            basicsPlanks,
                            basicsTorches,
                            basicsUtilityBlocks,
                            basicsChest,
                            basicsBed,
                            basicsFences,
                            basicsFencegates,
                            basicsWoodStairs,
                            basicsWoodSlabs,
                            basicsLadders,
                            basicsDoors,
                            basicsBooks,
                            basicsWool,
                            basicsDisplay);

    // recipeBricks

    public static final RecipeGroupBuilder bricksStoneStairs =
            new RecipeGroupBuilder()
                    .addItem(Blocks.STAIRS_BRICK_STONE)
                    .addKeyword(".stairs.")
                    .skipDyeSynthesis();
    public static final RecipeGroupBuilder bricksStoneSlabs =
            new RecipeGroupBuilder()
                    .addItem(Blocks.SLAB_BRICK_STONE)
                    .addKeyword(".slab.")
                    .skipDyeSynthesis();
    public static final RecipeGroupBuilder bricksAcidStones =
            new RecipeGroupBuilder()
                    .addItem(Blocks.STONE)
                    .addKeyword("basalt")
                    .addKeyword("granite")
                    .addKeyword("limestone")
                    .addKeyword("netherrack")
                    .addKeyword("permafrost")
                    .addKeyword("gloomstone")
                    .addKeyword("brimstone")
                    .excludeKeyword("cobble")
                    .excludeKeyword(".stairs.")
                    .excludeKeyword(".slab.")
                    .excludeKeyword("wall")
                    .excludeClass(BlockLogicPressurePlate.class)
                    .excludeClass(BlockLogicButton.class)
                    .excludeClass(BlockLogicFence.class)
                    .excludeClass(BlockLogicFenceGate.class)
                    .excludeClass(BlockLogicChest.class)
                    .excludeClass(ItemStatue.class);
    public static final RecipeGroupBuilder bricksBricks =
            new RecipeGroupBuilder()
                    .addItem(Blocks.BRICK_STONE)
                    .addKeyword(".brick.")
                    .excludeKeyword(".stairs.")
                    .excludeKeyword(".slab.");
    public static final RecipeGroupBuilder bricksPolished =
            new RecipeGroupBuilder()
                    .addItem(Blocks.STONE_POLISHED)
                    .addKeyword(".polished")
                    .addKeyword(".pillar")
                    .addKeyword(".carved")
                    .excludeKeyword(".stairs.")
                    .excludeKeyword(".slab.")
                    .excludeItem(Blocks.PUMPKIN.asItem())
                    .excludeItem(Blocks.PUMPKIN_CARVED_ACTIVE.asItem())
                    .excludeItem(Blocks.PUMPKIN_CARVED_IDLE.asItem());
    public static final RecipeGroupBuilder bricksNatural =
            new RecipeGroupBuilder()
                    .addItem(Blocks.COBBLE_STONE)
                    .addItem(Blocks.SANDSTONE)
                    .addItem(Blocks.GRAVEL)
                    .addItem(Blocks.BLOCK_SNOW)
                    .addItem(Blocks.BLOCK_CLAY)
                    .addKeyword(".cobble.")
                    .excludeItem(Blocks.DISPENSER_COBBLE_STONE.asItem())
                    .excludeItem(Blocks.PRESSURE_PLATE_COBBLE_STONE.asItem())
                    .excludeItem(Blocks.PRESSURE_PLATE_COBBLE_BASALT.asItem())
                    .excludeItem(Blocks.PRESSURE_PLATE_COBBLE_LIMESTONE.asItem())
                    .excludeItem(Blocks.PRESSURE_PLATE_COBBLE_GRANITE.asItem())
                    .excludeItem(Blocks.PRESSURE_PLATE_COBBLE_PERMAFROST.asItem())
                    .excludeItem(Blocks.PRESSURE_PLATE_COBBLE_NETHERRACK.asItem())
                    .excludeItem(Blocks.PRESSURE_PLATE_COBBLE_GLOOMSTONE.asItem())
                    .excludeItem(Blocks.LEVER_COBBLE_STONE.asItem())
                    .excludeItem(Blocks.ACTIVATOR.asItem())
                    .excludeItem(Blocks.SPONGE_WET.asItem())
                    .addClass(BlockLogicIce.class)
                    .addItem(Blocks.PERMAICE)
                    .addClass(BlockLogicPumpkin.class)
                    .addClass(BlockLogicSponge.class);
    public static final RecipeGroupBuilder bricksLayers =
            new RecipeGroupBuilder().addItem(Blocks.LAYER_SNOW).addClass(BlockLogicLayerBase.class);
    public static final RecipeGroupBuilder bricksResourceBlocks =
            new RecipeGroupBuilder()
                    .addItem(Blocks.BLOCK_IRON)
                    .addItem(Blocks.BLOCK_GOLD)
                    .addItem(Blocks.BLOCK_DIAMOND)
                    .addItem(Blocks.BLOCK_LAPIS)
                    .addItem(Blocks.BLOCK_STEEL)
                    .addItem(Blocks.BLOCK_REDSTONE)
                    .addItem(Blocks.BLOCK_QUARTZ)
                    .addItem(Blocks.BLOCK_COAL)
                    .addItem(Blocks.BLOCK_CHARCOAL)
                    .addItem(Blocks.BLOCK_NETHER_COAL)
                    .addItem(Blocks.BLOCK_OLIVINE);
    public static final RecipeGroupBuilder bricksResourceBlocksUncompacts =
            new RecipeGroupBuilder()
                    .addItem(Items.INGOT_IRON)
                    .addItem(Items.INGOT_GOLD)
                    .addItem(Items.DIAMOND)
                    .addItem(Items.DYE, DyeColor.BLUE.itemMeta, true)
                    .addItem(Items.INGOT_STEEL)
                    .addItem(Items.INGOT_STEEL_CRUDE)
                    .addItem(Items.DUST_REDSTONE)
                    .addItem(Items.QUARTZ)
                    .addItem(Items.COAL)
                    .addItem(Items.COAL.id, 1)
                    .addItem(Items.NETHERCOAL)
                    .addItem(Items.OLIVINE);
    public static final RecipeGroupBuilder bricksStatues =
            new RecipeGroupBuilder().addItem(Items.STATUE_STONE).addClass(ItemStatue.class);
    public static final RecipeCategoryBuilder bricksCategory =
            new RecipeCategoryBuilder(LegacyUI.MOD_ID)
                    .setTranslationKey("bricks")
                    .setIcon("legacyui:gui/icon/bricks")
                    .addRecipeGroupBuilders(
                            bricksBricks,
                            bricksPolished,
                            bricksStoneStairs,
                            bricksStoneSlabs,
                            bricksAcidStones,
                            bricksNatural,
                            bricksLayers,
                            bricksResourceBlocks,
                            bricksResourceBlocksUncompacts,
                            bricksStatues);

    // recipeTools

    public static final RecipeGroupBuilder toolsPickaxe =
            new RecipeGroupBuilder().addClass(ItemToolPickaxe.class);
    public static final RecipeGroupBuilder toolsShovel =
            new RecipeGroupBuilder().addClass(ItemToolShovel.class);
    public static final RecipeGroupBuilder toolsAxe =
            new RecipeGroupBuilder().addClass(ItemToolAxe.class);
    public static final RecipeGroupBuilder toolsHoe =
            new RecipeGroupBuilder().addClass(ItemToolHoe.class);
    public static final RecipeGroupBuilder toolsSword =
            new RecipeGroupBuilder().addClass(ItemToolSword.class);
    public static final RecipeGroupBuilder toolsFishing =
            new RecipeGroupBuilder().addClass(ItemFishingRod.class);
    public static final RecipeGroupBuilder toolsBow =
            new RecipeGroupBuilder()
                    .addItem(Items.TOOL_BOW)
                    .addClass(ItemBow.class)
                    .addItem(Items.HANDCANNON_UNLOADED)
                    .addClass(ItemHandCannonUnloaded.class)
                    .addClass(ItemHandCannonLoaded.class)
                    .addItem(Items.AMMO_CHARGE_EXPLOSIVE)
                    .addItem(Items.AMMO_ARROW_FLAMING)
                    .addItem(Items.AMMO_ARROW_GOLD)
                    .addItem(Items.AMMO_ARROW)
                    .addItem(Items.AMMO_ARROW_PURPLE);
    public static final RecipeGroupBuilder toolsHandcannon = new RecipeGroupBuilder();
    public static final RecipeGroupBuilder toolsMiscTools =
            new RecipeGroupBuilder()
                    .addItem(Items.TOOL_FIRESTRIKER_IRON)
                    .addClass(ItemFireStriker.class)
                    .addClass(ItemBucket.class)
                    .addClass(ItemLabel.class)
                    .addClass(ItemToolShears.class);
    public static final RecipeGroupBuilder toolsToolInfo =
            new RecipeGroupBuilder()
                    .addItem(Items.TOOL_COMPASS)
                    .addItem(Items.TOOL_CLOCK)
                    .addItem(Items.TOOL_CALENDAR)
                    .addItem(Items.MAP);
    public static final RecipeGroupBuilder toolsHelmet =
            new RecipeGroupBuilder().addKeyword(".helmet.");
    public static final RecipeGroupBuilder toolsChestplate =
            new RecipeGroupBuilder()
                    .addKeyword(".chestplate.")
                    .addClass(ItemQuiver.class)
                    .addClass(ItemQuiverEndless.class);
    public static final RecipeGroupBuilder toolsLeggings =
            new RecipeGroupBuilder().addKeyword(".leggings.");
    public static final RecipeGroupBuilder toolsBoots =
            new RecipeGroupBuilder().addKeyword(".boots.");
    public static final RecipeGroupBuilder toolsWolfArmor =
            new RecipeGroupBuilder()
                    .addItem(Items.ARMOR_WOLF_LEATHER)
                    .addItem(Items.ARMOR_WOLF_IRON)
                    .addItem(Items.ARMOR_WOLF_GOLD)
                    .addItem(Items.ARMOR_WOLF_DIAMOND)
                    .addItem(Items.ARMOR_WOLF_STEEL);
    public static final RecipeCategoryBuilder toolsCategory =
            new RecipeCategoryBuilder(LegacyUI.MOD_ID)
                    .setTranslationKey("equipment")
                    .setIcon("legacyui:gui/icon/tools")
                    .addRecipeGroupBuilders(
                            toolsPickaxe,
                            toolsShovel,
                            toolsAxe,
                            toolsHoe,
                            toolsSword,
                            toolsFishing,
                            toolsBow,
                            toolsMiscTools,
                            toolsToolInfo);

    // recipeArmour

    public static final RecipeCategoryBuilder armourCategory =
            new RecipeCategoryBuilder(LegacyUI.MOD_ID)
                    .setTranslationKey("armour")
                    .setIcon("legacyui:gui/icon/armor")
                    .addRecipeGroupBuilders(
                            toolsHelmet,
                            toolsChestplate,
                            toolsLeggings,
                            toolsBoots,
                            toolsWolfArmor);

    // recipeFood

    public static final RecipeGroupBuilder foodStew =
            new RecipeGroupBuilder().addClass(ItemSoup.class).addItem(Items.BOWL);
    public static final RecipeGroupBuilder foodCake =
            new RecipeGroupBuilder().addItem(Items.FOOD_CAKE).addItem(Items.FOOD_PUMPKIN_PIE);
    public static final RecipeGroupBuilder foodCookies =
            new RecipeGroupBuilder().addItem(Items.FOOD_COOKIE).addItem(Items.DOUGH);
    public static final RecipeGroupBuilder foodApple =
            new RecipeGroupBuilder().addItem(Items.FOOD_APPLE).addItem(Items.FOOD_APPLE_GOLD);
    public static final RecipeGroupBuilder foodSugar =
            new RecipeGroupBuilder().addItem(Items.DUST_SUGAR);
    public static final RecipeGroupBuilder foodFoodGeneral =
            new RecipeGroupBuilder().addClass(ItemFood.class);
    public static final RecipeGroupBuilder foodSeeds =
            new RecipeGroupBuilder().addItem(Items.SEEDS_PUMPKIN);
    public static final RecipeCategoryBuilder foodCategory =
            new RecipeCategoryBuilder(LegacyUI.MOD_ID)
                    .setTranslationKey("food")
                    .setIcon("legacyui:gui/icon/health")
                    .addRecipeGroupBuilders(
                            foodStew,
                            foodCake,
                            foodCookies,
                            foodApple,
                            foodSugar,
                            foodFoodGeneral,
                            foodSeeds);

    // recipeRedstone

    public static final RecipeGroupBuilder redstoneBasicRedstone =
            new RecipeGroupBuilder()
                    .addItem(Blocks.TORCH_REDSTONE_ACTIVE)
                    .addItem(Items.REPEATER)
                    .addItem(Items.TIMER)
                    .addItem(Items.DUST_REDSTONE, true);
    public static final RecipeGroupBuilder redstoneRedstoneBlock =
            new RecipeGroupBuilder().addClass(BlockLogicRedstone.class, true);
    public static final RecipeGroupBuilder redstoneButtonLever =
            new RecipeGroupBuilder()
                    .addItem(Blocks.LEVER_COBBLE_STONE)
                    .addClass(BlockLogicButton.class)
                    .addClass(BlockLogicLever.class)
                    .skipDyeSynthesis();
    public static final RecipeGroupBuilder redstonePressureplates =
            new RecipeGroupBuilder()
                    .addItem(Blocks.PRESSURE_PLATE_STONE)
                    .addClass(BlockLogicPressurePlate.class)
                    .skipDyeSynthesis();
    public static final RecipeGroupBuilder redstonePistons =
            new RecipeGroupBuilder().addClass(BlockLogicPistonBase.class);
    public static final RecipeGroupBuilder redstoneNoteBlock =
            new RecipeGroupBuilder().addClass(BlockLogicNote.class);
    public static final RecipeGroupBuilder redstoneLamps =
            new RecipeGroupBuilder().addClass(BlockLogicLamp.class).skipDyeSynthesis();
    public static final RecipeGroupBuilder redstoneJackOLantern =
            new RecipeGroupBuilder().addItem(Blocks.PUMPKIN_CARVED_ACTIVE);
    public static final RecipeGroupBuilder redstoneDispensers =
            new RecipeGroupBuilder().addClass(BlockLogicDispenser.class);
    public static final RecipeGroupBuilder redstoneTraps =
            new RecipeGroupBuilder()
                    .addClass(BlockLogicSpikes.class)
                    .addClass(BlockLogicMesh.class)
                    .addItem(Items.BASKET);
    public static final RecipeGroupBuilder redstoneTnt =
            new RecipeGroupBuilder().addClass(BlockLogicTNT.class);
    public static final RecipeGroupBuilder redstoneConduit =
            new RecipeGroupBuilder()
                    .addItem(Blocks.CONDUIT)
                    .addItem(Blocks.MATCHER)
                    .addItem(Blocks.MOTION_SENSOR_IDLE)
                    .addItem(Blocks.ACTIVATOR);
    public static final RecipeGroupBuilder redstoneMatcher = new RecipeGroupBuilder();
    public static final RecipeGroupBuilder redstoneMotionSensor = new RecipeGroupBuilder();
    public static final RecipeGroupBuilder redstoneActivator = new RecipeGroupBuilder();
    public static final RecipeCategoryBuilder redstoneCategory =
            new RecipeCategoryBuilder(LegacyUI.MOD_ID)
                    .setIcon("legacyui:gui/icon/lever")
                    .setTranslationKey("redstone")
                    .addRecipeGroupBuilders(
                            redstoneBasicRedstone,
                            redstoneRedstoneBlock,
                            redstoneButtonLever,
                            redstonePressureplates,
                            redstonePistons,
                            redstoneLamps,
                            redstoneJackOLantern,
                            redstoneNoteBlock,
                            redstoneDispensers,
                            redstoneTraps,
                            redstoneTnt,
                            redstoneConduit);

    // recipeTransit

    public static final RecipeGroupBuilder transitBaseRail =
            new RecipeGroupBuilder().addItem(Blocks.RAIL);
    public static final RecipeGroupBuilder transitDetectRail =
            new RecipeGroupBuilder().addItem(Blocks.RAIL_DETECTOR);
    public static final RecipeGroupBuilder transitPowerRail =
            new RecipeGroupBuilder().addItem(Blocks.RAIL_POWERED);
    public static final RecipeGroupBuilder transitAllRail =
            new RecipeGroupBuilder().addClass(BlockLogicRail.class);
    public static final RecipeGroupBuilder transitBaseCart =
            new RecipeGroupBuilder().addItem(Items.MINECART);
    public static final RecipeGroupBuilder transitChestCart =
            new RecipeGroupBuilder().addItem(Items.MINECART_CHEST);
    public static final RecipeGroupBuilder transitFurnaceCart =
            new RecipeGroupBuilder().addItem(Items.MINECART_FURNACE);
    public static final RecipeGroupBuilder transitAllCart =
            new RecipeGroupBuilder().addClass(ItemMinecart.class);
    public static final RecipeGroupBuilder transitBoat =
            new RecipeGroupBuilder().addClass(ItemBoat.class);
    public static final RecipeCategoryBuilder transitCategory =
            new RecipeCategoryBuilder(LegacyUI.MOD_ID)
                    .setIcon("legacyui:gui/icon/rail")
                    .setTranslationKey("travel")
                    .addRecipeGroupBuilders(
                            transitBaseRail,
                            transitPowerRail,
                            transitDetectRail,
                            transitAllRail,
                            transitBaseCart,
                            transitChestCart,
                            transitFurnaceCart,
                            transitAllCart,
                            transitBoat);

    // recipeMisc

    public static final RecipeGroupBuilder miscAllBlocks =
            new RecipeGroupBuilder()
                    .addClass(Block.class)
                    .excludeClass(BlockLogicWool.class)
                    .excludeClass(ItemSign.class)
                    .excludeClass(BlockLogicStairs.class)
                    .excludeClass(BlockLogicSlabPainted.class)
                    .excludeClass(BlockLogicPressurePlatePainted.class)
                    .excludeClass(BlockLogicPlanksPainted.class)
                    .excludeClass(BlockLogicLamp.class)
                    .excludeClass(BlockLogicFence.class)
                    .excludeClass(BlockLogicFenceGate.class)
                    .excludeClass(BlockLogicChest.class)
                    .excludeClass(BlockLogicButtonPainted.class)
                    .excludeKeyword("door");
    public static final RecipeGroupBuilder miscAllItems =
            new RecipeGroupBuilder()
                    .addClass(Item.class)
                    .excludeClass(BlockLogicWool.class)
                    .excludeClass(ItemSign.class)
                    .excludeClass(BlockLogicStairs.class)
                    .excludeClass(BlockLogicSlabPainted.class)
                    .excludeClass(BlockLogicPressurePlatePainted.class)
                    .excludeClass(BlockLogicPlanksPainted.class)
                    .excludeClass(BlockLogicLamp.class)
                    .excludeClass(BlockLogicFence.class)
                    .excludeClass(BlockLogicFenceGate.class)
                    .excludeClass(BlockLogicChest.class)
                    .excludeClass(BlockLogicButtonPainted.class)
                    .excludeKeyword("door");
    public static final RecipeGroupBuilder miscAll =
            new RecipeGroupBuilder()
                    .addItem(Blocks.STONE)
                    .addKeyword(".")
                    .excludeClass(BlockLogicWool.class)
                    .excludeClass(ItemSign.class)
                    .excludeClass(BlockLogicStairs.class)
                    .excludeClass(BlockLogicSlabPainted.class)
                    .excludeClass(BlockLogicPressurePlatePainted.class)
                    .excludeClass(BlockLogicPlanksPainted.class)
                    .excludeClass(BlockLogicLamp.class)
                    .excludeClass(BlockLogicFence.class)
                    .excludeClass(BlockLogicFenceGate.class)
                    .excludeClass(BlockLogicChest.class)
                    .excludeClass(BlockLogicButtonPainted.class)
                    .excludeKeyword("door");
    public static final RecipeGroupBuilder miscFlagPaintbrush =
            new RecipeGroupBuilder().addItem(Items.FLAG).addClass(ItemPaintBrush.class);
    public static final RecipeGroupBuilder miscWetSponge =
            new RecipeGroupBuilder().addItem(Blocks.SPONGE_WET);
    public static final RecipeCategoryBuilder miscCategory =
            new RecipeCategoryBuilder(LegacyUI.MOD_ID)
                    .setTranslationKey("misc")
                    .setIcon("legacyui:gui/icon/painting")
                    .addRecipeGroupBuilders(
                            miscFlagPaintbrush,
                            miscAllBlocks,
                            miscAllItems,
                            miscAll,
                            miscWetSponge);

    // recipeDyes

    public static final RecipeGroupBuilder dyesDyeItems =
            new RecipeGroupBuilder().addClass(ItemDye.class);
    public static final RecipeGroupBuilder dyesWoolColors =
            new RecipeGroupBuilder().addClass(BlockLogicWool.class).addDyeIngredientRecipes();
    public static final RecipeGroupBuilder dyesLampColors =
            new RecipeGroupBuilder().addClass(BlockLogicLamp.class).addDyeIngredientRecipes();
    public static final RecipeGroupBuilder dyesPlankColors =
            new RecipeGroupBuilder()
                    .addItem(Blocks.PLANKS_OAK)
                    .addItemsWithMetaRange(Blocks.PLANKS_OAK_PAINTED.asItem(), 0, 16, false)
                    .addDyeIngredientRecipes();
    public static final RecipeGroupBuilder dyesChestColors =
            new RecipeGroupBuilder()
                    .addItem(Blocks.CHEST_PLANKS_OAK)
                    .addClass(BlockLogicChest.class)
                    .addDyeIngredientRecipes();
    public static final RecipeGroupBuilder dyesFenceColors =
            new RecipeGroupBuilder()
                    .addItem(Blocks.FENCE_PLANKS_OAK)
                    .addClass(BlockLogicFence.class)
                    .addDyeIngredientRecipes();
    public static final RecipeGroupBuilder dyesFenceGateColors =
            new RecipeGroupBuilder()
                    .addItem(Blocks.FENCE_GATE_PLANKS_OAK)
                    .addClass(BlockLogicFenceGate.class)
                    .addDyeIngredientRecipes();
    public static final RecipeGroupBuilder dyesStairColors =
            new RecipeGroupBuilder().addClass(BlockLogicStairs.class).addDyeIngredientRecipes();
    public static final RecipeGroupBuilder dyesSlabColors =
            new RecipeGroupBuilder().addClass(BlockLogicSlab.class).addDyeIngredientRecipes();
    public static final RecipeGroupBuilder dyesDoorColors =
            new RecipeGroupBuilder()
                    .addItem(Items.DOOR_OAK)
                    .addKeyword("door")
                    .addDyeIngredientRecipes();
    public static final RecipeGroupBuilder dyesSignColors =
            new RecipeGroupBuilder()
                    .addItem(Items.SIGN)
                    .addClass(ItemSign.class)
                    .addClass(ItemPainting.class)
                    .addDyeIngredientRecipes();
    public static final RecipeGroupBuilder dyesPressureplateColors =
            new RecipeGroupBuilder()
                    .addItem(Blocks.PRESSURE_PLATE_STONE)
                    .addClass(BlockLogicPressurePlate.class)
                    .addDyeIngredientRecipes();
    public static final RecipeGroupBuilder dyesButtonColors =
            new RecipeGroupBuilder().addClass(BlockLogicButton.class).addDyeIngredientRecipes();
    public static final RecipeCategoryBuilder dyesCategory =
            new RecipeCategoryBuilder(LegacyUI.MOD_ID)
                    .setTranslationKey("dyes")
                    .setIcon("legacyui:gui/icon/dye")
                    .setIconShrink(6.0F)
                    .addRecipeGroupBuilders(
                            dyesDyeItems,
                            dyesWoolColors,
                            dyesLampColors,
                            dyesPlankColors,
                            dyesChestColors,
                            dyesFenceColors,
                            dyesFenceGateColors,
                            dyesStairColors,
                            dyesSlabColors,
                            dyesDoorColors,
                            dyesSignColors,
                            dyesPressureplateColors,
                            dyesButtonColors);
}
