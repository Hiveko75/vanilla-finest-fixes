# Changelog

## 1.0.1 (not released yet)

- **Data pack texts translatable (26.3):** advancement titles and descriptions, and chat, action bar and title
  messages that a data pack writes as plain English can be translated by a resource pack: each plain part is
  looked up under `vanilla-finest-fixes.dp.<the English text>` and keeps its colour; without a translation the
  English stays. Hungarian Translations uses it for All Mob Heads (about 830 head names, collections and drop
  chances), the info tabs of Mini Blocks, Almost Double Shulker Shells, Players Drop Heads and Wandering Trader
  Microblocks, and Microblocks' "Interact again to see custom trades".
- **Axiom's chat messages are translatable (26.3):** the tips shown on joining a world ("Tip: Access the
  Axiom config by running /axiomconfig" and the two key tips), the server permission and restriction
  notices, and the blueprint, schematic and entity paste messages (33 texts). Axiom writes them into its
  code; the hard-coded texts module now looks them up as `vanilla-finest-fixes.axiom.*`.

## 1.0.0

First version. The fix modules of Vanilla Finest Helper (never published) moved here; the helper keeps
the folder features. Mod id `vanilla-finest-fixes`, one jar per Minecraft version (1.21.1, 1.21.11,
26.1.2, 26.2, 26.3). It provides `better-clouds-toggle`, `iris-glint-fix`, `voxy-disabler-on-vulkan` and
`particle-transparency-fix` (as far as that version contains them), so Fabric refuses to load it
together with those old mods. Each module only runs when its mod is installed in a version it was made
for; the log lists the active modules at start-up ("... module active") and says why a module is off
when its mod has another version.

- **Iris (all versions):** Improved Transparency (Fabulous graphics on 1.21.1) is turned back on when
  shaders are disabled, if Iris turned it off for them. **26.3:** the enchantment glint crash of Iris
  1.11.7 ("Close the existing render pass") is fixed, and resource packs can translate Iris's own texts
  again (Iris 1.11.7 copied its language file over them once per mod, so its Hungarian "Be-" / "Ki-"
  always won).
- **Shader menu texts from resource packs** (26.3, Iris 1.11): a resource pack can translate the settings
  menu of a shader pack that has no file for the game's language (Complementary), without touching the
  shader pack: `assets/vanilla-finest-fixes/shader_lang/index.json` and `<folder>/<language>.lang`. The
  shader pack's own texts win where it has them.
