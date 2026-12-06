package io.github.hiveko.vanillafinest.fixes.voxy;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import com.mojang.blaze3d.pipeline.RenderTarget;
import io.github.hiveko.vanillafinest.fixes.VanillaFinestFixes;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL45C;

/**
 * Test settings for finding out which part of a resize ends Voxy's slow state (see {@link ResizeRefresh}).
 * Not for normal play. Each one does a single thing that a real resize does together with the others; it is
 * chosen with {@code voxyResizeRefresh} in config/vanilla-finest-fixes.properties and replaces the resize:
 * <ul>
 *   <li>{@code colour}: every colour buffer of the Iris shader pipeline gets new storage at its own size (the
 *       call Iris makes for each buffer on a resize), and Iris is told to clear them all on the next frame.
 *       Voxy draws its distant terrain into some of these buffers.</li>
 *   <li>{@code depth}: the game's main render target (colour and depth texture) is created again at its own
 *       size. Iris attaches the new depth texture to its framebuffers by itself.</li>
 *   <li>{@code reattach}: the colour buffers are taken off Voxy's two framebuffers and attached again.</li>
 *   <li>{@code surface}: the window surface is configured again (what the game does first after a resize).</li>
 *   <li>{@code nosampler}: no one-off step. While Voxy draws into one of its framebuffers, that framebuffer's
 *       own depth texture is taken off the texture units the shader's samplers were bound to.</li>
 * </ul>
 * Iris and Voxy are reached by name, there is no compile-time dependency on them.
 */
final class RefreshTests {
    private static final int FIRST_SAMPLER_UNIT = 6;     // Voxy's BASE_SAMPLER_BINDING_INDEX
    private static final int SAMPLER_UNITS = 32;

    private static final int[] lastUnit = {-1, -1};      // unit the own depth texture was found on: opaque, translucent
    private static final boolean[] reported = new boolean[2];
    private static boolean unbindFailed;

    private RefreshTests() {
    }

    static boolean isOneOff(String mode) {
        return switch (mode) {
            case "colour", "depth", "reattach", "surface" -> true;
            default -> false;
        };
    }

