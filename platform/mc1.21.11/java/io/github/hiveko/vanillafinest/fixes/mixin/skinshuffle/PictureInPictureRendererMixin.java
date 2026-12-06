package io.github.hiveko.vanillafinest.fixes.mixin.skinshuffle;

import io.github.hiveko.vanillafinest.fixes.skinshuffle.PreviewHead;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.pip.PictureInPictureRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Notes which entity preview is being drawn into its picture, from start to end of the drawing, so
 * {@link PreviewHead} can answer for it. Skin Shuffle module (1.21.11); see
 * {@link io.github.hiveko.vanillafinest.fixes.MixinPlugin}.
 */
@Mixin(PictureInPictureRenderer.class)
public abstract class PictureInPictureRendererMixin {
    @Inject(method = "prepare", at = @At("HEAD"), require = 0)
    private void vanillaFinest$beginPreview(PictureInPictureRenderState state, GuiRenderState guiState,
                                            int guiScale, CallbackInfo ci) {
        PreviewHead.begin(state);
    }

    @Inject(method = "prepare", at = @At("RETURN"), require = 0)
    private void vanillaFinest$endPreview(PictureInPictureRenderState state, GuiRenderState guiState,
                                          int guiScale, CallbackInfo ci) {
        PreviewHead.end();
    }
}
