package io.github.hiveko.vanillafinest.fixes.mixin.skinshuffle;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * On Skin Shuffle's skin edit screen, the quick-change key button only shows the key the skin has: the
 * number is given by the skin's place in the list ({@link io.github.hiveko.vanillafinest.fixes.skinshuffle.PresetKeys}),
 * so a number picked here would be replaced at once. The button is greyed out and its tooltip says where
 * the number comes from. Skin Shuffle is targeted by name; if its code changes, nothing happens.
 */
@Pseudo
@Mixin(targets = "dev.imb11.skinshuffle.client.gui.components.SkinCustomizationTabComponent", remap = false)
public abstract class SkinCustomizationTabMixin {
    private static final String CREATE = "Lnet/minecraft/client/gui/components/CycleButton$Builder;create("
            + "IIIILnet/minecraft/network/chat/Component;"
            + "Lnet/minecraft/client/gui/components/CycleButton$OnValueChange;)"
            + "Lnet/minecraft/client/gui/components/CycleButton;";

    @ModifyExpressionValue(method = "initialize", at = @At(value = "INVOKE", target = CREATE, remap = false),
            require = 0, remap = false)
    private CycleButton<?> vanillaFinest$showKeyOnly(CycleButton<?> button) {
        button.active = false;
        button.setTooltip(Tooltip.create(Component.translatable("vanilla-finest-fixes.skinshuffle.keybind_id.info")));
        return button;
    }
}
