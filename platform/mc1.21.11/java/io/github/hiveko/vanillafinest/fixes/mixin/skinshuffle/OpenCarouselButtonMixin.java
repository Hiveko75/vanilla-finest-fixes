package io.github.hiveko.vanillafinest.fixes.mixin.skinshuffle;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Stands the player of Skin Shuffle's button preview (title screen, pause menu) closer to the button.
 * Skin Shuffle draws the player in a box that ends 5 pixels above the button, and the player's feet are
 * well above the bottom of that box, so there were about 13 pixels of air between feet and button. The box
 * is drawn {@value #LOWER} pixels lower, which puts the soles of the feet level with the bottom edge of the
 * row above the button's own row (the icon row on the title screen), about 5 pixels above the button. Skin Shuffle is targeted by name; if its code changes, nothing happens.
 */
@Pseudo
@Mixin(targets = "dev.imb11.skinshuffle.client.gui.widgets.OpenCarouselButton", remap = false)
public abstract class OpenCarouselButtonMixin {
    private static final int LOWER = 8;
    /**
     * The button's drawing method (Minecraft's {@code AbstractButton.renderContents}) and the graphics class in
     * the call below, under the names they have in the installed game and in Skin Shuffle's jar. They are
     * written out because names inside another mod's code are not translated when this mod is built.
     */
    private static final String DRAW = "method_75752";
    private static final String PREVIEW =
            "Ldev/imb11/skinshuffle/client/gui/renderer/SkinPreviewRenderer;renderSkinPreview("
                    + "Lnet/minecraft/class_332;Ldev/imb11/skinshuffle/client/preset/SkinPreset;"
                    + "IIIIIIFLdev/imb11/skinshuffle/client/config/SkinShuffleConfig$SkinRenderStyle;ZF)V";

    /** Top of the box. */
    @ModifyArg(method = DRAW, at = @At(value = "INVOKE", target = PREVIEW, remap = false),
            index = 5, require = 0, remap = false)
    private int vanillaFinest$lowerTop(int y1) {
        return y1 + LOWER;
    }

    /** Bottom of the box. */
    @ModifyArg(method = DRAW, at = @At(value = "INVOKE", target = PREVIEW, remap = false),
            index = 7, require = 0, remap = false)
    private int vanillaFinest$lowerBottom(int y2) {
        return y2 + LOWER;
    }
}
