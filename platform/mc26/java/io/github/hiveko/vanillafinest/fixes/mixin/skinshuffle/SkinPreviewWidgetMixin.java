package io.github.hiveko.vanillafinest.fixes.mixin.skinshuffle;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * The same lowering as {@link OpenCarouselButtonMixin}, for Skin Shuffle 2.15 and later, where the player
 * preview over the button (title screen, pause menu) is a widget of its own instead of being drawn by the
 * button. The widget's box still ends 5 pixels above the button, so the player is drawn {@value #LOWER}
 * pixels lower, with the soles of the feet about 5 pixels above the button. Skin Shuffle is targeted by
 * name; with older versions, or if its code changes, nothing happens.
 */
@Pseudo
@Mixin(targets = "dev.imb11.skinshuffle.client.gui.widgets.SkinPreviewWidget", remap = false)
public abstract class SkinPreviewWidgetMixin {
    private static final int LOWER = 8;
    private static final String PREVIEW =
            "Ldev/imb11/skinshuffle/client/gui/renderer/SkinPreviewRenderer;renderSkinPreview("
                    + "Lnet/minecraft/client/gui/GuiGraphicsExtractor;Ldev/imb11/skinshuffle/client/preset/SkinPreset;"
                    + "IIIIIIFLdev/imb11/skinshuffle/client/config/SkinShuffleConfig$SkinRenderStyle;ZF)V";

    /** Top of the box. */
    @ModifyArg(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = PREVIEW, remap = false),
            index = 5, require = 0, remap = false)
    private int vanillaFinest$lowerTop(int y1) {
        return y1 + LOWER;
    }

    /** Bottom of the box. */
    @ModifyArg(method = "extractWidgetRenderState", at = @At(value = "INVOKE", target = PREVIEW, remap = false),
            index = 7, require = 0, remap = false)
    private int vanillaFinest$lowerBottom(int y2) {
        return y2 + LOWER;
    }
}
