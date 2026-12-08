package io.github.hiveko.vanillafinest.fixes.iris;

/**
 * Picture-in-picture depth (26.2, Iris 1.11.2): while a shader pack is in use, Iris 1.11.2 turns Minecraft's
 * reversed depth back to the classic one everywhere: depth tests, depth clears and projection matrices,
 * also for the menus. For the small pictures the game draws into the menus (Skin Shuffle's player on the
 * title screen, the player in the inventory and other entity previews) that left the model inside out:
 * the faces furthest away were drawn over the near ones, so the player showed the back of the head and the
 * inside of its back. Iris 1.11.4 and newer only switch while the world is drawn. This class marks the
 * time such a picture is drawn, and Iris is told that no pack is in use during it, as newer Iris does.
 */
public final class PipDepth {
    private static int depth;

    private PipDepth() {}

    public static void begin() {
        depth++;
    }

    public static void end() {
        if (depth > 0) depth--;
    }

    public static boolean active() {
        return depth > 0;
    }
}
