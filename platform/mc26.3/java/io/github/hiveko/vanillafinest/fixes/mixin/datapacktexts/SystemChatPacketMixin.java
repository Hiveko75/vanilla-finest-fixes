package io.github.hiveko.vanillafinest.fixes.mixin.datapacktexts;

import io.github.hiveko.vanillafinest.fixes.DataPackTexts;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Plain data pack texts in {@code ClientboundSystemChatPacket} made translatable ({@link DataPackTexts}). */
@Mixin(net.minecraft.network.protocol.game.ClientboundSystemChatPacket.class)
public abstract class SystemChatPacketMixin {
    @Inject(method = "content", at = @At("RETURN"), cancellable = true)
    private void vanillaFinest$translateContent(CallbackInfoReturnable<Component> cir) {
        Component text = cir.getReturnValue();
        Component translated = DataPackTexts.translate(text);
        if (translated != text) cir.setReturnValue(translated);
    }
}
