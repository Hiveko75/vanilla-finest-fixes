package io.github.hiveko.vanillafinest.fixes.mixin.esm;

import io.github.hiveko.vanillafinest.fixes.EsmBlockNames;
import io.github.hiveko.vanillafinest.fixes.EsmSoundNames;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Extreme Sound Muffler 4.06's list rows show their text as it was given. In the Blocks list that is the block
 * name ESM saved the first time (English on a new instance), so the list stayed English in another language.
 * After a row is made, a block's English name is replaced by its name in the game's language ({@link EsmBlockNames});
 * sound ids ("minecraft:…") get a readable name ({@link EsmSoundNames}) with the id in the tooltip. Only the shown text changes: ESM still keeps and
 * saves its own names, so muffled blocks stay muffled. Extreme Sound Muffler module (26.3, any ESM version; see
 * {@link io.github.hiveko.vanillafinest.fixes.MixinPlugin}); targeted by name, in the optional mixin list, and it
 * leaves the rows alone when ESM's row class is missing or is no widget (made with 4.06).
 */
@Pseudo
@Mixin(targets = "com.leobeliik.extremesoundmuffler.gui.buttons.soundSlider.ESMSlider", remap = false)
public abstract class EsmSliderMixin {
    @Unique
    private static boolean vanillaFinest$failed;

    @Inject(method = "<init>", at = @At("RETURN"), remap = false, require = 0)
    private void vanillaFinest$blockNameInGameLanguage(CallbackInfo ci) {
        // another ESM version may build its rows differently: then the rows keep ESM's own text
        if (vanillaFinest$failed || !((Object) this instanceof AbstractWidget self)) return;
        try {
            Component message = self.getMessage();
            if (message == null) return;
            String text = message.getString();
            String shown = EsmBlockNames.shown(text);
            // keep the colour ESM gave the row (green when muffled)
            if (!shown.equals(text)) {
                self.setMessage(Component.literal(shown).withStyle(message.getStyle()));
                return;
            }
            // sound rows: a readable name in the game's language, the id in the tooltip
            String name = EsmSoundNames.name(text);
            if (name != null && !name.equals(text)) {
                self.setMessage(Component.literal(name).withStyle(message.getStyle()));
                self.setTooltip(Tooltip.create(Component.literal(text)));
            }
        } catch (RuntimeException | LinkageError e) {
            vanillaFinest$failed = true;
            org.slf4j.LoggerFactory.getLogger("Vanilla Finest Fixes")
                    .warn("Extreme Sound Muffler module: could not rename the list rows, they keep ESM's own text: {}", e.toString());
        }
    }
}
