package io.github.hiveko.vanillafinest.fixes.skyboxify;

import java.util.IdentityHashMap;
import java.util.Map;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import io.github.hiveko.vanillafinest.fixes.VanillaFinestFixes;

/**
 * Lets shader packs draw Skyboxify's sky layers.
 *
 * <p>Skyboxify 3.4 tells Iris that its sky pipelines belong to the shader pack's textured sky program
 * ({@code IrisApi.assignPipeline(..., SKY_TEXTURED)}). But it asks the game for the compiled pipeline while the
 * sky is extracted ({@code SkyFeatureRenderer.createSubmit}, called from {@code SkyRenderer.extractRenderState}),
 * and keeps that object until it draws. Iris swaps a pipeline for the pack's program at that request, and only
 * while the level is being drawn ({@code IrisRenderingPipeline.shouldOverrideShaders}). Extraction runs before
 * that, so Skyboxify always gets its own plain shader, and with a shader pack on its layers go into the pack's
 * colour buffer as they are: not converted to the pack's light values and not known to the pack as sky layers.
 *
 * <p>Seen in game with Mellow and the Esperial End Sky pack: the sky came out about three times as bright as
 * without a shader. Measured on two screenshots of the same view, the picture with the shader equals the picture
 * without it put through Mellow's exposure and tonemap (six channel values, each within 3 of 255).
 *
 * <p>The fix: the pipeline each compiled pipeline was made from is remembered, and when Skyboxify sets the
 * compiled pipeline for drawing, the game is asked again. Without a shader pack the answer is the same object.
 */
public final class SkyboxPipelines {
    // Compiled pipeline -> the pipeline it was made from. Both calls come from the render thread. Skyboxify has one
    // pipeline per blend mode; after a resource reload the game compiles them again, so old entries are dropped.
    private static final Map<CompiledRenderPipeline, RenderPipeline> SOURCES = new IdentityHashMap<>();
    private static final int MAX_ENTRIES = 64;
    private static boolean logged;
    private static boolean failed;

    private SkyboxPipelines() {
    }

    /** What Skyboxify calls while the sky is extracted; the result is passed on unchanged. */
    public static CompiledRenderPipeline compiled(RenderPipeline pipeline) {
        CompiledRenderPipeline compiled = RenderSystem.getCompiledPipeline(pipeline);
        if (compiled != null && SOURCES.get(compiled) != pipeline) {
            if (SOURCES.size() >= MAX_ENTRIES) {
                SOURCES.clear();
            }
            SOURCES.put(compiled, pipeline);
        }
        return compiled;
    }

    /** The compiled pipeline to draw with: asked again now, so that a shader pack's program can take over. */
    public static CompiledRenderPipeline atDrawTime(CompiledRenderPipeline stored) {
        if (failed || stored == null) {
            return stored;
        }
        try {
            RenderPipeline source = SOURCES.get(stored);
            if (source == null) {
                return stored;
            }
            CompiledRenderPipeline now = RenderSystem.getCompiledPipelineNullable(source);
            if (now == null) {
                return stored;
            }
            if (now != stored && !logged) {
                logged = true;
                VanillaFinestFixes.LOGGER.info("Skyboxify module: sky layers are drawn with the shader pack's program");
            }
            return now;
        } catch (RuntimeException | LinkageError e) {
            failed = true;
            VanillaFinestFixes.LOGGER.warn("Skyboxify module failed; its sky layers are drawn as before until the game is restarted", e);
            return stored;
        }
    }
}
