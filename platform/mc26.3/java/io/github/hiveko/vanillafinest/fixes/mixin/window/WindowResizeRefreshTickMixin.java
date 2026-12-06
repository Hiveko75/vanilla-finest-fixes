package io.github.hiveko.vanillafinest.fixes.mixin.window;

import io.github.hiveko.vanillafinest.fixes.window.WindowResizeRefresh;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Runs the window resize refresh ({@link WindowResizeRefresh}) at the start of a client tick. Always on (26.3);
 * it belongs to no other mod.
 */
@Mixin(Minecraft.class)
public abstract class WindowResizeRefreshTickMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void vanillaFinest$windowResizeRefreshTick(CallbackInfo ci) {
        WindowResizeRefresh.tick((Minecraft) (Object) this);
    }
}
