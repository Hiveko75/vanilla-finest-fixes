package io.github.hiveko.vanillafinest.fixes.iris;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;

import io.github.hiveko.vanillafinest.fixes.FixesSettings;
import io.github.hiveko.vanillafinest.fixes.VanillaFinestFixes;
import net.minecraft.client.Minecraft;

/**
 * Does by itself what switching the shader off and on by hand does (Iris' toggle key pressed twice).
 *
 * <p>Measured on 26.3 with Iris 1.11.7, Complementary Unbound + Euphoria Patches and Voxy (RTX 5090, 3840x2160):
 * a shader pipeline that Iris builds in one go (at game start, on a reload, on a world join with the Euphoria
 * Patcher mod) ran at 72 to 77 fps in a test spot. After the shader was switched off, the game drew about a
 * second without it and the shader was switched on again, the same spot ran at 88 to 92 fps, until the next
 * pipeline was built. Reloading the shader in place did not help. Why is not known; this module only repeats
 * what helped.
 *
 * <p>How: once a shader pipeline that was not refreshed yet has been in use in a world for a moment (no screen
 * open), Iris is told to reload while {@link #heldOff()} makes it believe shaders are disabled, a number of
 * ticks later it reloads again with shaders. Iris' settings are not changed and nothing is written to
 * iris.properties. A pipeline that was built after the game ran without a shader for that long (the player
 * used the toggle key) counts as refreshed already.
 *
 * <p>Settings in config/vanilla-finest-fixes.properties: {@code shaderRefresh} (true/false),
 * {@code shaderRefreshOffTicks} (how long the shader stays off, default 20 = one second) and
 * {@code shaderRefreshDelayTicks} (how long the pipeline must be in use before, default 20).
 * Iris is reached by name (no compile-time dependency); the module is tied to the Iris version it was
 * tested with.
 */
public final class ShaderRefresh {
    private static final String ENABLED_KEY = "shaderRefresh";
    private static final String OFF_TICKS_KEY = "shaderRefreshOffTicks";
    private static final String DELAY_TICKS_KEY = "shaderRefreshDelayTicks";
    private static final int DEFAULT_OFF_TICKS = 20;
    private static final int DEFAULT_DELAY_TICKS = 20;
    /** At least this long between two refreshes, whatever rebuilds the pipeline. */
    private static final long MIN_GAP_MILLIS = 10_000L;

    private static volatile boolean heldOff;

    private static boolean failed;
    private static boolean lookedUp;
    private static Method getPipelineManager;
    private static Method getPipelineNullable;
    private static Method reload;
    private static Class<?> shaderPipelineClass;

    private static WeakReference<Object> seen = new WeakReference<>(null);
    private static WeakReference<Object> refreshed = new WeakReference<>(null);
    private static boolean wanted;       // the setting, read when a new pipeline is first seen
    private static int inUseTicks;       // ticks the current shader pipeline has been in use with no screen open
    private static int withoutShaderTicks;
    private static int offTicks;
    private static int offLength;
    private static long lastRefreshMillis;

    private ShaderRefresh() {
    }

    /** True while the shader is held off; read by the mixin in Iris' shader pack loading. */
    public static boolean heldOff() {
        return heldOff;
    }

    /** Called once per client tick (from Iris' own per-tick method). */
    public static void tick(Minecraft mc) {
        if (failed || mc == null || !lookUp()) {
            return;
        }
        if (heldOff) {
            if (++offTicks >= offLength || mc.level == null) {
                finish();
            }
            return;
        }
        if (mc.level == null || mc.player == null) {
            inUseTicks = 0;
            withoutShaderTicks = 0;
            return;
        }
        Object pipeline = currentPipeline();
        if (pipeline == null) {
            return;
        }
        if (!shaderPipelineClass.isInstance(pipeline)) {
            withoutShaderTicks++;
            inUseTicks = 0;
            return;
        }
        if (pipeline != seen.get()) {
            seen = new WeakReference<>(pipeline);
            inUseTicks = 0;
            wanted = Boolean.parseBoolean(FixesSettings.get(ENABLED_KEY, "true"));
            if (withoutShaderTicks >= number(OFF_TICKS_KEY, DEFAULT_OFF_TICKS)) {
                refreshed = new WeakReference<>(pipeline);   // built after a while without a shader: fast already
            }
        }
        withoutShaderTicks = 0;
        if (!wanted || pipeline == refreshed.get()) {
            return;
        }
        if (mc.gui.screen() != null || mc.gui.overlay() != null) {
            inUseTicks = 0;
            return;
        }
        if (++inUseTicks < number(DELAY_TICKS_KEY, DEFAULT_DELAY_TICKS)
                || System.currentTimeMillis() - lastRefreshMillis < MIN_GAP_MILLIS) {
            return;
        }
        start();
    }

    private static void start() {
        offLength = number(OFF_TICKS_KEY, DEFAULT_OFF_TICKS);
        offTicks = 0;
        lastRefreshMillis = System.currentTimeMillis();
        VanillaFinestFixes.LOGGER.info("Shader refresh: the shader is released for {} ticks and then built again", offLength);
        heldOff = true;
        if (!reload()) {
            heldOff = false;
        }
    }

    private static void finish() {
        heldOff = false;
        if (reload()) {
            Object pipeline = currentPipeline();
            seen = new WeakReference<>(pipeline);
            refreshed = new WeakReference<>(pipeline);
            VanillaFinestFixes.LOGGER.info("Shader refresh: done");
        }
        inUseTicks = 0;
        withoutShaderTicks = 0;
        lastRefreshMillis = System.currentTimeMillis();
    }

    /** Iris.reload(); false (and the module off for this session) when it fails. */
    private static boolean reload() {
        try {
            reload.invoke(null);
            return true;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            failed = true;
            VanillaFinestFixes.LOGGER.warn("Shader refresh: Iris could not reload; the shader refresh is off until the game is restarted", e);
            return false;
        }
    }

    private static Object currentPipeline() {
        try {
            Object manager = getPipelineManager.invoke(null);
            return manager == null ? null : getPipelineNullable.invoke(manager);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    private static boolean lookUp() {
        if (!lookedUp) {
            lookedUp = true;
            try {
                Class<?> iris = Class.forName("net.irisshaders.iris.Iris");
                getPipelineManager = iris.getMethod("getPipelineManager");
                getPipelineNullable = getPipelineManager.getReturnType().getMethod("getPipelineNullable");
                reload = iris.getMethod("reload");
                shaderPipelineClass = Class.forName("net.irisshaders.iris.pipeline.IrisRenderingPipeline");
            } catch (ReflectiveOperationException | LinkageError e) {
                failed = true;
                VanillaFinestFixes.LOGGER.warn("Shader refresh: Iris' pipeline classes not found; the shader refresh is off", e);
            }
        }
        return !failed;
    }

    private static int number(String key, int fallback) {
        try {
            return Math.max(1, Integer.parseInt(FixesSettings.get(key, Integer.toString(fallback)).trim()));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
