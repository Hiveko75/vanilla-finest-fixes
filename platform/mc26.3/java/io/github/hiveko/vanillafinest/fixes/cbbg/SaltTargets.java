package io.github.hiveko.vanillafinest.fixes.cbbg;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.RenderTargetDescriptor;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.textures.GpuTexture;
import io.github.hiveko.vanillafinest.fixes.VanillaFinestFixes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.Identifier;

/**
 * Keeps cbbg's colour depth through the post effects of Salt's Anti Aliasing (FXAA, SMAA, sharpening).
 *
 * <p>cbbg draws the world into a main target with 16-bit float colour and dithers it down to the screen's 8 bits
 * at the very end, which removes the banding in dark areas. Salt's effects run as post chains on the main target:
 * FXAA, for example, writes its result into an internal target ("swap") and copies it back into the main target.
 * The game creates such internal targets with 8-bit colour ({@code PostChain.addToFrame}: {@code RGBA8_UNORM}),
 * and cbbg only gives float colour to the targets of the game's own menu blur. So with FXAA on, the picture is cut
 * back to 8 bits before cbbg's dither, and the banding returns.
 *
 * <p>The fix: internal targets of Salt's post chains get the colour format of the main target when that is a
 * float format. When cbbg is off (also while an Iris shader pack is on, cbbg then turns itself off) the main target
 * is 8-bit and nothing changes. cbbg itself picks float variants of the pipelines that draw into float targets
 * ({@code FrontendRenderPass.setPipeline}), as it does for the blur.
 */
public final class SaltTargets {
    private static final String SALT_NAMESPACE = "salts_anti_aliasing";
    private static boolean logged;

    private SaltTargets() {
    }

    /** The descriptor of an internal target of the post chain {@code chain}, with float colour where it is needed. */
    public static RenderTargetDescriptor descriptor(Identifier chain, RenderTargetDescriptor descriptor) {
        if (!SALT_NAMESPACE.equals(chain.getNamespace())) {
            return descriptor;
        }
        RenderTargetDescriptor.TextureProperties color = descriptor.color();
        if (color == null || color.format() != GpuFormat.RGBA8_UNORM) {
            return descriptor;
        }
        GpuFormat main = mainFormat();
        if (main != GpuFormat.RGBA16_FLOAT && main != GpuFormat.RGBA32_FLOAT) {
            return descriptor;
        }
        if (!logged) {
            logged = true;
            VanillaFinestFixes.LOGGER.info("cbbg module: Salt's Anti Aliasing post effect {} uses {} for its targets", chain, main);
        }
        return new RenderTargetDescriptor(descriptor.width(), descriptor.height(),
                new RenderTargetDescriptor.TextureProperties(color.clearColor(), main), descriptor.depth());
    }

    private static GpuFormat mainFormat() {
        GameRenderer renderer = Minecraft.getInstance().gameRenderer;
        if (renderer == null) {
            return null;
        }
        RenderTarget main = renderer.mainRenderTarget();
        GpuTexture texture = main == null ? null : main.getColorTexture();
        return texture == null ? null : texture.getFormat();
    }
}
