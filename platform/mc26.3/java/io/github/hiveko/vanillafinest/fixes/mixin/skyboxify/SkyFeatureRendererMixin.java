package io.github.hiveko.vanillafinest.fixes.mixin.skyboxify;

import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import io.github.hiveko.vanillafinest.fixes.skyboxify.SkyboxPipelines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Skyboxify's sky layers are drawn with the compiled pipeline the game gives at drawing time, not with the one
 * Skyboxify fetched while the sky was extracted ({@link SkyboxPipelines}). Skyboxify module (26.3, Skyboxify
 * 3.4 only; see {@link io.github.hiveko.vanillafinest.fixes.MixinPlugin}); targeted by name.
 */
@Mixin(targets = "btw.lowercase.skyboxify.skybox.renderer.SkyFeatureRenderer", remap = false)
public abstract class SkyFeatureRendererMixin {
    @Redirect(
            method = "createSubmit(Lbtw/lowercase/skyboxify/skybox/renderer/FeatureRenderer$Pipeline;Lbtw/lowercase/skyboxify/skybox/renderer/Geometry;Lbtw/lowercase/skyboxify/skybox/renderer/RenderUniforms;Lnet/minecraft/resources/Identifier;)Lbtw/lowercase/skyboxify/skybox/renderer/SkyFeatureRenderer$Submit;",
            at = @At(value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/systems/RenderSystem;getCompiledPipeline(Lcom/mojang/renderpearl/api/pipeline/RenderPipeline;)Lcom/mojang/renderpearl/api/pipeline/CompiledRenderPipeline;"),
            remap = false)
    private CompiledRenderPipeline vanillaFinest$rememberPipeline(RenderPipeline pipeline) {
        return SkyboxPipelines.compiled(pipeline);
    }

    @ModifyArg(
            method = "endFrame(Lcom/mojang/renderpearl/api/commands/RenderPass;)V",
            at = @At(value = "INVOKE",
                    target = "Lcom/mojang/renderpearl/api/commands/RenderPass;setPipeline(Lcom/mojang/renderpearl/api/pipeline/CompiledRenderPipeline;)V"),
            index = 0,
            remap = false)
    private CompiledRenderPipeline vanillaFinest$pipelineAtDrawTime(CompiledRenderPipeline stored) {
        return SkyboxPipelines.atDrawTime(stored);
    }
}
