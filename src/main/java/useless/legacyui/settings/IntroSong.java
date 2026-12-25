package useless.legacyui.settings;

import net.minecraft.core.util.helper.ITranslatable;

public enum IntroSong implements ITranslatable {
    MOOG_CITY_2("moog_city_2.ogg"),
    CALM3("calm3.ogg"),
    HAL1("hal1.ogg");

    public final String file;

    private IntroSong(String file) {
        this.file = file;
    }

    public String getTranslationKey() {
        return this.name().toLowerCase();
    }
}
