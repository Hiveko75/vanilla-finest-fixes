package io.github.hiveko.vanillafinest.fixes.mixin.iris;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.hiveko.vanillafinest.fixes.iris.ShaderRefresh;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The two hooks of the shader refresh ({@link ShaderRefresh}), in Iris' main class:
 * its per-tick method (Iris calls it at the end of every client tick for its key bindings) drives the
 * refresh, and while the shader is held off, Iris' shader pack loading sees "shaders disabled" without
 * its setting being changed. Shader refresh module (26.3, Iris 1.11.7 only; see
 * {@link io.github.hiveko.vanillafinest.fixes.MixinPlugin}); targeted by name.
 */
@Mixin(targets = "net.irisshaders.iris.Iris", remap = false)
public abstract class ShaderRefreshMixin {
    @Inject(method = "handleKeybinds", at = @At("HEAD"), remap = false)
    private static void vanillaFinest$shaderRefreshTick(Minecraft minecraft, CallbackInfo ci) {
        ShaderRefresh.tick(minecraft);
    }

    @ModifyExpressionValue(method = "loadShaderpack",
            at = @At(value = "INVOKE", target = "Lnet/irisshaders/iris/config/IrisConfig;areShadersEnabled()Z"),
            remap = false)
    private static boolean vanillaFinest$holdShaderOff(boolean enabled) {
        return enabled && !ShaderRefresh.heldOff();
    }
}
