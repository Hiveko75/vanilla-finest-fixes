package io.github.hiveko.vanillafinest.fixes.mixin.axiom;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.hiveko.vanillafinest.fixes.AxiomEditorEnglish;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Map;

/** Axiom module, 26.3: see {@link AxiomEditorEnglish}. */
@Mixin(ClientLanguage.class)
public abstract class AxiomEditorLanguageMixin {
    @ModifyExpressionValue(method = "loadFrom", at = @At(value = "INVOKE",
            target = "Ljava/util/Map;copyOf(Ljava/util/Map;)Ljava/util/Map;"))
    private static Map<String, String> vanillaFinest$axiomEditorEnglish(Map<String, String> translations,
                                                                       @Local(argsOnly = true) ResourceManager resourceManager,
                                                                       @Local(argsOnly = true) List<String> languages) {
        AxiomEditorEnglish.onLoad(resourceManager, languages, translations);
        return translations;
    }

    @Inject(method = "getOrDefault", at = @At("HEAD"), cancellable = true)
    private void vanillaFinest$axiomEditorText(String key, String defaultValue, CallbackInfoReturnable<String> cir) {
        String en = AxiomEditorEnglish.english(key);
        if (en != null) cir.setReturnValue(en);
    }
}
