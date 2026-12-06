package io.github.hiveko.vanillafinest.fixes.window;

import com.mojang.blaze3d.platform.Window;
import io.github.hiveko.vanillafinest.fixes.FixesSettings;
import io.github.hiveko.vanillafinest.fixes.VanillaFinestFixes;
import net.minecraft.client.Minecraft;
import org.lwjgl.sdl.SDLError;
import org.lwjgl.sdl.SDLVideo;

/**
 * Changes the size of the real window by one pixel row and back, once after every world load, while the game
 * runs in a window.
 *
 * <p>Measured on 26.3 (RTX 5090, driver 621.47, 3840x2160, shader pack on): when a world is loaded while the game
 * is in a window and fullscreen is entered afterwards, the game runs at about 61 to 66 fps where it reaches 88
 * when it was started in fullscreen. F11 pressed again and again does not change that, and neither does a resize
 * that only the game sees. Resizing the window by hand after the world has loaded does: fullscreen is as fast as
 * a fullscreen start then. Resizing it before the world loads does not help. Why is not known; the game itself
 * creates its buffers anew on every size change, so the difference is in how the driver or Windows keeps the
 * window's surface. This class does the resize by hand's job.
 *
 * <p>Settings in config/vanilla-finest-fixes.properties: {@code windowResizeRefresh} ({@code on}, the default;
 * {@code keep}: the window stays at the changed size; {@code off}), {@code windowResizeRefreshDelayTicks} (ticks
 * the world is on screen before the resize, default 40), {@code windowResizeRefreshTicks} (how long the changed
 * size lasts, default 2) and {@code windowResizeRefreshPixels} (rows taken off the height, default 1).
 *
 * <p>Not done in fullscreen, in a borderless or maximized window (SDL does not resize those) or while minimized.
 */
public final class WindowResizeRefresh {
    private static final String MODE_KEY = "windowResizeRefresh";
    private static final String DELAY_KEY = "windowResizeRefreshDelayTicks";
    private static final String TICKS_KEY = "windowResizeRefreshTicks";
    private static final String PIXELS_KEY = "windowResizeRefreshPixels";

    // SDL window flags: fullscreen 0x1, borderless 0x10, minimized 0x40, maximized 0x80
    private static final long NOT_A_PLAIN_WINDOW = 0x1L | 0x10L | 0x40L | 0x80L;

    private static boolean failed;
    private static Object lastLevel;
    private static int wait = -1;            // ticks the new world still has to be on screen, -1: nothing pending
    private static int ticksLeft = -1;       // >= 0 while the changed size is in effect
    private static int oldWidth;
    private static int oldHeight;
    private static int changedHeight;

    private WindowResizeRefresh() {
    }

    /** "on", "keep" or "off". */
    private static String mode() {
        String value = FixesSettings.get(MODE_KEY, "on").trim().toLowerCase(java.util.Locale.ROOT);
        return switch (value) {
            case "keep" -> "keep";
            case "off", "false" -> "off";
            default -> "on";
        };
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
            if (mc.level != lastLevel) {
                lastLevel = mc.level;
                wait = mc.level == null ? -1 : number(DELAY_KEY, 40, 1, 12_000);
            }
            if (wait < 0 || mc.player == null || mc.gui.screen() != null || mc.gui.overlay() != null) {
                return;         // nothing pending, or the world is not on screen (loading screen, menu)
            }
            if (wait-- > 0) {
                return;
            }
            String mode = mode();
            if ("off".equals(mode)) {
                return;
            }
            Window window = mc.getWindow();
            long handle = window.handle();
            long flags = SDLVideo.SDL_GetWindowFlags(handle);
            if ((flags & NOT_A_PLAIN_WINDOW) != 0) {
                VanillaFinestFixes.LOGGER.info("Window resize refresh: not in a plain window (fullscreen, borderless, maximized or minimized), nothing done");
                return;
            }
            int width = window.getScreenWidth();
            int height = window.getScreenHeight();
            int pixels = number(PIXELS_KEY, 1, 1, 400);
            int other = height - pixels > 240 ? height - pixels : height + pixels;     // the game's smallest window is 240 high
            if (!SDLVideo.SDL_SetWindowSize(handle, width, other)) {
                VanillaFinestFixes.LOGGER.warn("Window resize refresh: the window could not be resized: {}", SDLError.SDL_GetError());
                return;
            }
            oldWidth = width;
            oldHeight = height;
            changedHeight = other;
            if ("keep".equals(mode)) {
                VanillaFinestFixes.LOGGER.info("Window resize refresh: window at {}x{} instead of {}x{}, it stays that way",
                        width, other, width, height);
                return;
            }
            int ticks = number(TICKS_KEY, 2, 1, 200);
            ticksLeft = ticks - 1;
            VanillaFinestFixes.LOGGER.info("Window resize refresh: window at {}x{} instead of {}x{} for {} tick(s)",
                    width, other, width, height, ticks);
        } catch (RuntimeException | LinkageError e) {
            failed = true;
            ticksLeft = -1;
            VanillaFinestFixes.LOGGER.warn("Window resize refresh failed; it is off until the game is restarted", e);
        }
    }

    private static void back(Minecraft mc) {
        Window window = mc.getWindow();
        long handle = window.handle();
        boolean plain = (SDLVideo.SDL_GetWindowFlags(handle) & NOT_A_PLAIN_WINDOW) == 0;
        boolean untouched = window.getScreenWidth() == oldWidth && window.getScreenHeight() == changedHeight;
        if (plain && untouched) {
            SDLVideo.SDL_SetWindowSize(handle, oldWidth, oldHeight);
            VanillaFinestFixes.LOGGER.info("Window resize refresh: done, window back at {}x{}", oldWidth, oldHeight);
        } else {
            VanillaFinestFixes.LOGGER.info("Window resize refresh: the window was changed in the meantime ({}x{}{}), old size not restored",
                    window.getScreenWidth(), window.getScreenHeight(), plain ? "" : ", no longer a plain window");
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
