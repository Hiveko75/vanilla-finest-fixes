package io.github.hiveko.vanillafinest.fixes.skinshuffle;

import java.util.List;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.network.chat.contents.TranslatableContents;

/**
 * Puts Skin Shuffle's button on the title screen (with the player preview that stands on it) on the same
 * line as the title screen's bottom row of buttons.
 *
 * <p>Skin Shuffle places its button where the game's own bottom row (Options, Quit Game) normally is. In
 * the packs that row sits lower, because a row of icon buttons was added above it, so the button ended up
 * between the two rows. Here the button takes the height of the Quit Game button, wherever that is. Up to
 * Skin Shuffle 2.14 the preview follows by itself, because the button draws it; from 2.15 the preview is a
 * widget of its own, and it is moved by the same amount as the button.
 */
public final class TitleRow {
    private static final String SKIN_SHUFFLE_BUTTON = "dev.imb11.skinshuffle.client.gui.widgets.OpenCarouselButton";
    private static final String SKIN_SHUFFLE_PREVIEW = "dev.imb11.skinshuffle.client.gui.widgets.SkinPreviewWidget";

    private TitleRow() {}

    /** Called each frame of the title screen with its widgets; does nothing once the heights match. */
    public static void align(List<? extends GuiEventListener> widgets) {
        AbstractWidget quit = null;
        AbstractWidget skins = null;
        AbstractWidget preview = null;
        for (GuiEventListener listener : widgets) {
            if (!(listener instanceof AbstractWidget widget)) continue;
            String name = widget.getClass().getName();
            if (name.equals(SKIN_SHUFFLE_BUTTON)) {
                skins = widget;
            } else if (name.equals(SKIN_SHUFFLE_PREVIEW)) {
                preview = widget;
            } else if (widget.getMessage() != null
                    && widget.getMessage().getContents() instanceof TranslatableContents text
                    && "menu.quit".equals(text.getKey())) {
                quit = widget;
            }
        }
        if (quit != null && skins != null && skins.getY() != quit.getY()) {
            int shift = quit.getY() - skins.getY();
            skins.setY(quit.getY());
            if (preview != null) preview.setY(preview.getY() + shift);
        }
    }
}
