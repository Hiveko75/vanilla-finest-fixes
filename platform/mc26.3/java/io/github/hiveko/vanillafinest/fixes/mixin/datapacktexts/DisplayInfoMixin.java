package io.github.hiveko.vanillafinest.fixes.mixin.datapacktexts;

import io.github.hiveko.vanillafinest.fixes.DataPackTexts;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Plain data pack texts in {@code DisplayInfo} made translatable ({@link DataPackTexts}). */
@Mixin(net.minecraft.advancements.DisplayInfo.class)
public abstract class DisplayInfoMixin {
    @Inject(method = "title", at = @At("RETURN"), cancellable = true)
    private void vanillaFinest$translateTitle(CallbackInfoReturnable<Component> cir) {
        Component text = cir.getReturnValue();
        Component translated = DataPackTexts.translate(text);
        if (translated != text) cir.setReturnValue(translated);
    }
    @Inject(method = "description", at = @At("RETURN"), cancellable = true)
    private void vanillaFinest$translateDescription(CallbackInfoReturnable<Component> cir) {
        Component text = cir.getReturnValue();
        Component translated = DataPackTexts.translate(text);
        if (translated != text) cir.setReturnValue(translated);
    }
}
