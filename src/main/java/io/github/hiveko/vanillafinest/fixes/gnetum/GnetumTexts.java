package io.github.hiveko.vanillafinest.fixes.gnetum;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;

/**
 * Gnetum module: Gnetum 4.6.5 builds its page in Sodium's Video Settings once, when the game has loaded, and
 * turns its HUD element names (and their tooltips) into plain text then. A language chosen later, like the
 * one the setup screen adds on a first start, or a resource pack added later, never reached them until a
 * restart. {@code mixin.gnetum.GnetumSodiumPageMixin} gives Sodium texts that are looked up each time they are
 * drawn instead, made here. Gnetum's own keys are used: {@code gnetum.config.element.<id>} (":" as "."), and
 * {@code gnetum.config.element.<id>.tooltip}.
 */
public final class GnetumTexts {
    private GnetumTexts() {}

    /**
     * The element's name in the current language, for its button: without the mod's name (that is in the
     * tooltip, {@link #tooltipName}); Gnetum's English name made from the id if there is none.
     */
    public static Component name(String id) {
        if (id.equals("_unknown_")) return Component.translatable("gnetum.config.unknown_element");
        if (id.equals("_unknown_listeners_")) return Component.translatable("gnetum.config.unknown_listeners");
        return Component.translatableWithFallback("gnetum.config.element." + id.replace(':', '.'), englishName(id));
    }

    /** The name at the top of the element's tooltip: "[Atmospherics] Biome Debug Overlay" for a mod's element. */
    public static String tooltipName(String id) {
        String name = name(id).getString();
        int colon = id.indexOf(':');
        return colon < 0 ? name : "[" + modName(id.substring(0, colon)) + "] " + name;
    }

    private static String modName(String namespace) {
        return FabricLoader.getInstance().getModContainer(namespace).map(c -> c.getMetadata().getName()).orElse(namespace);
    }

    /** The element's tooltip in the current language, or null. */
    public static String tooltip(String id) {
        return Language.getInstance().getOrDefault("gnetum.config.element." + id.replace(':', '.') + ".tooltip", null);
    }

    /** A page name or value text of ours ({@code vanilla-finest-fixes.gnetum.<name>}), or Gnetum's English. */
    public static Component text(String name, String english, Object... args) {
        return Component.translatableWithFallback("vanilla-finest-fixes.gnetum." + name, english, args);
    }

    /**
     * Gnetum's name for an element without a translation (its {@code Beautifier}): "misc_overlays" →
     * "Misc Overlays" (words of up to two letters and "and" stay as they are), "simple_music_control:info_overlay"
     * → "Info Overlay" (Gnetum adds "[Simple Music Control] "; here the mod's name is only in the tooltip).
     */
    static String englishName(String id) {
        int colon = id.indexOf(':');
        if (colon < 0) {
            StringBuilder out = new StringBuilder();
            for (String word : id.split("_")) {
                if (!out.isEmpty()) out.append(' ');
                out.append(word.length() <= 2 || word.equals("and") ? word
                        : Character.toUpperCase(word.charAt(0)) + word.substring(1));
            }
            return out.toString();
        }
        String path = id.substring(colon + 1);
        if (!path.isEmpty()) path = Character.toUpperCase(path.charAt(0)) + path.substring(1);
        for (int i = path.indexOf('_'); i >= 0 && i + 1 < path.length(); i = path.indexOf('_')) {
            path = path.substring(0, i) + " " + Character.toUpperCase(path.charAt(i + 1)) + path.substring(i + 2);
        }
        return path;
    }
}
