package io.github.hiveko.vanillafinest.fixes.mixin.lanworld;

import com.llamalad7.mixinextras.sugar.Local;
import io.github.hiveko.vanillafinest.fixes.lanworld.WorldDataPacks;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.server.IntegratedServer;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * LAN World Plug-n-Play's World Options screen (pause menu) gets a Data Packs button next to Game Rules
 * ({@link WorldDataPacks}). LAN World Plug-n-Play is targeted by name; if its code changes, nothing happens.
 */
@Pseudo
@Mixin(targets = "io.github.satxm.mcwifipnp.client.WorldOptionsScreenNew", remap = false)
public abstract class WorldOptionsScreenNewMixin {
    @Inject(method = "generalOptions", at = @At(value = "FIELD", opcode = Opcodes.PUTFIELD,
            target = "Lio/github/satxm/mcwifipnp/client/WorldOptionsScreenNew;gameRulesButton:Lnet/minecraft/client/gui/components/Button;",
            shift = At.Shift.AFTER, remap = false), require = 0, remap = false)
    private void vanillaFinest$dataPacks(LinearLayout layout, IntegratedServer server, CallbackInfo ci,
                                         @Local GridLayout.RowHelper rows) {
        rows.addChild(WorldDataPacks.button((Screen) (Object) this, server));
    }
}
