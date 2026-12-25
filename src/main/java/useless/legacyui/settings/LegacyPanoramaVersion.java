package useless.legacyui.settings;

import net.minecraft.core.util.helper.ITranslatable;

public enum LegacyPanoramaVersion implements ITranslatable {
    RANDOM,
    BUILD0054,
    TU5,
    TU7,
    TU12,
    TU20,
    TU31,
    TU46,
    TU69;

    public String getTranslationKey() {
        return this.name().toLowerCase();
    }
}
