package io.github.hiveko.vanillafinest.fixes.mixin.skinshuffle;

import io.github.hiveko.vanillafinest.fixes.skinshuffle.PreviewHead;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Entity Model Features' "head_yaw" and "head_pitch" for a player preview that has no entity: answered
 * from the preview's own state instead of 0, so a player model animated by a resource pack turns its
 * head after the mouse in Skin Shuffle's preview. Entity Model Features is targeted by name; without it
 * (or when these methods are gone) nothing happens.
 */
@Pseudo
@Mixin(targets = "traben.entity_model_features.models.animation.math.EMFMath", remap = false)
public abstract class EmfHeadAnglesMixin {
    @Inject(method = "getHeadYaw", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void vanillaFinest$previewYaw(CallbackInfoReturnable<Float> cir) {
        if (PreviewHead.active()) cir.setReturnValue(PreviewHead.yaw());
    }

    @Inject(method = "getHeadPitch", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private static void vanillaFinest$previewPitch(CallbackInfoReturnable<Float> cir) {
        if (PreviewHead.active()) cir.setReturnValue(PreviewHead.pitch());
    }
}
