package io.github.hiveko.vanillafinest.fixes.mixin.voxy;

import io.github.hiveko.vanillafinest.fixes.voxy.ResizeRefresh;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Runs the resize refresh ({@link ResizeRefresh}) at the start of a client tick, between two frames, so that
 * buffers are never resized in the middle of a frame. Voxy module (26.3).
 */
@Mixin(Minecraft.class)
public abstract class ResizeRefreshTickMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void vanillaFinest$resizeRefreshTick(CallbackInfo ci) {
        ResizeRefresh.tick((Minecraft) (Object) this);
    }
}
