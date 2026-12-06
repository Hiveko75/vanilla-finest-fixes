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
 * between the two rows. Here the button takes the height of the Quit Game button, wherever that is; the
 * preview follows, because Skin Shuffle draws it relative to the button.
 */
public final class TitleRow {
    private static final String SKIN_SHUFFLE_BUTTON = "dev.imb11.skinshuffle.client.gui.widgets.OpenCarouselButton";

    private TitleRow() {}

    /** Called each frame of the title screen with its widgets; does nothing once the heights match. */
    public static void align(List<? extends GuiEventListener> widgets) {
        AbstractWidget quit = null;
        AbstractWidget skins = null;
        for (GuiEventListener listener : widgets) {
            if (!(listener instanceof AbstractWidget widget)) continue;
            if (widget.getClass().getName().equals(SKIN_SHUFFLE_BUTTON)) {
                skins = widget;
            } else if (widget.getMessage() != null
                    && widget.getMessage().getContents() instanceof TranslatableContents text
                    && "menu.quit".equals(text.getKey())) {
                quit = widget;
            }
        }
        if (quit != null && skins != null && skins.getY() != quit.getY()) {
            skins.setY(quit.getY());
        }
    }
}
