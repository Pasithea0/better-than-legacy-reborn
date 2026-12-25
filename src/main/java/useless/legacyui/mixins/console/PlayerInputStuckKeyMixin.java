package useless.legacyui.mixins.console;

import net.minecraft.client.input.InputDevice;
import net.minecraft.client.input.PlayerInput;
import net.minecraft.client.option.GameSettings;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.core.entity.player.Player;

import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
        value = {PlayerInput.class},
        remap = false)
public class PlayerInputStuckKeyMixin {
    @Shadow private boolean pressedJump;
    @Shadow private boolean pressedForward;
    @Shadow private boolean pressedBackward;
    @Shadow private boolean pressedLeft;
    @Shadow private boolean pressedRight;

    @Inject(
            method = {"tick"},
            at = {@At("HEAD")})
    private void legacyui$releaseStuckKeys(Player player, CallbackInfo ci) {
        if (this.pressedJump && legacyui$isReleasedKey(GameSettings.KEY_JUMP)) {
            this.pressedJump = false;
        }

        if (this.pressedForward && legacyui$isReleasedKey(GameSettings.KEY_FORWARD)) {
            this.pressedForward = false;
        }

        if (this.pressedBackward && legacyui$isReleasedKey(GameSettings.KEY_BACK)) {
            this.pressedBackward = false;
        }

        if (this.pressedLeft && legacyui$isReleasedKey(GameSettings.KEY_LEFT)) {
            this.pressedLeft = false;
        }

        if (this.pressedRight && legacyui$isReleasedKey(GameSettings.KEY_RIGHT)) {
            this.pressedRight = false;
        }
    }

    private static boolean legacyui$isReleasedKey(KeyBinding binding) {
        int key = binding.getKeyCode();
        return binding.getInputDevice() == InputDevice.keyboard
                && key > 0
                && key < 349
                && !Keyboard.isKeyDown(key);
    }
}
