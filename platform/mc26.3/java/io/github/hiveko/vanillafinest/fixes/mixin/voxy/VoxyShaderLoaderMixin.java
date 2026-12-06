package io.github.hiveko.vanillafinest.fixes.mixin.voxy;

import io.github.hiveko.vanillafinest.fixes.voxy.ThickFogFade;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Voxy reads its shader sources through {@code ShaderLoader.parse}; the source of its last step gets the thick
 * fog fade ({@link ThickFogFade}). Voxy module (26.3, Voxy 0.2.20 only), targeted by name.
 */
@Mixin(targets = "me.cortex.voxy.client.core.gl.shader.ShaderLoader", remap = false)
public class VoxyShaderLoaderMixin {
    @Inject(method = "parse", at = @At("RETURN"), cancellable = true, remap = false)
    private static void vanillaFinest$thickFogFade(String id, CallbackInfoReturnable<String> cir) {
        String source = cir.getReturnValue();
        String patched = ThickFogFade.patch(id, source);
        if (patched != source) {
            cir.setReturnValue(patched);
        }
    }
}
