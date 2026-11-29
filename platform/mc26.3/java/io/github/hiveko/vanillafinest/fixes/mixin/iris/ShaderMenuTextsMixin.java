package io.github.hiveko.vanillafinest.fixes.mixin.iris;

import io.github.hiveko.vanillafinest.fixes.ShaderMenuTexts;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.Map;

/**
 * Iris asks a shader pack's {@code LanguageMap} for the texts of a language every time the game looks a
 * text up while that pack is in use. Where the pack has no file for the language (or the file lacks
 * texts), the texts from resource packs are added ({@link ShaderMenuTexts}); the shader pack's files are
 * not touched. The result is kept until the game's texts are loaded again or another shader pack is
 * chosen, so a lookup costs one map read.
 */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.shaderpack.LanguageMap", remap = false)
public abstract class ShaderMenuTextsMixin {
    @Unique
    private final Map<String, Map<String, String>> vanillaFinest$texts = new HashMap<>();
    @Unique
    private Object vanillaFinest$generation;
    @Unique
    private String vanillaFinest$pack;

    @Inject(method = "getTranslations", at = @At("RETURN"), cancellable = true, remap = false)
    private void vanillaFinest$textsFromResourcePacks(String language, CallbackInfoReturnable<Map<String, String>> cir) {
        if (language == null) return;
        Map<String, String> texts;
        synchronized (vanillaFinest$texts) {
            Object generation = ShaderMenuTexts.generation();
            String pack = ShaderMenuTexts.currentPack();
            if (generation != vanillaFinest$generation || pack == null || !pack.equals(vanillaFinest$pack)) {
                vanillaFinest$texts.clear();
                vanillaFinest$generation = generation;
                vanillaFinest$pack = pack;
            }
            texts = vanillaFinest$texts.get(language);
            if (texts == null) {
                texts = ShaderMenuTexts.merge(pack, language, cir.getReturnValue());
                vanillaFinest$texts.put(language, texts);
            }
        }
        if (texts != ShaderMenuTexts.NONE) cir.setReturnValue(texts);
    }
}
