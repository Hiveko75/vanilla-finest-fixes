package io.github.hiveko.vanillafinest.fixes.mixin.cbbg;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.resource.RenderTargetDescriptor;
import io.github.hiveko.vanillafinest.fixes.cbbg.SaltTargets;
import net.minecraft.client.renderer.PostChain;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Internal targets of Salt's Anti Aliasing post chains take the main target's float colour format when cbbg has
 * given it one ({@link SaltTargets}). cbbg module (26.3, cbbg 1.5 with Salt's Anti Aliasing; see
 * {@link io.github.hiveko.vanillafinest.fixes.MixinPlugin}). cbbg changes the same descriptor for the menu blur
 * chain; both changes apply one after the other and never to the same chain.
 */
@Mixin(PostChain.class)
public abstract class PostChainSaltTargetsMixin {
    @ModifyExpressionValue(
            method = "addToFrame",
            at = @At(value = "NEW", target = "com/mojang/blaze3d/resource/RenderTargetDescriptor"))
    private RenderTargetDescriptor vanillaFinest$saltTargetFormat(RenderTargetDescriptor descriptor) {
        return SaltTargets.descriptor(((PostChain) (Object) this).id(), descriptor);
    }
}
