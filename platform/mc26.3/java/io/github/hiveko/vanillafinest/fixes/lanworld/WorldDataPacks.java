package io.github.hiveko.vanillafinest.fixes.lanworld;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import io.github.hiveko.vanillafinest.fixes.VanillaFinestFixes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.storage.LevelResource;

/**
 * A "Data Packs" button for the world that is open: it shows the world's data packs on the usual pack
 * screen (with Packed Packs, on Packed Packs' screen, which takes the place of Minecraft's own), and when
 * the screen is left with changes, the world loads its data packs again with the new selection, as
 * {@code /datapack enable} and {@code /datapack disable} would.
 *
 * <p>The screen works on its own copy of the pack list, made the way the Create World screen makes one, so
 * nothing of the running server is touched from the client thread; the reload runs on the server thread.
 * Packs that need experimental features the world does not have are left out, and packs that bring such
 * features stay on (a world's features cannot change once it exists).
 */
public final class WorldDataPacks {
    private WorldDataPacks() {
    }

    /** The button that opens the screen, returning to {@code back} afterwards. */
    public static Button button(Screen back, IntegratedServer server) {
        Button button = Button.builder(Component.translatable("selectWorld.dataPacks"), b -> open(back, server)).build();
        button.setTooltip(Tooltip.create(Component.translatable("vf-fixes.lanworld.data_packs.tooltip")));
        return button;
    }

    private static void open(Screen back, IntegratedServer server) {
        Minecraft minecraft = Minecraft.getInstance();
        try {
            PackRepository copy = ServerPacksSource.createPackRepository(
                    server.getWorldPath(LevelResource.DATAPACK_DIR), minecraft.directoryValidator());
            copy.reload();
            List<String> current = new ArrayList<>(server.getPackRepository().getSelectedIds());
            copy.setSelected(current);
            minecraft.gui.setScreen(new PackSelectionScreen(copy, chosen -> apply(back, server, chosen, current),
                    server.getWorldPath(LevelResource.DATAPACK_DIR), Component.translatable("dataPack.title")));
        } catch (RuntimeException e) {
            VanillaFinestFixes.LOGGER.warn("Data pack screen could not be opened", e);
        }
    }

    private static void apply(Screen back, IntegratedServer server, PackRepository chosen, List<String> before) {
        FeatureFlagSet enabled = server.getWorldData().enabledFeatures();
        Set<String> ids = new LinkedHashSet<>();
        for (Pack pack : chosen.getSelectedPacks()) {
            if (pack.getRequestedFeatures().isSubsetOf(enabled)) ids.add(pack.getId());
        }
        for (String id : before) {
            Pack pack = chosen.getPack(id);
            if (pack != null && (pack.isRequired() || !pack.getRequestedFeatures().isEmpty())) ids.add(id);
        }
        if (!new ArrayList<>(ids).equals(before)) reload(server, ids);
        Minecraft minecraft = Minecraft.getInstance();
        Screen now = minecraft.gui.screen();
        // Packed Packs can apply without leaving its screen and goes back by itself.
        if (now == null || !now.getClass().getName().startsWith("io.github.fishstiz.packed_packs.")) {
            minecraft.gui.setScreen(back);
        }
    }

    private static void reload(IntegratedServer server, Collection<String> ids) {
        List<String> list = List.copyOf(ids);
        server.execute(() -> {
            server.getPackRepository().reload();
            server.reloadResources(list).exceptionally(e -> {
                VanillaFinestFixes.LOGGER.warn("Data packs could not be reloaded", e);
                return null;
            });
        });
        VanillaFinestFixes.LOGGER.info("World data packs: reloading with {}", list);
    }
}
