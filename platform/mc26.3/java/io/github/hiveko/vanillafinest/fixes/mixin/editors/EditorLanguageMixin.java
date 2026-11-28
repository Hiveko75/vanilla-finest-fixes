package io.github.hiveko.vanillafinest.fixes.mixin.editors;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.hiveko.vanillafinest.fixes.EditorEnglish;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Map;

/** Editor modules, 26.3 (Axiom, Flashback): see {@link EditorEnglish}. */
@Mixin(ClientLanguage.class)
public abstract class EditorLanguageMixin {
    @ModifyExpressionValue(method = "loadFrom", at = @At(value = "INVOKE",
            target = "Ljava/util/Map;copyOf(Ljava/util/Map;)Ljava/util/Map;"))
    private static Map<String, String> vanillaFinest$editorsEnglish(Map<String, String> translations,
                                                                   @Local(argsOnly = true) ResourceManager resourceManager,
                                                                   @Local(argsOnly = true) List<String> languages) {
        EditorEnglish.onLoad(resourceManager, languages, translations);
        return translations;
    }

    @Inject(method = "getOrDefault", at = @At("HEAD"), cancellable = true)
    private void vanillaFinest$editorText(String key, String defaultValue, CallbackInfoReturnable<String> cir) {
        String en = EditorEnglish.english(key);
        if (en != null) cir.setReturnValue(en);
    }
}
