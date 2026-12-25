package useless.legacyui.mixins;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.PlayerLocal;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.container.ScreenInventory;
import net.minecraft.core.player.gamemode.Gamemodes;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import useless.legacyui.api.LegacyUIApi;
import useless.legacyui.gui.screens.GuiLegacyCrafting;
import useless.legacyui.gui.screens.GuiLegacyCreative;
import useless.legacyui.gui.screens.GuiLegacyInventory;
import useless.legacyui.settings.LegacySettings;
import useless.legacyui.sorting.CategoryRegistry;

@Mixin(
        value = {Minecraft.class},
        remap = false,
        priority = 1001)
public class MinecraftMixin {
    @Shadow public PlayerLocal thePlayer;

    @Inject(
            method = {"startGame"},
            at = {@At("HEAD")})
    private void registerLegacySettings(CallbackInfo ci) {
        LegacySettings.init();
    }

    @Inject(
            method = {"getInventoryScreen"},
            at = {@At("RETURN")},
            cancellable = true)
    private void useCustomInventoryGuis(CallbackInfoReturnable<ScreenInventory> cir) {
        if (this.thePlayer.getGamemode() == Gamemodes.CREATIVE
                && (Boolean) LegacySettings.ENABLE_LEGACY_INVENTORY_CREATIVE.value) {
            cir.setReturnValue(new GuiLegacyCreative(this.thePlayer));
        }

        if (this.thePlayer.getGamemode() == Gamemodes.SURVIVAL
                && (Boolean) LegacySettings.ENABLE_LEGACY_INVENTORY_SURVIVAL.value) {
            cir.setReturnValue(new GuiLegacyInventory(this.thePlayer));
        }
    }

    @Redirect(
            method = {"handleControllerInput()V"},
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lnet/minecraft/client/Minecraft;displayScreen(Lnet/minecraft/client/gui/Screen;)V",
                            ordinal = 0))
    private void xToCraft(Minecraft minecraft, Screen guiscreen) {
        // BTA opens the inventory on either X or Y. On console editions X is the crafting
        // table and Y is the inventory, so in survival X is redirected to the legacy
        // crafting screen and Y falls through to the inventory the game already asked for.
        // In creative both buttons fall through, so they open the creative inventory.
        boolean creative = minecraft.thePlayer.getGamemode() == Gamemodes.CREATIVE;
        if (minecraft.controllerInput.buttonX.pressedThisFrame() && !creative) {
            minecraft.displayScreen(new GuiLegacyCrafting(minecraft.thePlayer, 4));
        } else {
            minecraft.displayScreen(guiscreen);
        }
    }

    @Inject(
            method = {"startGame"},
            at = {@At("TAIL")})
    private void startOfGameInit(CallbackInfo ci) {
        FabricLoader.getInstance()
                .getEntrypoints("legacyui", LegacyUIApi.class)
                .forEach(LegacyUIApi::register);
        CategoryRegistry.build();
    }
}
