package io.github.hiveko.vanillafinest.fixes.mixin.datapacktexts;

import io.github.hiveko.vanillafinest.fixes.DataPackTexts;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Plain data pack texts in {@code ClientboundSetActionBarTextPacket} made translatable ({@link DataPackTexts}). */
@Mixin(net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket.class)
public abstract class ActionBarPacketMixin {
    @Inject(method = "text", at = @At("RETURN"), cancellable = true)
    private void vanillaFinest$translateText(CallbackInfoReturnable<Component> cir) {
        Component text = cir.getReturnValue();
        Component translated = DataPackTexts.translate(text);
        if (translated != text) cir.setReturnValue(translated);
    }
}
