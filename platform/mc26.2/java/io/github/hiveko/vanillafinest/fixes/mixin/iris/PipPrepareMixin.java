package io.github.hiveko.vanillafinest.fixes.mixin.iris;

import io.github.hiveko.vanillafinest.fixes.iris.PipDepth;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Marks the drawing of a menu picture (see {@link PipDepth}). Picture-in-picture depth fix, 26.2. */
@Mixin(PictureInPictureRenderer.class)
public abstract class PipPrepareMixin {
    @Inject(method = "prepare", at = @At("HEAD"), require = 0)
    private void vanillaFinest$beginPipDepth(PictureInPictureRenderState state, GuiRenderState guiState,
                                             FeatureRenderDispatcher features, int guiScale, CallbackInfo ci) {
        PipDepth.begin();
    }

    @Inject(method = "prepare", at = @At("RETURN"), require = 0)
    private void vanillaFinest$endPipDepth(PictureInPictureRenderState state, GuiRenderState guiState,
                                           FeatureRenderDispatcher features, int guiScale, CallbackInfo ci) {
        PipDepth.end();
    }
}
