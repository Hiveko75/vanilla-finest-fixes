# Changelog

## Unreleased

- **cbbg module (26.3, cbbg 1.5 with Salt's Anti Aliasing):** FXAA, SMAA and sharpening keep cbbg's float
  colour. Their internal targets were 8-bit, so with FXAA on the picture lost its extra colour depth before
  cbbg's dither and the banding in dark places came back. They now take the main target's format when cbbg has
  made it a float format. Not yet tested in game.

- **Skin Shuffle module also in the 26.2, 26.1.2 and 1.21.11 jars** (Skin Shuffle 2.13, 2.11 and 2.10): the
  preview's head follows the mouse with an animated player model and does not shiver, the title screen button
  is level with the bottom row, the player stands closer to the button, and the first nine skins get the
  quick-change keys 1 to 9. Same code as on 26.3; not yet tested in game on these versions.

- **Voxy resize refresh (26.3):** the other size now stays until Voxy has drawn 3 frames with it
  (`voxyResizeRefreshFrames`), not only for one tick. When a frame took longer than a tick, the game ran two
  ticks in a row and the refresh reported both sizes before a frame was drawn, so nothing was resized although
  the log said "done". The "done" line now says how many frames Voxy drew at the other size. Found by reading
  the code after a report that the refresh did not help when the shader was switched on in a running world;
  whether this was the cause there is not known, and it is not tested in game.

- **Skyboxify module (26.3, Skyboxify 3.4):** with a shader pack on, the sky layers of Skyboxify (for example
  Esperial End Sky) are now drawn by the shader pack's sky program. Before, Skyboxify fetched its pipeline
  before Iris takes over the shaders for the frame, so the layers were drawn with Skyboxify's own shader into
  the shader pack's colour buffer. With Mellow the Esperial End sky came out about three times as bright as
  without a shader, and the pack's Skybox Brightness setting had no effect on it. Not yet tested in game.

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
  1.11.7 ("Close the existing render pass") is fixed.
- **Better Clouds (all versions):** toggle key (F9 in the packs), the "Mellow (auto)" preset is chosen
  automatically while a Mellow shader pack is on (also when the game starts with one already on), and clouds are hidden behind Voxy's distant terrain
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
- **Enchanted's Sodium Options (26.3 1.4.1 and 1.4.2, 26.2 1.3.1, 26.1.2 1.3.2, 1.21.11 1.1.8):** its option tooltips are drawn as normal Minecraft tooltips, wrapped to at most half the screen (Enhanced
  Tooltips' limit), so longer texts no longer leave single words on their own lines.
- **Baby chicken subtitle:** the baby chicken's hurt sound gets its subtitle ("Chick hurts"): vanilla's sound
  asks for `subtitles.entity.baby_chicken.hurt`, but the game only has a text for `…hurts`, so the subtitle
  showed the key.
- **Immersive Storms 1.8.0 (26.3):** sandstorm grains are much smaller (dust size 2.2 instead of the
  largest, 4): a fresh grain is about one block pixel across.
- **Cull Leaves 4.1.2 (26.3, 26.2, 26.1.2):** the check that skips leaf blocks covered on all six sides
  (switched on by Better Leaves and Mizuno's leaves) creates no temporary objects. Cull Leaves made seven
  per leaf block in every chunk rebuild. The same leaves are hidden; the face test now gets the neighbour's
  own position instead of the leaf's.
- **Skin Shuffle 2.14 (26.3):** with Entity Model Features and a resource pack that animates the player
  model, the head of the player in Skin Shuffle's preview follows the mouse again.
- **Skin Shuffle 2.14 (26.3):** the preview no longer shivers. On the title screen its button is level with the
  bottom row of buttons, and the preview player stands closer to the button (title screen and pause menu).
- **Skin Shuffle quick-change keys (26.3):** the first nine skins answer the keys "Preset Keybind 1" to
  "Preset Keybind 9" in the order they stand on Skin Shuffle's screen; skins after the ninth have no key.
  Skin Shuffle gave new skins no key, so the keys did nothing until each skin was set up by hand. The
  numbers follow the list when skins are added, deleted or moved. On a skin's edit screen the key button
  shows the key itself, greyed out, with a tooltip that says where the number comes from ("Quick Changer
  Keybind: Ctrl + 2"; with Multi Key Bindings its modifiers come first, short). Skin Shuffle itself always
  showed "Keybind ID: None" there.
- **Weather (26.3, 26.2, 26.1.2, 1.21.11):** Weather Effect Radius goes up to 15 (Minecraft: 10), also on
  Sodium's video settings page.
- **Head Browser 2.6.x (26.2, 26.1.2, 1.21.11):** only in creative while in a world: taking heads (Head
  Browser also allowed it in survival singleplayer), the browse key and the pause-screen button.
- **Voxy (26.2, 26.3):** the game stays on Vulkan with Voxy installed and Voxy is switched off for that
  session. Shader packs' distant-terrain shaders compile again when the pack uses a value Iris does not
  provide on this Minecraft version (Complementary r5.10 in the End on 26.3: `inIceCaves`); such values
  are set to 0, the pack's own default, and shaders that already compile are not changed.
- **Voxy resize refresh (26.3, Voxy 0.2.20):** with a shader pack on, Voxy's distant terrain is slow after a world
  is opened or the shader is reloaded, and stays slow until the window is resized (on the test system Voxy's opaque
  pass took about 2.3 ms of GPU time instead of about 0.6 ms for the same terrain; the cause is not known). After a
  new Voxy renderer has drawn its first 30 frames, the game is now taken through a resize once: its framebuffer is
  reported one pixel row lower for one tick, then at the real size again. The window itself is not touched, and
  the GUI (scale, open screen, mouse position) is left out of it. `voxyResizeRefresh` in
  `config/vanilla-finest-fixes.properties` chooses how: `buffers` (default), `window` (fullscreen is really toggled
  twice) or `off`; `voxyResizeRefreshDelayFrames`, `voxyResizeRefreshTicks` and `voxyResizeRefreshPixels` change
  the numbers.
- **Window resize refresh (26.3):** 40 ticks after a world is on screen, while the game is in a plain window, the
  real window is made one pixel row lower and stays that way; the next world load takes the row back. On the test
  system a world loaded in a window ran at 61 to 66 fps after F11 where a fullscreen start reaches 88, until the
  window was resized after the world load. Tested: one row is enough, but fullscreen has to be entered from the
  changed size. `windowResizeRefresh` (`on`, `off`), `windowResizeRefreshDelayTicks`, `windowResizeRefreshPixels`.
- **Flashback 0.50.0** (26.3): checked and accepted by the Flashback module (replay button in the icon row).

The translation modules that earlier test builds had (hard-coded texts, data pack texts, shader menu
texts and the Iris language fix, Extreme Sound Muffler's lists, the Axiom and Flashback editor language, Gnetum's
page) are now in [Vanilla Finest Translations](https://github.com/Hiveko75/vanilla-finest-translations).
