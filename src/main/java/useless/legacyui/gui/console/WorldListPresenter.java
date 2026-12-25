package useless.legacyui.gui.console;

import com.mojang.nbt.tags.CompoundTag;
import com.mojang.nbt.tags.IntTag;
import com.mojang.nbt.tags.StringTag;
import com.mojang.nbt.tags.Tag;

import net.minecraft.client.gui.ItemElement;
import net.minecraft.client.render.renderer.GLRenderer;
import net.minecraft.client.render.texture.TextureBuffered;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.lang.I18n;
import net.minecraft.core.net.command.TextFormatting;
import net.minecraft.core.player.gamemode.Gamemode;
import net.minecraft.core.player.gamemode.Gamemodes;
import net.minecraft.core.world.save.DimensionData;
import net.minecraft.core.world.save.LevelData;
import net.minecraft.core.world.save.SaveFile;
import net.minecraft.core.world.type.WorldType;

import useless.legacyui.gui.Draw;
import useless.legacyui.gui.elements.options.LegacyHeaderEntry;
import useless.legacyui.gui.elements.options.LegacyListItemEntry;
import useless.legacyui.gui.elements.options.LegacyOptionEntry;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

/**
 * Turns the loaded save list into the rows the Play Game screen shows on its Load tab: the world
 * name, the file/date/size line, the description, the thumbnail (or the gamemode icon fallback)
 * and the row actions, which the screen passes in as callbacks. The save list, the player tags and
 * the date format stay owned by the screen; this class only reads them.
 */
final class WorldListPresenter {
    private final GuiConsolePlayGame screen;
    private final DateFormat dateFormat;
    private final Supplier<List<SaveFile>> saves;
    private final Map<SaveFile, CompoundTag> playerTags;
    private ItemElement itemRenderer;

    WorldListPresenter(
            GuiConsolePlayGame screen,
            DateFormat dateFormat,
            Supplier<List<SaveFile>> saves,
            Map<SaveFile, CompoundTag> playerTags) {
        this.screen = screen;
        this.dateFormat = dateFormat;
        this.saves = saves;
        this.playerTags = playerTags;
    }

    List<LegacyOptionEntry> buildSaveEntries(
            Consumer<SaveFile> playWorld, IntConsumer openOptions) {
        List<SaveFile> worlds = this.saves.get();
        List<LegacyOptionEntry> entries = new ArrayList<>();
        if (worlds.isEmpty()) {
            entries.add(new LegacyHeaderEntry(translate("legacyui.menu.no_worlds")).lightText());
            return entries;
        }

        for (int i = 0; i < worlds.size(); i++) {
            SaveFile save = worlds.get(i);
            int index = i;
            String name = this.worldName(index);
            String line1 =
                    save.getFileName()
                            + " ("
                            + this.dateFormat.format(new Date(save.getLastTimePlayed()))
                            + ", "
                            + (float) (save.getSizeOnDisk() / 1024L * 100L / 1024L) / 100.0F
                            + " MB)";
            String line2 = this.worldDescription(save);
            ItemStack fallbackIcon =
                    new ItemStack(
                            this.gamemodeOf(save) == Gamemodes.CREATIVE
                                    ? Blocks.GRASS_RETRO
                                    : Blocks.GRASS);
            entries.add(
                    new LegacyListItemEntry(() -> name, () -> line1, () -> line2)
                            .withIcon(
                                    (LegacyListItemEntry.IconRenderer)
                                            ((entry, x, y, size) ->
                                                    this.drawWorldPicture(
                                                            entry,
                                                            save.getFileName(),
                                                            fallbackIcon,
                                                            x,
                                                            y,
                                                            size)))
                            .onActivate(() -> playWorld.accept(save))
                            .onSecondary(() -> openOptions.accept(index)));
        }

        return entries;
    }

    String worldName(int index) {
        SaveFile save = this.saves.get().get(index);
        String name = save.getDisplayName();
        if (name == null || name.isEmpty()) {
            name =
                    I18n.getInstance()
                            .translateKeyAndFormat(
                                    "gui.select_world.label.world", new Object[] {index + 1});
        }

        return save.isCorrupted() ? TextFormatting.RED + name : name;
    }

    private Gamemode gamemodeOf(SaveFile save) {
        CompoundTag tag = this.playerTags.get(save);
        if (tag != null) {
            Tag<?> gamemodeTag = tag.getTag("Gamemode");
            if (gamemodeTag instanceof StringTag) {
                Gamemode gamemode =
                        (Gamemode)
                                Registries.GAMEMODES.getItem(
                                        (String) ((StringTag) gamemodeTag).getValue());
                if (gamemode != null) {
                    return gamemode;
                }
            } else if (gamemodeTag instanceof IntTag) {
                Gamemode gamemode =
                        Gamemodes.getGamemodeByLegacyId(
                                (Integer) ((IntTag) gamemodeTag).getValue());
                if (gamemode != null) {
                    return gamemode;
                }
            }
        }

        return Gamemodes.SURVIVAL;
    }

    private String worldDescription(SaveFile save) {
        I18n i18n = I18n.getInstance();
        if (save.getNeedsConversion()) {
            return i18n.translateKey("gui.select_world.label.must_be_converted");
        } else {
            DimensionData dimension = (DimensionData) save.getDimensionData().get(0);
            if (dimension == null) {
                return TextFormatting.RED
                        + i18n.translateKey("gui.select_world.label.dimension_corrupted");
            } else {
                StringBuilder description =
                        new StringBuilder(
                                i18n.translateKey(
                                        this.gamemodeOf(save).getLanguageKey() + ".name"));
                LevelData data = save.getLevelData();
                if (data != null && data.getCheatsEnabled()) {
                    description
                            .append(" | ")
                            .append(i18n.translateKey("gui.select_world.label.cheats"));
                }

                WorldType worldType = dimension.getWorldType();
                description
                        .append(" | ")
                        .append(
                                worldType != null
                                        ? i18n.translateKey(worldType.getLanguageKey() + ".name")
                                        : i18n.translateKey("gui.select_world.label.unknown"));
                return description.toString();
            }
        }
    }

    private void drawWorldPicture(
            LegacyListItemEntry entry,
            String fileName,
            ItemStack fallback,
            int x,
            int y,
            int size) {
        TextureBuffered texture = WorldThumbnails.textureFor(this.screen.mc, fileName);
        if (texture != null && texture.bind()) {
            GLRenderer.setColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            double squareWidth = 0.5625;
            Draw.drawTexturedStretched(
                    entry,
                    (double) x,
                    (double) y,
                    (double) size,
                    (double) size,
                    0.21875,
                    0.0,
                    0.5625,
                    1.0,
                    1.0);
        } else {
            if (this.itemRenderer == null) {
                this.itemRenderer = new ItemElement(this.screen.mc);
            }

            this.itemRenderer.render(fallback, x + (size - 16) / 2, y + (size - 16) / 2);
        }
    }

    private static String translate(String key) {
        return GuiConsolePanelScreen.translate(key);
    }
}
