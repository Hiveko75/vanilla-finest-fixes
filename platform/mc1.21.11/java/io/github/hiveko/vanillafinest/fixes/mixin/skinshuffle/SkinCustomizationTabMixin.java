package io.github.hiveko.vanillafinest.fixes.mixin.skinshuffle;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.hiveko.vanillafinest.fixes.skinshuffle.PresetKeys;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * On Skin Shuffle's skin edit screen, the quick-change key button only shows the key the skin has
 * ("Quick-change key: Ctrl + 2"): the number is given by the skin's place in the list
 * ({@link io.github.hiveko.vanillafinest.fixes.skinshuffle.PresetKeys}), so a number picked here would be
 * replaced at once. The button is greyed out and its tooltip says where the key comes from. Skin Shuffle is
 * targeted by name; if its code changes, nothing happens.
 */
@Pseudo
@Mixin(targets = "dev.imb11.skinshuffle.client.gui.components.SkinCustomizationTabComponent", remap = false)
public abstract class SkinCustomizationTabMixin {
    /**
     * Minecraft's {@code CycleButton.Builder.create(int, int, int, int, Component, OnValueChange)} under the
     * names it has in the installed game and in Skin Shuffle's jar; names inside another mod's code are not
     * translated when this mod is built.
     */
    private static final String CREATE = "Lnet/minecraft/class_5676$class_5677;method_32617("
            + "IIIILnet/minecraft/class_2561;"
            + "Lnet/minecraft/class_5676$class_5678;)"
            + "Lnet/minecraft/class_5676;";

    @ModifyExpressionValue(method = "initialize", at = @At(value = "INVOKE", target = CREATE, remap = false),
            require = 0, remap = false)
    private CycleButton<?> vanillaFinest$showKeyOnly(CycleButton<?> button) {
        button.active = false;
        // the skin's own number: Skin Shuffle starts the button at "None" whatever the skin has
        button.setMessage(PresetKeys.buttonText(PresetKeys.idOf(this)));
        button.setTooltip(Tooltip.create(Component.translatable("vf-fixes.skinshuffle.keybind_id.info")));
        return button;
    }
}
