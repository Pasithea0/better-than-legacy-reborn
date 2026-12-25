package useless.legacyui.mixins;

import net.minecraft.client.sound.SoundEngine;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import useless.legacyui.LegacyUI;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@Mixin(
        value = {SoundEngine.class},
        remap = false)
public class SoundEngineNonPositionalMixin {
    @Unique
    private static final String PLAY_NON_POSITIONAL =
            "playSoundWithID(Lnet/minecraft/client/sound/SoundEntry;Lnet/minecraft/core/sound/SoundCategory;FFLjava/lang/String;Z)V";

    @Unique
    private static final String NEW_SOURCE =
            "Lpaulscode/sound/SoundSystem;newSource(ZLjava/lang/String;Ljava/net/URL;Ljava/lang/String;ZFFFIF)V";

    @Unique
    private static final String NEW_STREAMING_SOURCE =
            "Lpaulscode/sound/SoundSystem;newStreamingSource(ZLjava/lang/String;Ljava/net/URL;Ljava/lang/String;ZFFFIF)V";

    @Unique private static Method getSoundSystem;
    @Unique private static Method getListenerData;
    @Unique private static Field positionField;
    @Unique private static Field xField;
    @Unique private static Field yField;
    @Unique private static Field zField;
    @Unique private static boolean reflectionFailed = false;
    @Unique private static final float ABOVE_LISTENER = 100.0F;

    @ModifyArg(
            method = {
                "playSoundWithID(Lnet/minecraft/client/sound/SoundEntry;Lnet/minecraft/core/sound/SoundCategory;FFLjava/lang/String;Z)V"
            },
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lpaulscode/sound/SoundSystem;newSource(ZLjava/lang/String;Ljava/net/URL;Ljava/lang/String;ZFFFIF)V"),
            index = 5)
    private float legacyui$sourceX(float x) {
        return legacyui$listener(0, x);
    }

    @ModifyArg(
            method = {
                "playSoundWithID(Lnet/minecraft/client/sound/SoundEntry;Lnet/minecraft/core/sound/SoundCategory;FFLjava/lang/String;Z)V"
            },
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lpaulscode/sound/SoundSystem;newSource(ZLjava/lang/String;Ljava/net/URL;Ljava/lang/String;ZFFFIF)V"),
            index = 6)
    private float legacyui$sourceY(float y) {
        return legacyui$listener(1, y);
    }

    @ModifyArg(
            method = {
                "playSoundWithID(Lnet/minecraft/client/sound/SoundEntry;Lnet/minecraft/core/sound/SoundCategory;FFLjava/lang/String;Z)V"
            },
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lpaulscode/sound/SoundSystem;newSource(ZLjava/lang/String;Ljava/net/URL;Ljava/lang/String;ZFFFIF)V"),
            index = 7)
    private float legacyui$sourceZ(float z) {
        return legacyui$listener(2, z);
    }

    @ModifyArg(
            method = {
                "playSoundWithID(Lnet/minecraft/client/sound/SoundEntry;Lnet/minecraft/core/sound/SoundCategory;FFLjava/lang/String;Z)V"
            },
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lpaulscode/sound/SoundSystem;newStreamingSource(ZLjava/lang/String;Ljava/net/URL;Ljava/lang/String;ZFFFIF)V"),
            index = 5)
    private float legacyui$streamX(float x) {
        return legacyui$listener(0, x);
    }

    @ModifyArg(
            method = {
                "playSoundWithID(Lnet/minecraft/client/sound/SoundEntry;Lnet/minecraft/core/sound/SoundCategory;FFLjava/lang/String;Z)V"
            },
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lpaulscode/sound/SoundSystem;newStreamingSource(ZLjava/lang/String;Ljava/net/URL;Ljava/lang/String;ZFFFIF)V"),
            index = 6)
    private float legacyui$streamY(float y) {
        return legacyui$listener(1, y);
    }

    @ModifyArg(
            method = {
                "playSoundWithID(Lnet/minecraft/client/sound/SoundEntry;Lnet/minecraft/core/sound/SoundCategory;FFLjava/lang/String;Z)V"
            },
            at =
                    @At(
                            value = "INVOKE",
                            target =
                                    "Lpaulscode/sound/SoundSystem;newStreamingSource(ZLjava/lang/String;Ljava/net/URL;Ljava/lang/String;ZFFFIF)V"),
            index = 7)
    private float legacyui$streamZ(float z) {
        return legacyui$listener(2, z);
    }

    @Unique
    private static float legacyui$listener(int axis, float fallback) {
        if (reflectionFailed) {
            return fallback;
        } else {
            try {
                if (getSoundSystem == null) {
                    getSoundSystem = SoundEngine.class.getMethod("getSoundSystem");
                }

                Object soundSystem = getSoundSystem.invoke(null);
                if (soundSystem == null) {
                    return fallback;
                } else {
                    if (getListenerData == null) {
                        getListenerData = soundSystem.getClass().getMethod("getListenerData");
                    }

                    Object listenerData = getListenerData.invoke(soundSystem);
                    if (listenerData == null) {
                        return fallback;
                    } else {
                        if (positionField == null) {
                            positionField = listenerData.getClass().getField("position");
                        }

                        Object position = positionField.get(listenerData);
                        if (position == null) {
                            return fallback;
                        } else {
                            if (xField == null) {
                                xField = position.getClass().getField("x");
                                yField = position.getClass().getField("y");
                                zField = position.getClass().getField("z");
                            }

                            return axis == 1
                                    ? yField.getFloat(position) + 100.0F
                                    : (axis == 0 ? xField : zField).getFloat(position);
                        }
                    }
                }
            } catch (Exception var5) {
                reflectionFailed = true;
                LegacyUI.LOGGER.warn(
                        "Could not read sound listener position, non-positional sounds stay at the"
                                + " world origin",
                        var5);
                return fallback;
            }
        }
    }
}