    /** Runs one of the one-off tests. Called at the start of a client tick, on the render thread. */
    static void run(String mode, Minecraft mc, Object voxyRenderSystem) {
        try {
            switch (mode) {
                case "colour" -> colour();
                case "depth" -> depth(mc);
                case "reattach" -> reattach(voxyRenderSystem);
                case "surface" -> {
                    mc.invalidateSurfaceConfiguration();
                    VanillaFinestFixes.LOGGER.info("Voxy resize refresh test 'surface': the window surface will be configured again");
                }
                default -> {
                }
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            VanillaFinestFixes.LOGGER.warn("Voxy resize refresh test '{}' failed", mode, e);
        }
    }

    private static void colour() throws ReflectiveOperationException {
        Class<?> iris = Class.forName("net.irisshaders.iris.Iris");
        Object manager = iris.getMethod("getPipelineManager").invoke(null);
        Object pipeline = manager == null ? null : manager.getClass().getMethod("getPipelineNullable").invoke(manager);
        if (pipeline == null || !"net.irisshaders.iris.pipeline.IrisRenderingPipeline".equals(pipeline.getClass().getName())) {
            VanillaFinestFixes.LOGGER.info("Voxy resize refresh test 'colour': no shader pipeline, nothing done");
            return;
        }
        Field targetsField = pipeline.getClass().getDeclaredField("renderTargets");
        targetsField.setAccessible(true);
        Object targets = targetsField.get(pipeline);
        int count = (Integer) targets.getClass().getMethod("getRenderTargetCount").invoke(targets);
        Method get = targets.getClass().getMethod("get", int.class);
        int done = 0;
        for (int i = 0; i < count; i++) {
            Object target = get.invoke(targets, i);
            if (target == null) {
                continue;       // Iris creates its buffers when they are first needed
            }
            int width = (Integer) target.getClass().getMethod("getWidth").invoke(target);
            int height = (Integer) target.getClass().getMethod("getHeight").invoke(target);
            Method resize = target.getClass().getDeclaredMethod("resize", int.class, int.class);
            resize.setAccessible(true);
            resize.invoke(target, width, height);
            done++;
        }
        Field fullClear = targets.getClass().getDeclaredField("fullClearRequired");
        fullClear.setAccessible(true);
        fullClear.setBoolean(targets, true);
        VanillaFinestFixes.LOGGER.info("Voxy resize refresh test 'colour': {} of {} Iris colour buffers got new storage at their own size",
                done, count);
    }

    private static void depth(Minecraft mc) {
        RenderTarget main = mc.gameRenderer.mainRenderTarget();
        int width = main.width;
        int height = main.height;
        main.resize(width, height);
        VanillaFinestFixes.LOGGER.info("Voxy resize refresh test 'depth': the game's main render target was created again at {}x{}",
                width, height);
    }

    private static void reattach(Object voxyRenderSystem) throws ReflectiveOperationException {
        Object pipeline = pipelineOf(voxyRenderSystem);
        Method getData = pipeline == null ? null : findMethod(pipeline.getClass(), "_getData");
        if (getData == null) {
            VanillaFinestFixes.LOGGER.info("Voxy resize refresh test 'reattach': Voxy is not on its shader pipeline, nothing done");
            return;
        }
        Object data = getData.invoke(pipeline);
        int[] opaque = (int[]) data.getClass().getField("opaqueDrawTargets").get(data);
        int[] translucent = (int[]) data.getClass().getField("translucentDrawTargets").get(data);
        int statusOpaque = reattach(framebufferId(pipeline, "fb"), opaque);
        int statusTranslucent = reattach(framebufferId(pipeline, "fbTranslucent"), translucent);
        VanillaFinestFixes.LOGGER.info("Voxy resize refresh test 'reattach': {} + {} colour buffers attached again (framebuffer status 0x{} and 0x{})",
                opaque.length, translucent.length, Integer.toHexString(statusOpaque), Integer.toHexString(statusTranslucent));
    }

    private static int reattach(int framebuffer, int[] textures) {
        for (int i = 0; i < textures.length; i++) {
            GL45C.glNamedFramebufferTexture(framebuffer, GL45C.GL_COLOR_ATTACHMENT0 + i, 0, 0);
        }
        for (int i = 0; i < textures.length; i++) {
            GL45C.glNamedFramebufferTexture(framebuffer, GL45C.GL_COLOR_ATTACHMENT0 + i, textures[i], 0);
        }
        return GL45C.glCheckNamedFramebufferStatus(framebuffer, GL45C.GL_FRAMEBUFFER);
    }

    /**
     * Test "nosampler": called right after Voxy bound its framebuffer and the shader's samplers for the opaque or
     * the translucent pass. Takes the framebuffer's own depth texture off the sampler units.
     */
    static void unbindOwnDepth(Object pipeline, boolean translucentPass) {
        if (unbindFailed) {
            return;
        }
        try {
            Object framebuffer = pipeline.getClass().getField(translucentPass ? "fbTranslucent" : "fb").get(pipeline);
            Object depth = framebuffer.getClass().getMethod("getDepthTex").invoke(framebuffer);
            if (depth == null) {
                return;         // not created yet on the first frame
            }
            int own = depth.getClass().getField("id").getInt(depth);
            int slot = translucentPass ? 1 : 0;
            int unit = lastUnit[slot];
            if (unit < 0 || GL45C.glGetIntegeri(GL45C.GL_TEXTURE_BINDING_2D, unit) != own) {
                unit = -1;
                for (int u = FIRST_SAMPLER_UNIT; u < FIRST_SAMPLER_UNIT + SAMPLER_UNITS; u++) {
                    if (GL45C.glGetIntegeri(GL45C.GL_TEXTURE_BINDING_2D, u) == own) {
                        unit = u;
                        break;
                    }
                }
                lastUnit[slot] = unit;
            }
            if (unit >= 0) {
                GL45C.glBindTextureUnit(unit, 0);
            }
            if (!reported[slot]) {
                reported[slot] = true;
                VanillaFinestFixes.LOGGER.info("Voxy resize refresh test 'nosampler': {} pass, the framebuffer's own depth texture {}",
                        translucentPass ? "translucent" : "opaque",
                        unit >= 0 ? "was bound to texture unit " + unit + " and is taken off it from now on" : "was not bound to a sampler unit");
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            unbindFailed = true;
            VanillaFinestFixes.LOGGER.warn("Voxy resize refresh test 'nosampler' failed; it is off until the game is restarted", e);
        }
    }

    private static Object pipelineOf(Object voxyRenderSystem) throws ReflectiveOperationException {
        if (voxyRenderSystem == null) {
            return null;
        }
        Field field = voxyRenderSystem.getClass().getDeclaredField("pipeline");
        field.setAccessible(true);
        return field.get(voxyRenderSystem);
    }

    private static int framebufferId(Object pipeline, String name) throws ReflectiveOperationException {
        Object depthFramebuffer = pipeline.getClass().getField(name).get(pipeline);
        Object framebuffer = depthFramebuffer.getClass().getField("framebuffer").get(depthFramebuffer);
        return framebuffer.getClass().getField("id").getInt(framebuffer);
    }

    private static Method findMethod(Class<?> type, String name) {
        try {
            return type.getMethod(name);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }
}
