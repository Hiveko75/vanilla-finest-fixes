package io.github.hiveko.vanillafinest.fixes.mixin.skinshuffle;

import io.github.hiveko.vanillafinest.fixes.skinshuffle.TitleRow;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps Skin Shuffle's title screen button level with the bottom row of buttons ({@link TitleRow}).
 * Checked while the screen is drawn, not when it is built, so it also holds when another mod moves the
 * rows after the screen was built. Skin Shuffle module (26.x).
 */
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin extends Screen {
    protected TitleScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "extractRenderState", at = @At("HEAD"), require = 0)
    private void vanillaFinest$alignSkinShuffle(CallbackInfo ci) {
        TitleRow.align(this.children());
    }
}
