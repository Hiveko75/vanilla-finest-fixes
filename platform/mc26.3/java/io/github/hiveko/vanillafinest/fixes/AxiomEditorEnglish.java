package io.github.hiveko.vanillafinest.fixes;

import net.minecraft.locale.Language;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStream;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Axiom module: Axiom's editor in English unless the Hungarian Axiom Editor add-on is switched on.
 *
 * <p>Axiom takes some texts of its editor from the same keys as its Alt menu and settings (the View options,
 * world properties, key bindings…). Hungarian Translations has those keys in Hungarian for the Alt menu, so with
 * the editor add-on off the editor came out half Hungarian. While the editor is open ({@code EditorUI.isActive()})
 * and the add-on is off, every {@code axiom.*} text is Axiom's English; outside the editor nothing changes.
 * Nothing happens in English, or when the add-on is on (its own {@code axiom.editorui.mainmenu.file} differs from
 * the English one). See {@link io.github.hiveko.vanillafinest.fixes.mixin.axiom.AxiomEditorLanguageMixin}.
 */
public final class AxiomEditorEnglish {
    private static final Logger LOGGER = LoggerFactory.getLogger("Vanilla Finest Fixes");
    /** A text only the editor add-on translates. */
    private static final String ADDON_MARKER = "axiom.editorui.mainmenu.file";
    /** Axiom's English texts while they are needed (another language, add-on off), else null. */
    private static volatile Map<String, String> english;
    private static MethodHandle isActive;
    private static boolean lookedUp;

    private AxiomEditorEnglish() {
    }

    /** Called with the finished texts of a newly loaded language. */
    public static void onLoad(ResourceManager resourceManager, List<String> languages, Map<String, String> translations) {
        english = null;
        if (languages.size() < 2) return; // English only
        Map<String, String> en = new HashMap<>();
        Identifier id = Identifier.fromNamespaceAndPath("axiom", "lang/en_us.json");
        try {
            for (Resource resource : resourceManager.getResourceStack(id)) {
                try (InputStream in = resource.open()) {
                    Language.loadFromJson(in, en::put);
                } catch (Exception e) {
                    LOGGER.warn("Could not read {} from {}: {}", id, resource.sourcePackId(), e.toString());
                }
            }
        } catch (RuntimeException e) {
            return;
        }
        String markerEn = en.get(ADDON_MARKER);
        if (en.isEmpty() || markerEn == null) return;
        if (!markerEn.equals(translations.get(ADDON_MARKER))) {
            LOGGER.info("Axiom editor: Hungarian add-on is on, the editor follows the game's language");
            return;
        }
        english = Map.copyOf(en);
        LOGGER.info("Axiom editor: shown in English (the editor add-on is off)");
    }

    /** Axiom's English text for this key while the editor is open, or null. */
    public static String english(String key) {
        Map<String, String> en = english;
        if (en == null || !key.startsWith("axiom.") || !editorOpen()) return null;
        return en.get(key);
    }

    private static boolean editorOpen() {
        if (!lookedUp) {
            lookedUp = true;
            try {
                Class<?> ui = Class.forName("com.moulberry.axiom.editor.EditorUI");
                isActive = MethodHandles.publicLookup().findStatic(ui, "isActive", MethodType.methodType(boolean.class));
            } catch (ReflectiveOperationException | LinkageError e) {
                LOGGER.warn("Axiom editor: EditorUI.isActive not found, the editor keeps the game's language");
            }
        }
        if (isActive == null) return false;
        try {
            return (boolean) isActive.invokeExact();
        } catch (Throwable t) {
            return false;
        }
    }
}
