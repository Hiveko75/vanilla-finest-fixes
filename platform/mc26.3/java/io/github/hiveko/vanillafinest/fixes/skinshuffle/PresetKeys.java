package io.github.hiveko.vanillafinest.fixes.skinshuffle;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import io.github.hiveko.vanillafinest.fixes.VanillaFinestFixes;

/**
 * Gives Skin Shuffle's first nine skins (presets) the quick-change keys 1 to 9 in the order they stand in
 * the list: the first skin answers the "Preset Keybind 1" key, the second "Preset Keybind 2", and so on.
 * Skins after the ninth have no key. Skin Shuffle itself leaves every new skin without a key, so the keys
 * did nothing until each skin was given one by hand on its edit screen.
 *
 * <p>The numbers are set again whenever Skin Shuffle saves its list (after a skin is added, deleted, moved
 * or edited) and after it loads the list, so they always follow the order on the Kinézetek screen. A number
 * chosen by hand on the edit screen is replaced by the skin's place in the list.
 *
 * <p>Skin Shuffle is reached by reflection, so the Fixes mod does not need it to compile; if its code
 * changes, nothing happens (logged once).
 */
public final class PresetKeys {
    private static final String MANAGER = "dev.imb11.skinshuffle.client.config.SkinPresetManager";
    private static final int KEYS = 9;
    private static final int NONE = -1;

    private static boolean ready;
    private static boolean failed;
    private static Method loadedPresets;
    private static Method savePresets;
    private static Field loadingLock;
    private static Method getId;
    private static Method setId;

    private PresetKeys() {
    }

    /** Numbers the skins by their place in the list; returns whether a number changed. */
    public static boolean number() {
        if (!init()) return false;
        try {
            List<?> presets = (List<?>) loadedPresets.invoke(null);
            boolean changed = false;
            for (int i = 0; i < presets.size(); i++) {
                Object preset = presets.get(i);
                if (preset == null) continue;
                int want = i < KEYS ? i + 1 : NONE;
                if ((int) getId.invoke(preset) != want) {
                    setId.invoke(preset, want);
                    changed = true;
                }
            }
            return changed;
        } catch (ReflectiveOperationException | RuntimeException e) {
            fail(e);
            return false;
        }
    }

    /** After the list was loaded: numbers it and saves it when a number changed. */
    public static void numberAndSave() {
        if (!init()) return;
        try {
            if (loadingLock != null && loadingLock.getBoolean(null)) return;
            if (number()) savePresets.invoke(null);
        } catch (ReflectiveOperationException | RuntimeException e) {
            fail(e);
        }
    }

    private static boolean init() {
        if (ready) return true;
        if (failed) return false;
        try {
            Class<?> manager = Class.forName(MANAGER);
            loadedPresets = manager.getMethod("getLoadedPresets");
            savePresets = manager.getMethod("savePresets");
            try {
                loadingLock = manager.getField("LOADING_LOCK");
            } catch (NoSuchFieldException ignored) {
                loadingLock = null;
            }
            Class<?> preset = Class.forName("dev.imb11.skinshuffle.client.preset.SkinPreset");
            getId = preset.getMethod("getKeybindId");
            setId = preset.getMethod("setKeybindId", int.class);
            ready = true;
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            fail(e);
            return false;
        }
    }

    private static void fail(Throwable e) {
        if (failed) return;
        failed = true;
        ready = false;
        VanillaFinestFixes.LOGGER.warn("Skin Shuffle: quick-change keys not numbered ({})", e.toString());
    }
}
