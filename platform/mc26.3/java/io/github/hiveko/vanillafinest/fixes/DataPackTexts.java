package io.github.hiveko.vanillafinest.fixes;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.contents.PlainTextContents;

/**
 * Plain texts from data packs (advancement titles and descriptions, chat, action bar and title messages)
 * made translatable. Data packs often write plain English ({@code "text": "Angry Bee"}) instead of a
 * translation key, so no resource pack can reach it. Each plain part of such a text is looked up under
 * {@code vanilla-finest-fixes.dp.<the exact English text>}; when the current language has that key, the part
 * becomes a translatable text with the English as its fallback, keeping its colour and formatting. Without a
 * translation (English, or a text nobody translated) nothing changes.
 */
public final class DataPackTexts {
    public static final String PREFIX = "vanilla-finest-fixes.dp.";

    /** Results by text; a text that needs no change maps to {@link #UNCHANGED} (a value must not hold its own key). */
    private static final Map<Component, Object> CACHE = new WeakHashMap<>();
    private static final Object UNCHANGED = new Object();
    private static Language cachedFor;

    private DataPackTexts() {}

    /** The text with every plain part that has a translation replaced; the same object when none has. */
    public static Component translate(Component text) {
        if (text == null) return null;
        Language language = Language.getInstance();
        synchronized (CACHE) {
            if (language != cachedFor) {
                CACHE.clear();
                cachedFor = language;
            }
            Object known = CACHE.get(text);
            if (known == UNCHANGED) return text;
            if (known != null) return (Component) known;
            Component done;
            try {
                done = walk(text, language);
            } catch (RuntimeException e) {
                done = text;
            }
            CACHE.put(text, done == text ? UNCHANGED : done);
            return done;
        }
    }

    private static Component walk(Component text, Language language) {
        boolean changed = false;
        ComponentContents contents = text.getContents();
        MutableComponent head = null;
        if (contents instanceof PlainTextContents plain) {
            String own = plain.text();
            if (!own.isEmpty() && language.has(PREFIX + own)) {
                head = Component.translatableWithFallback(PREFIX + own, own);
                changed = true;
            }
        }
        List<Component> siblings = text.getSiblings();
        List<Component> newSiblings = new ArrayList<>(siblings.size());
        for (Component sibling : siblings) {
            Component n = walk(sibling, language);
            if (n != sibling) changed = true;
            newSiblings.add(n);
        }
        if (!changed) return text;
        MutableComponent out = head != null ? head : MutableComponent.create(contents);
        out.setStyle(text.getStyle());
        for (Component n : newSiblings) out.append(n);
        return out;
    }
}
