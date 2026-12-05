package io.github.hiveko.vanillafinest.fixes.voxy;

import java.lang.reflect.Method;

import io.github.hiveko.vanillafinest.fixes.FixesSettings;
import io.github.hiveko.vanillafinest.fixes.VanillaFinestFixes;

/**
 * Lets every new Voxy renderer see a window resize once, shortly after it was created.
 *
 * <p>Measured on 26.3 with Voxy 0.2.20, Iris 1.11.7 and Complementary Unbound + Euphoria Patches (RTX 5090,
 * 3840x2160): a newly created Voxy renderer (after joining a world, after a shader reload, after Voxy or its
 * rendering was switched off and on) needs about 2.3 ms of GPU time for its opaque pass, where the same quads
 * take about 0.6 ms after the window was resized and resized back (leaving and re-entering fullscreen). Why is
 * not known. This repeats the resize for Voxy alone: for a few frames its viewport is reported smaller than it
 * is, which makes Voxy replace its screen-sized buffers, and then the real size is reported again.
 *
 * <p>Settings in config/vanilla-finest-fixes.properties, read when a renderer is created:
 * {@code voxyResizeRefresh} (true/false), {@code voxyResizeRefreshDelayFrames} (frames a new renderer draws
 * before the refresh, default 30), {@code voxyResizeRefreshFrames} (how many frames the smaller size is
 * reported, default 3) and {@code voxyResizeRefreshPercent} (the smaller size in percent of the real one,
 * default 50). During those frames Voxy draws its distant terrain at the smaller size.
 */
public final class ResizeRefresh {
    private static final String ENABLED_KEY = "voxyResizeRefresh";
    private static final String DELAY_KEY = "voxyResizeRefreshDelayFrames";
    private static final String FRAMES_KEY = "voxyResizeRefreshFrames";
    private static final String PERCENT_KEY = "voxyResizeRefreshPercent";

    private static boolean shadowLookedUp;
    private static Method irisShadowActive;

    private ResizeRefresh() {
    }

    /** The frames of one renderer during which the smaller size is reported: [first, last], or null when off. */
    public static int[] window() {
        if (!Boolean.parseBoolean(FixesSettings.get(ENABLED_KEY, "true").trim())) {
            return null;
        }
        int first = number(DELAY_KEY, 30, 1, 100_000) + 1;
        return new int[] {first, first + number(FRAMES_KEY, 3, 1, 1_000) - 1};
    }

    /** The size to report instead of the real one. */
    public static int smaller(int size, int percent) {
        return Math.max(1, size * percent / 100);
    }

    public static int percent() {
        return number(PERCENT_KEY, 50, 1, 99);
    }

    public static void logStart(int width, int height, int smallWidth, int smallHeight, int frames) {
        VanillaFinestFixes.LOGGER.info("Voxy resize refresh: new renderer, reporting {}x{} instead of {}x{} for {} frame(s)",
                smallWidth, smallHeight, width, height, frames);
    }

    /** True while Iris draws its shadow pass (Voxy sets up a separate viewport for it, with the shadow map's size). */
    public static boolean shadowPass() {
        if (!shadowLookedUp) {
            shadowLookedUp = true;
            try {
                irisShadowActive = Class.forName("me.cortex.voxy.client.core.util.IrisUtil").getMethod("irisShadowActive");
            } catch (ReflectiveOperationException | LinkageError e) {
                VanillaFinestFixes.LOGGER.warn("Voxy resize refresh: Voxy's shadow pass check not found; shadow passes are counted as frames", e);
            }
        }
        if (irisShadowActive == null) {
            return false;
        }
        try {
            return (Boolean) irisShadowActive.invoke(null);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    private static int number(String key, int fallback, int min, int max) {
        try {
            return Math.max(min, Math.min(max, Integer.parseInt(FixesSettings.get(key, Integer.toString(fallback)).trim())));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
