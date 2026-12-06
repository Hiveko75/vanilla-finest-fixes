package io.github.hiveko.vanillafinest.fixes.mixin.voxy;

import io.github.hiveko.vanillafinest.fixes.voxy.ResizeRefresh;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Test setting {@code voxyResizeRefresh=nosampler} (see {@link ResizeRefresh}): Voxy binds the shader's samplers
 * right after it binds its framebuffer for the opaque and for the translucent pass. Among them is the depth
 * texture of that same framebuffer ({@code vxDepthTexOpaque}, {@code vxDepthTexTrans}). With the test setting on,
 * that one texture is taken off its unit again. Does nothing otherwise. Voxy module (26.3, Voxy 0.2.20 only),
 * targeted by name.
 */
@Mixin(targets = "me.cortex.voxy.client.core.IrisVoxyRenderPipeline", remap = false)
public abstract class IrisVoxyRenderPipelineMixin {
    @Inject(method = "setupAndBindOpaque", at = @At("TAIL"), remap = false)
    private void vanillaFinest$ownDepthOffSamplersOpaque(CallbackInfo ci) {
        if (ResizeRefresh.noSampler()) {
            ResizeRefresh.unbindOwnDepth(this, false);
        }
    }

    @Inject(method = "setupAndBindTranslucent", at = @At("TAIL"), remap = false)
    private void vanillaFinest$ownDepthOffSamplersTranslucent(CallbackInfo ci) {
        if (ResizeRefresh.noSampler()) {
            ResizeRefresh.unbindOwnDepth(this, true);
        }
    }
}
