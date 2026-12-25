package useless.legacyui.api;

/**
 * Addon registration hook for Legacy UI.
 *
 * <p>An addon declares an implementation of this interface under the {@code legacyui} entrypoint in
 * its {@code fabric.mod.json}. Legacy UI calls {@link #register()} once per game start, after
 * {@code LegacySettings.init()} and before the category registry is built, so anything registered
 * from {@code register()} is present when categories are resolved.
 */
public interface LegacyUIApi {
    String getModId();

    void register();
}
