package io.github.hiveko.vanillafinest.fixes.voxy;

import java.lang.reflect.Method;

import com.mojang.blaze3d.platform.Window;
import io.github.hiveko.vanillafinest.fixes.FixesSettings;
import io.github.hiveko.vanillafinest.fixes.VanillaFinestFixes;
import io.github.hiveko.vanillafinest.fixes.mixin.voxy.MinecraftInvoker;
import io.github.hiveko.vanillafinest.fixes.mixin.voxy.WindowInvoker;
import net.minecraft.client.Minecraft;

/**
 * Repeats, for every new Voxy renderer, what leaving and re-entering fullscreen does to the game's buffers.
 *
 * <p>Measured on 26.3 with Voxy 0.2.20, Iris 1.11.7 and Complementary Unbound + Euphoria Patches (RTX 5090,
 * 3840x2160): a newly created Voxy renderer (after joining a world, after a shader reload, after Voxy or its
 * rendering was switched off and on) needs about 2.3 ms of GPU time for its opaque pass, where the same quads
 * take about 0.6 ms after the window was resized and resized back (F11 twice). Why is not known. Telling only
 * Voxy about another size did not help (first version of this module), so this goes one level up.
 *
 * <p>Two ways, chosen with {@code voxyResizeRefresh} in config/vanilla-finest-fixes.properties:
 * <ul>
 *   <li>{@code buffers} (default): the game is told that its framebuffer is one pixel row lower, through the
 *       same method the window uses when its size changes ({@code Window.onFramebufferResize}), and one tick
 *       later it is told the real size again. The game, Iris, Voxy and every other mod resize their buffers
 *       twice, as with F11; the window itself is not touched. Tested in game: one percent less height for one
 *       tick was enough for the fast state; half the height for two ticks showed as a flash. The GUI is left
 *       out of both calls ({@link #keepGui()}): with one row less the game would otherwise pick a lower GUI
 *       scale for that tick where the scale is the largest one that fits (height = 240 x scale, for example
 *       scale 9 at 2160 rows), and it would lay an open screen out again.</li>
 *   <li>{@code window}: fullscreen is really toggled and toggled back (what the F11 key does).</li>
 *   <li>{@code off}.</li>
 * </ul>
 * Other settings: {@code voxyResizeRefreshDelayFrames} (frames a new renderer draws first, default 30),
 * {@code voxyResizeRefreshTicks} (how long the other state lasts; default 1, with {@code window} 10) and
 * {@code voxyResizeRefreshPixels} (how many pixel rows lower the other height is, default 1; {@code buffers} only).
 *
 * <p>For finding the cause there are test values of {@code voxyResizeRefresh} that do one part of a resize in
 * place of the resize: {@code colour}, {@code depth}, {@code reattach}, {@code surface} and {@code nosampler}
 * ({@link RefreshTests}). They can be joined with each other and with the resize by "+", for example
 * {@code nosampler+buffers}; the resize then follows the test steps after {@code voxyResizeRefreshGapTicks}
 * ticks (default 20).
 */
public final class ResizeRefresh {
    private static final String MODE_KEY = "voxyResizeRefresh";
    private static final String DELAY_KEY = "voxyResizeRefreshDelayFrames";
    private static final String TICKS_KEY = "voxyResizeRefreshTicks";
    private static final String PIXELS_KEY = "voxyResizeRefreshPixels";
    private static final String GAP_KEY = "voxyResizeRefreshGapTicks";

    private static boolean failed;
    private static boolean requested;
    private static int ticksLeft = -1;       // >= 0 while the other state is in effect
    private static int gapLeft = -1;         // >= 0 between a test step and the resize that follows it
    private static boolean windowMode;
    private static boolean noSampler;        // test value "nosampler" is set (read when a renderer draws its first frame)
    private static java.lang.ref.WeakReference<Object> renderer = new java.lang.ref.WeakReference<>(null);
    private static boolean keepGui;          // true while this class reports a framebuffer size to the game

    private static boolean shadowLookedUp;
    private static Method irisShadowActive;

    private ResizeRefresh() {
    }

    /**
     * The steps named by the setting, in the order given: "buffers" or "window" (the resize), "off", and the test
     * steps "colour", "depth", "reattach", "surface", "nosampler". Several can be joined with "+", for example
     * {@code nosampler+buffers} or {@code colour+buffers}. Unknown words are ignored; nothing valid means "buffers".
     */
    private static java.util.List<String> steps() {
        java.util.List<String> steps = new java.util.ArrayList<>();
        for (String word : FixesSettings.get(MODE_KEY, "buffers").toLowerCase(java.util.Locale.ROOT).split("[+,\\s]+")) {
            String step = switch (word) {
                case "buffers", "window", "depth", "reattach", "surface", "nosampler" -> word;
                case "colour", "color" -> "colour";
                case "off", "false" -> "off";
                default -> null;
            };
            if (step != null && !steps.contains(step)) {
                steps.add(step);
            }
        }
        if (steps.isEmpty()) {
            steps.add("buffers");
        }
        return steps;
    }

