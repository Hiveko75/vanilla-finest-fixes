package io.github.hiveko.vanillafinest.fixes.mixin.iris;

import io.github.hiveko.vanillafinest.fixes.iris.PipDepth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Iris 1.11.2 asks {@code isPackInUseQuick()} before it changes the depth test, the depth clear and the
 * projection for its classic depth. While a menu picture is drawn the answer is "no", so the picture keeps
 * Minecraft's own depth from start to end (see {@link PipDepth}).
 */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.Iris", remap = false)
public abstract class IrisPipDepthMixin {
    @Inject(method = "isPackInUseQuick", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void vanillaFinest$noPackInPip(CallbackInfoReturnable<Boolean> cir) {
        if (PipDepth.active()) cir.setReturnValue(false);
    }
}
