package io.github.hiveko.vanillafinest.fixes.mixin.cullleaves;

import io.github.hiveko.vanillafinest.fixes.cullleaves.InnerLeaves;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Cull Leaves' inner-leaf check ({@code CullLeavesClient.shouldHideBlock}) without temporary objects, see
 * {@link InnerLeaves}. Same result as Cull Leaves 4.1.2: false unless a resource pack sets
 * {@code forceHideInnerLeaves}. Both of Cull Leaves' callers (Sodium's block renderer and Minecraft's own)
 * only ask for leaf blocks. Cull Leaves module (26.x, 4.1.2 only; see
 * {@link io.github.hiveko.vanillafinest.fixes.MixinPlugin}); targeted by name.
 */
@Mixin(targets = "eu.midnightdust.cullleaves.CullLeavesClient", remap = false)
public abstract class CullLeavesClientMixin {
    @Shadow(remap = false)
    public static boolean forceHideInnerLeaves;

    /**
     * @author Hiveko
     * @reason Cull Leaves 4.1.2 creates 7 objects per leaf block in a chunk rebuild; this creates none.
     */
    @Overwrite(remap = false)
    public static boolean shouldHideBlock(BlockAndTintGetter world, BlockPos pos) {
        return forceHideInnerLeaves && InnerLeaves.enclosed(world, pos);
    }
}
