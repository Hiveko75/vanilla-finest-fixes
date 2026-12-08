package io.github.hiveko.vanillafinest.fixes.mixin.polytone;

import com.mojang.blaze3d.shaders.ShaderType;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Map;
import java.util.regex.Pattern;

/**
 * Polytone module (26.1.2): Polytone 26.1.2-6.9.4 adds its coloured light code to every vertex shader that reads
 * the lightmap, also to other mods' shaders. That code imports the game's Globals block. MaLiLib 0.28.13 declares
 * {@code UseRgss}, one of Globals' members, in its own block in {@code legacy_terrain}, so the program no longer
 * links ("UseRgss already belongs to interface block ChunkFix"), and the resource reload fails with "Failed to
 * load required shader programs". Polytone 26.2-6.11.0 already skips such shaders: other mods' shaders are only
 * patched when they import Globals themselves. This is the same check for 26.1.2. Shaders of the game itself
 * (namespace minecraft), which Polytone's coloured light is made for, are patched as before.
 */
@Pseudo
@Mixin(targets = "net.mehvahdjukaar.polytone.content.shaders.light.ColoredLightsManager", remap = false)
public abstract class PolytoneShaderGlobalsMixin {
    @Unique
    private static final Pattern VANILLA_FINEST$GLOBALS_IMPORT = Pattern.compile("#moj_import\\s*<(minecraft:)?globals\\.glsl>");

    @Inject(method = "patchShaderSource", at = @At("HEAD"), cancellable = true, require = 0, remap = false)
    private void vanillaFinest$onlySafeShaders(Identifier shaderId, ShaderType type, String source,
                                               Map<Identifier, Resource> files, CallbackInfoReturnable<String> cir) {
        if (type != ShaderType.VERTEX || shaderId == null || source == null) return;
        if ("minecraft".equals(shaderId.getNamespace())) return;
        if (VANILLA_FINEST$GLOBALS_IMPORT.matcher(source).find()) return;
        cir.setReturnValue(source);
    }
}
