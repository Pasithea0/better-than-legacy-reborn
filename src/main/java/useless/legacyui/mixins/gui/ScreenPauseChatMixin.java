package useless.legacyui.mixins.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ButtonElement;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.ScreenPause;
import net.minecraft.client.gui.chat.ScreenChat;
import net.minecraft.core.lang.I18n;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * BTA has no way into chat from a controller, and the pause screen is the only place a pad user can
 * reach without a keyboard, so chat gets an entry of its own here.
 */
@Mixin(value = ScreenPause.class, remap = false)
public abstract class ScreenPauseChatMixin {
    /** Ids 0, 1, 4, 5, 6, 7, 10 and 100 belong to BTA's own pause screen buttons. */
    private static final int LEGACYUI_CHAT_BUTTON_ID = 11;

    @Inject(
            method = {"init"},
            at = {@At("TAIL")})
    private void legacyui$addChatButton(CallbackInfo ci) {
        // width, height and buttons live on Screen, so reach them through a cast instead of
        // @Shadow: the annotation processor does not resolve inherited members here.
        Screen screen = (Screen) (Object) this;
        screen.buttons.add(
                new ButtonElement(
                        LEGACYUI_CHAT_BUTTON_ID,
                        screen.width / 2 - 100,
                        // Below the achievements/statistics row and above the options row, so the
                        // entry sits in
                        // a free slot when the console layout is off and is only re-ordered by it
                        // when it is on.
                        screen.height / 4 + 72,
                        200,
                        20,
                        I18n.getInstance().translateKey("legacyui.pause.chat")));
    }

    @Inject(
            method = {"buttonClicked"},
            at = {@At("HEAD")},
            cancellable = true)
    private void legacyui$chatButtonClicked(ButtonElement button, CallbackInfo ci) {
        if (button.id != LEGACYUI_CHAT_BUTTON_ID) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        // The press that clicked this button would otherwise be read again by the on screen
        // keyboard ScreenChat opens for controller input, typing into it immediately.
        if (mc.controllerInput != null) {
            mc.controllerInput.buttonA.cancelButtonPress();
        }
        mc.displayScreen(new ScreenChat());
        ci.cancel();
    }
}
