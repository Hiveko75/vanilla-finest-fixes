package io.github.hiveko.vanillafinest.fixes.voxy;

import io.github.hiveko.vanillafinest.fixes.FixesSettings;
import io.github.hiveko.vanillafinest.fixes.VanillaFinestFixes;

/**
 * Lets Voxy's distant terrain fade into the sky where the normal fog hides it completely (26.3, Voxy 0.2.20,
 * no shader pack).
 *
 * <p>Voxy lays its distant terrain over the picture in one last step (shader
 * {@code voxy:post/blit_texture_depth_cutout.frag}) and mixes it towards the fog colour there. In thick fog (rain,
 * a sandstorm, a foggy biome) the far terrain ends up in the flat fog colour and stands as flat shapes against the
 * sky, which is lighter or darker than the fog colour. With this change the last tenth of that fog also makes the
 * terrain transparent, so the sky that is already in the picture shows instead; fully faded pixels are left out,
 * so they do not hide clouds drawn later. Voxy never lets its fog get thicker than it is at about 550 blocks (or
 * the render distance times 1.73), so in normal weather with fog ending far away nothing changes.
 *
 * <p>Setting in config/vanilla-finest-fixes.properties: {@code voxyThickFogFade} ({@code on}, the default, or
 * {@code off}); read when Voxy builds its renderer.
 */
public final class ThickFogFade {
    private static final String SHADER = "voxy:post/blit_texture_depth_cutout.frag";
    private static final String FOG_LINE = "colour.rgb = mix(colour.rgb, fogColour.rgb, fogLerp*fogColour.a);";
    private static final String ADDED = "\n"
            + "        // Vanilla Finest Fixes: the last tenth of the fog fades into the sky behind\n"
            + "        colour.a *= 1.0 - smoothstep(0.9, 1.0, fogLerp*fogColour.a);\n"
            + "        if (colour.a <= 0.0) { discard; }";

    private static boolean reported;

    private ThickFogFade() {
    }

    /** Called with every shader source Voxy loads; returns it unchanged unless it is the last step's shader. */
    public static String patch(String id, String source) {
        if (!SHADER.equals(id) || source == null) {
            return source;
        }
        String value = FixesSettings.get("voxyThickFogFade", "on").trim().toLowerCase(java.util.Locale.ROOT);
        if ("off".equals(value) || "false".equals(value)) {
            report("Voxy thick fog fade: off (voxyThickFogFade)");
            return source;
        }
        int at = source.indexOf(FOG_LINE);
        if (at < 0 || source.indexOf(FOG_LINE, at + 1) >= 0) {
            report("Voxy thick fog fade: Voxy's fog line was not found in " + SHADER + ", nothing changed");
            return source;
        }
        report("Voxy thick fog fade: on (distant terrain fades into the sky where the fog hides it)");
        int end = at + FOG_LINE.length();
        return source.substring(0, end) + ADDED + source.substring(end);
    }

    private static void report(String text) {
        if (!reported) {
            reported = true;
            VanillaFinestFixes.LOGGER.info(text);
        }
    }
}