    /** Frames a new renderer draws before it asks for the refresh, or -1 when there is no one-off step. */
    public static int delayFrames() {
        java.util.List<String> steps = steps();
        boolean wasNoSampler = noSampler;
        noSampler = steps.contains("nosampler");
        if (noSampler && !wasNoSampler) {
            VanillaFinestFixes.LOGGER.info("Voxy resize refresh test 'nosampler' is on: Voxy's own depth textures are taken off the sampler units while it draws into them");
        }
        boolean oneOff = steps.stream().anyMatch(step -> !"nosampler".equals(step) && !"off".equals(step));
        return failed || !oneOff ? -1 : number(DELAY_KEY, 30, 1, 100_000);
    }

    /** True while the test value "nosampler" is set. */
    public static boolean noSampler() {
        return noSampler;
    }

    /** Test "nosampler", called by Voxy's shader pipeline after it bound a framebuffer and the samplers. */
    public static void unbindOwnDepth(Object pipeline, boolean translucentPass) {
        RefreshTests.unbindOwnDepth(pipeline, translucentPass);
    }

    /**
     * True while the refresh reports a framebuffer size: {@code Minecraft.resizeGui()} is skipped then, so the GUI
     * scale, an open screen and the mouse position stay as they are.
     */
    public static boolean keepGui() {
        return keepGui;
    }

    /** Reports a framebuffer size to the game the way the window does on a resize event, without the GUI part. */
    private static void report(Window window, int width, int height) {
        keepGui = true;
        try {
            ((WindowInvoker) (Object) window).vanillaFinest$onFramebufferResize(width, height);
        } finally {
            keepGui = false;
        }
    }

    /** Called by a Voxy renderer when it has drawn its first frames. The refresh itself runs at the next tick. */
    public static void request(Object voxyRenderSystem) {
        renderer = new java.lang.ref.WeakReference<>(voxyRenderSystem);
        requested = true;
    }

    /** Called at the start of every client tick (between two frames). */
    public static void tick(Minecraft mc) {
        if (failed) {
            return;
        }
        try {
            if (ticksLeft >= 0) {
                if (ticksLeft-- == 0) {
                    back(mc);
                }
                return;
            }
            if (gapLeft >= 0) {
                if (gapLeft-- == 0 && mc.level != null) {
                    resize(mc);
                }
                return;
            }
            if (!requested) {
                return;
            }
            requested = false;
            java.util.List<String> steps = steps();
            if (mc.level == null) {
                return;
            }
            boolean ranTest = false;
            for (String step : steps) {
                if (RefreshTests.isOneOff(step)) {
                    RefreshTests.run(step, mc, renderer.get());
                    ranTest = true;
                }
            }
            windowMode = steps.contains("window");
            if (!windowMode && !steps.contains("buffers")) {
                return;
            }
            int gap = ranTest ? number(GAP_KEY, 20, 0, 1200) : 0;     // frames are drawn between a test step and the resize
            if (gap > 0) {
                gapLeft = gap - 1;
            } else {
                resize(mc);
            }
        } catch (RuntimeException | LinkageError e) {
            failed = true;
            ticksLeft = -1;
            gapLeft = -1;
            VanillaFinestFixes.LOGGER.warn("Voxy resize refresh failed; it is off until the game is restarted", e);
        }
    }

    /** Starts the resize: the framebuffer is reported one row lower, or fullscreen is toggled. */
    private static void resize(Minecraft mc) {
        int ticks = number(TICKS_KEY, windowMode ? 10 : 1, 1, 200);
        if (windowMode) {
            ((MinecraftInvoker) mc).vanillaFinest$toggleFullscreen();
            VanillaFinestFixes.LOGGER.info("Voxy resize refresh: fullscreen toggled, toggling back in {} tick(s)", ticks);
        } else {
            Window window = mc.getWindow();
            Window.FramebufferSize real = window.queryFramebufferSize();
            int height = Math.max(1, real.height() - number(PIXELS_KEY, 1, 1, 100_000));
            if (height == real.height()) {
                return;     // a framebuffer one pixel high: there is no other height to report
            }
            report(window, real.width(), height);
            VanillaFinestFixes.LOGGER.info("Voxy resize refresh: buffers at {}x{} instead of {}x{} for {} tick(s)",
                    real.width(), height, real.width(), real.height(), ticks);
        }
        ticksLeft = ticks - 1;
    }

    private static void back(Minecraft mc) {
        if (windowMode) {
            ((MinecraftInvoker) mc).vanillaFinest$toggleFullscreen();
        } else {
            Window window = mc.getWindow();
            Window.FramebufferSize real = window.queryFramebufferSize();
            report(window, real.width(), real.height());
        }
        VanillaFinestFixes.LOGGER.info("Voxy resize refresh: done");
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
