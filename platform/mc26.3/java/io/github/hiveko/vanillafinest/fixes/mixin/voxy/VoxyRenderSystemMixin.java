package io.github.hiveko.vanillafinest.fixes.mixin.voxy;

import io.github.hiveko.vanillafinest.fixes.voxy.ResizeRefresh;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

/**
 * The hook of the resize refresh ({@link ResizeRefresh}): where Voxy's renderer hands the screen size to its
 * viewport ({@code setupViewport}, once per frame for the main view and once for Iris' shadow pass), a new
 * renderer reports a smaller size for a few frames of the main view and then the real one again. Each renderer
 * does this once. Voxy module (26.3, Voxy 0.2.20 only; see
 * {@link io.github.hiveko.vanillafinest.fixes.MixinPlugin}); targeted by name.
 */
@Mixin(targets = "me.cortex.voxy.client.core.VoxyRenderSystem", remap = false)
public abstract class VoxyRenderSystemMixin {
    @Unique
    private int vanillaFinest$frames;          // main-view frames this renderer has set up, counted until the refresh is over
    @Unique
    private int[] vanillaFinest$window;        // first and last frame of the refresh; null: not read yet or switched off
    @Unique
    private int vanillaFinest$percent;
    @Unique
    private boolean vanillaFinest$done;

    @ModifyArgs(method = "setupViewport",
            at = @At(value = "INVOKE",
                    target = "Lme/cortex/voxy/client/core/rendering/Viewport;setScreenSize(II)Lme/cortex/voxy/client/core/rendering/Viewport;"),
            remap = false)
    private void vanillaFinest$resizeRefresh(Args args) {
        if (this.vanillaFinest$done || ResizeRefresh.shadowPass()) {
            return;
        }
        if (this.vanillaFinest$frames == 0) {
            this.vanillaFinest$window = ResizeRefresh.window();
            this.vanillaFinest$percent = ResizeRefresh.percent();
            if (this.vanillaFinest$window == null) {
                this.vanillaFinest$done = true;
                return;
            }
        }
        int frame = ++this.vanillaFinest$frames;
        int first = this.vanillaFinest$window[0];
        int last = this.vanillaFinest$window[1];
        if (frame > last) {
            this.vanillaFinest$done = true;
            return;
        }
        if (frame < first) {
            return;
        }
        int width = args.get(0);
        int height = args.get(1);
        int smallWidth = ResizeRefresh.smaller(width, this.vanillaFinest$percent);
        int smallHeight = ResizeRefresh.smaller(height, this.vanillaFinest$percent);
        if (frame == first) {
            ResizeRefresh.logStart(width, height, smallWidth, smallHeight, last - first + 1);
        }
        args.set(0, smallWidth);
        args.set(1, smallHeight);
    }
}