- **Better Clouds (all versions):** toggle key (F9 in the packs), the "Mellow (auto)" preset is chosen
  automatically while a Mellow shader pack is on, and clouds are hidden behind Voxy's distant terrain
  (26.2: Better Clouds 1.14 compared its clouds with Voxy's depth on the wrong scale, and with a placeholder
  projection instead of Voxy's, while a shader pack was on). 26.2: Better Clouds 1.14 no longer adds another "Default" preset on every start, and the
  selected preset (such as "Mellow (auto)") stays selected when it re-sorts its presets.
- **Flashback 0.43 (26.3, 26.2):** the replay button sits in the title screen's row of icon buttons, the same size,
  and the row is centred again (from Flashback Settings 1.6.0, MIT, Ayden100). Off when Flashback Settings is
  installed, which does it with its own setting.
- **Elytra Contrails (all versions):** trails are only sampled for players and entities that have them
  switched on, and only players are looped over.
- **Touch'n Motion 1.0.5 (all versions):** a seated player's head follows where the player faces, with
  every third-person camera mod.
- **Atmospherics 2.6.8 (26.3):** AirHaze particles get Improved Transparency pipelines, so they no
  longer crash the game with Improved Transparency on.
- **ImageIO (all versions):** ImageIO's disk cache is off, so mods reading images through ImageIO no
  longer write a temp file per image.
- **Hard-coded texts (26.3):** texts that Screenshot Gallery 2.1, Better Advancements 0.6 (its settings
  screen), Head Tracker 0.5 (the compass letters), Cloth Config ("Value:", "Search..."), macOS Input Fixes 1.16 (its Mouse Settings options), MiniHUD 0.41 (the packs' date
  format "Day {DAY_1}"), Better Happy Ghast Controls 1.0.6 (its whole settings screen), Debugify (the 90 bug
  titles on its settings screen), SpectreLib 0.23 (Cherished Worlds' option values), Key Overlay, Mouse Tweaks 2.31, Network
  Protocol Disconnect 2.0.0, Toggle Nametags 2.7.9 (settings screen and chat messages) and EMF Compat Core 2.4.0 (its
  settings screen with the addons' options) write into their code or settings become translatable through `vanilla-finest-fixes.*` keys, so resource packs can translate them;
  Better Advancements' settings get readable English names instead of ids.
- **Enchanted's Sodium Options (26.3 1.4.1, 26.2 1.3.1, 26.1.2 1.3.2, 1.21.11 1.1.8):** its option tooltips are drawn as normal Minecraft tooltips, wrapped to at most half the screen (Enhanced
  Tooltips' limit), so longer texts no longer leave single words on their own lines.
- **Extreme Sound Muffler 4.06 (26.3):** the Blocks list shows block names in the game's language (ESM saved
  them in the language of its first start, usually English).
  The sound lists show readable names in the game's language, with the sound id in the tooltip: the sound's
  subtitle ("Enderman screams"), with the part that tells it apart when several sounds share one ("Footsteps –
  Grass"), built names for music, music discs and Nether ambience, and our own names for the sounds without a
  subtitle (also AmbientSounds' birds, crickets, wind…). Other sounds keep their id. (ESM writes the ids
  the other way round, "block.piston.contract:minecraft"; both orders are read. Fabric shows ESM's version "4.06"
  as "4.6"; the version check now ignores leading zeros, so the module really runs.)
  It now runs with any Extreme Sound Muffler version: it only renames a list row after the row is made, sits in
  the optional mixin list and leaves the rows alone when ESM's row class is missing or changed. The baby chicken's
  hurt sound gets its subtitle ("Chick hurts"): vanilla's sound asks for `subtitles.entity.baby_chicken.hurt`,
  but the game only has a text for `…hurts`, so the subtitle and the muffler showed the key.
- **Immersive Storms 1.8.0 (26.3):** sandstorm grains are much smaller (dust size 2.2 instead of the
  largest, 4): a fresh grain is about one block pixel across.
- **Weather (26.3, 26.2, 26.1.2, 1.21.11):** Weather Effect Radius goes up to 15 (Minecraft: 10), also on
  Sodium's video settings page.
- **Head Browser 2.6.x (26.2, 26.1.2, 1.21.11):** only in creative while in a world: taking heads (Head
  Browser also allowed it in survival singleplayer), the browse key and the pause-screen button.
- **Gnetum 4.6.5 (all versions):** its page in Video Settings follows the current language: the HUD
  element names and their tooltips no longer stay in the language the game started with, and the page
  names "General" / "Elements" and the "3 passes" value become translatable. Mods' elements show their
  name without "[Mod]" on the button; the mod's name is at the top of the tooltip. Mods' elements can have
  tooltips too (`gnetum.config.element.<mod>.<element>.tooltip`).
- **Voxy (26.2, 26.3):** the game stays on Vulkan with Voxy installed and Voxy is switched off for that
  session. Shader packs' distant-terrain shaders compile again when the pack uses a value Iris does not
  provide on this Minecraft version (Complementary r5.10 in the End on 26.3: `inIceCaves`); such values
  are set to 0, the pack's own default, and shaders that already compile are not changed.
- **Flashback 0.50.0** (26.3): checked and accepted by the Flashback module (replay button in the icon row).
- **Axiom 6.1 and Flashback (26.3):** their editors are all English while the Hungarian Axiom Editor / Flashback
  Editor add-on is off. Both take some editor texts from the same keys as their other screens (Axiom: View
  options, world properties, key bindings of the Alt menu and settings; Flashback: movement, export and advanced
  options of its settings and the replay list), which are Hungarian there; while the editor is open those come
  in English. Outside the editor, in English, or with the add-on on, nothing changes.
