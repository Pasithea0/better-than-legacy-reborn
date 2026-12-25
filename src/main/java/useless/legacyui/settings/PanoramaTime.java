package useless.legacyui.settings;

import net.minecraft.core.util.helper.ITranslatable;

public enum PanoramaTime implements ITranslatable {
    RANDOM,
    DAY,
    NIGHT;

    public String getTranslationKey() {
        return this.name().toLowerCase();
    }
}
