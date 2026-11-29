package io.github.hiveko.vanillafinest.fixes;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.locale.Language;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.InputStreamReader;
import java.io.Reader;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * Shader menu texts from resource packs. A shader pack's settings menu is translated by the
 * {@code shaders/lang/<language>.lang} files inside the pack; a pack without a file for the game's
 * language (Complementary only has English) shows English. This gives Iris the missing texts from
 * resource packs instead, so the shader pack itself is never opened, copied or changed:
 * <ul>
 * <li>{@code assets/vanilla-finest-fixes/shader_lang/index.json}:
 * {@code {"packs": [{"name": "<regular expression for the shader pack's file or folder name>",
 * "texts": "<folder>"}]}}; the first entry whose expression is found in the name is used.</li>
 * <li>{@code assets/vanilla-finest-fixes/shader_lang/<folder>/<language>.lang}: the same format as the
 * shader's own files ({@code hu_hu.lang}).</li>
 * </ul>
 * A text the shader pack has itself for that language always wins; the resource pack only fills what is
 * missing. See {@link io.github.hiveko.vanillafinest.fixes.mixin.iris.ShaderMenuTextsMixin}.
 */
public final class ShaderMenuTexts {
    private static final Logger LOGGER = LoggerFactory.getLogger("Vanilla Finest Fixes");
    private static final String NAMESPACE = "vanilla-finest-fixes";
    /** Returned when there is nothing to add: the caller keeps what Iris found. */
    public static final Map<String, String> NONE = Map.of();

    private record Entry(Pattern name, String texts) {
    }

    private static MethodHandle currentPackName;
    private static boolean packNameFailed;
    private static String loggedFor;

    private ShaderMenuTexts() {
    }

    /** The name of the shader pack in use ("ComplementaryUnbound_r5.10.zip"), or null. */
    public static String currentPack() {
        if (packNameFailed) return null;
        try {
            if (currentPackName == null) {
                Class<?> iris = Class.forName("net.irisshaders.iris.Iris");
                currentPackName = MethodHandles.publicLookup()
                        .findStatic(iris, "getCurrentPackName", MethodType.methodType(String.class));
            }
            return (String) currentPackName.invoke();
        } catch (Throwable t) {
            packNameFailed = true;
            LOGGER.warn("Shader menu texts: could not ask Iris for the shader pack's name: {}", t.toString());
            return null;
        }
    }

    /**
     * The texts for {@code language} of the shader pack {@code pack}: the resource packs' texts with the
     * shader pack's own ({@code own}, may be null) on top, or {@link #NONE} when the resource packs have
     * nothing for this pack and language.
     */
    public static Map<String, String> merge(String pack, String language, Map<String, String> own) {
        if (pack == null || language == null) return NONE;
        Map<String, String> extra;
        try {
            extra = read(pack, language.toLowerCase(Locale.ROOT));
        } catch (RuntimeException e) {
            LOGGER.warn("Shader menu texts: could not read the texts for {}: {}", pack, e.toString());
            return NONE;
        }
        if (extra.isEmpty()) return NONE;
        int added = extra.size();
        if (own != null && !own.isEmpty()) {
            extra.putAll(own);
            added = extra.size() - own.size();
        }
        String key = pack + '|' + language;
        if (!key.equals(loggedFor)) {
            loggedFor = key;
            LOGGER.info("Shader menu texts: {} texts for {} ({}) come from resource packs", added, pack, language);
        }
        return extra;
    }

    private static Map<String, String> read(String pack, String language) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null) return new HashMap<>();
        ResourceManager resources = minecraft.getResourceManager();
        String folder = folderFor(resources, pack);
        if (folder == null || !Identifier.isValidPath("shader_lang/" + folder + "/" + language + ".lang")) return new HashMap<>();
        Identifier id = Identifier.fromNamespaceAndPath(NAMESPACE, "shader_lang/" + folder + "/" + language + ".lang");
        Map<String, String> texts = new HashMap<>();
        // lowest pack first, so a pack higher in the list wins, as with every other text
        for (Resource resource : resources.getResourceStack(id)) {
            Properties properties = new Properties();
            try (Reader reader = new InputStreamReader(resource.open(), StandardCharsets.UTF_8)) {
                properties.load(reader); // the way Iris reads the shader pack's own files
            } catch (Exception e) {
                LOGGER.warn("Shader menu texts: could not read {} from {}: {}", id, resource.sourcePackId(), e.toString());
                continue;
            }
            properties.forEach((key, value) -> texts.put(key.toString(), value.toString()));
        }
        return texts;
    }

    /** The folder of the first index entry that fits the pack's name; packs higher in the list are asked first. */
    private static String folderFor(ResourceManager resources, String pack) {
        Identifier index = Identifier.fromNamespaceAndPath(NAMESPACE, "shader_lang/index.json");
        List<Resource> stack = new ArrayList<>(resources.getResourceStack(index));
        for (int i = stack.size() - 1; i >= 0; i--) {
            for (Entry entry : entries(index, stack.get(i))) {
                if (entry.name().matcher(pack).find()) return entry.texts();
            }
        }
        return null;
    }

    private static List<Entry> entries(Identifier id, Resource resource) {
        List<Entry> entries = new ArrayList<>();
        try (Reader reader = new InputStreamReader(resource.open(), StandardCharsets.UTF_8)) {
            JsonElement root = JsonParser.parseReader(reader);
            JsonArray packs = root.isJsonObject() ? root.getAsJsonObject().getAsJsonArray("packs") : null;
            if (packs == null) return entries;
            for (JsonElement element : packs) {
                if (!element.isJsonObject()) continue;
                JsonObject object = element.getAsJsonObject();
                if (!object.has("name") || !object.has("texts")) continue;
                try {
                    entries.add(new Entry(Pattern.compile(object.get("name").getAsString()), object.get("texts").getAsString()));
                } catch (PatternSyntaxException | UnsupportedOperationException | IllegalStateException e) {
                    LOGGER.warn("Shader menu texts: bad entry in {} of {}: {}", id, resource.sourcePackId(), e.toString());
                }
            }
        } catch (Exception e) {
            LOGGER.warn("Shader menu texts: could not read {} from {}: {}", id, resource.sourcePackId(), e.toString());
        }
        return entries;
    }

    /** Changes whenever the game's texts are loaded again (a resource pack or the language changed). */
    public static Object generation() {
        return Language.getInstance();
    }
}
