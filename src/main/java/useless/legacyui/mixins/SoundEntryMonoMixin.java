package useless.legacyui.mixins;

import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texturepack.TexturePack;
import net.minecraft.client.sound.SoundEntry;
import net.minecraft.client.sound.SoundEntry.Type;
import net.minecraft.client.sound.SoundEvent;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import useless.legacyui.LegacyUI;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Mixin(
        value = {SoundEntry.class},
        remap = false)
public class SoundEntryMonoMixin {
    @Unique
    private static final Set<String> MONO_SOUNDS =
            new HashSet<>(
                    Arrays.asList(
                            "step/crystal_1.ogg",
                            "step/crystal_2.ogg",
                            "step/crystal_3.ogg",
                            "step/crystal_4.ogg",
                            "step/crystal_5.ogg",
                            "step/crystal_6.ogg",
                            "step/permafrost1.ogg",
                            "step/permafrost2.ogg",
                            "step/permafrost3.ogg",
                            "step/permafrost4.ogg",
                            "tile/crumble_1.ogg",
                            "tile/crumble_2.ogg",
                            "random/click.ogg"));

    @Shadow @Final public String name;
    @Shadow @Final public Type type;
    @Shadow protected File file;

    @Inject(
            method = {
                "<init>(Lnet/minecraft/client/sound/SoundEvent;Lnet/minecraft/client/render/texturepack/TexturePack;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;FFIIZZLnet/minecraft/client/sound/SoundEntry$Type;)V"
            },
            at = {@At("TAIL")})
    private void legacyui$useMonoVersion(
            SoundEvent parent,
            TexturePack pack,
            String name,
            String title,
            String author,
            float volume,
            float pitch,
            int weight,
            int attenuationDistance,
            boolean shouldStream,
            boolean preload,
            Type type,
            CallbackInfo ci) {
        if (this.type == Type.FILE
                && MONO_SOUNDS.contains(this.name)
                && parent != null
                && parent.parentRepo != null
                && "minecraft".equals(parent.parentRepo.namespace)) {
            File monoFile = legacyui$extract(this.name);
            if (monoFile != null) {
                this.file = monoFile;
            }
        }
    }

    @Unique
    private static File legacyui$extract(String soundName) {
        String resourcePath = "/assets/legacyui/monosounds/" + soundName;
        if (Minecraft.getMinecraft() == null) {
            return null;
        } else {
            File target =
                    new File(
                            Minecraft.getMinecraft().getMinecraftDir(),
                            "packResources/legacyui/monosounds/" + soundName);

            try {
                File var4;
                try (InputStream in = LegacyUI.class.getResourceAsStream(resourcePath)) {
                    if (in == null) {
                        LegacyUI.LOGGER.warn("Missing mono sound {}", resourcePath);
                        return null;
                    }

                    target.getParentFile().mkdirs();
                    Files.copy(in, target.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    var4 = target;
                }

                return var4;
            } catch (Exception var8) {
                LegacyUI.LOGGER.warn("Could not extract mono sound {}", resourcePath, var8);
                return null;
            }
        }
    }
}
