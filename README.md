# Clear Skies

A small **client-side** Minecraft **1.7.10 / GTNH** mod that removes the visible border between the
sky and the "ground"/void, so the whole sky is one flat color with no hard horizon line.
Built to run alongside **Angelica** (and works fine without it).

It handles the **vanilla** sky (and every dimension that renders vanilla-style) plus the custom skies
of **Botania**, **GalaxySpace** (including PersonalSpace dimensions that borrow a GalaxySpace sky),
**AmunRa** and **Twilight Forest**.

## What it actually does

Vanilla draws the overworld sky as a few flat planes inside `RenderGlobal.renderSky`:

| Plane | List | Color in vanilla |
|-------|------|------------------|
| Upper sky dome | `glSkyList` (y = +16) | sky color, with GL fog |
| Void plate (only below the horizon) | `glSkyList2` | **pure black** |
| "Ground" plate (below the horizon) | `glSkyList2` | **darkened** sky color (`sky*0.2 + 0.04`) |

The hard line you see, especially at night or high up, is the seam between the brighter upper dome
and that **darkened/black lower plate**. Behind both sits the framebuffer clear color and the terrain
fog, which use the fog color, not the sky color.

Clear Skies makes all of it the **sky color**:

1. **Dome.** Right before the dome's `glCallList`, the renderer has just set `glColor3f(skyColor)`.
   Clear Skies reads that color back (`glGetFloat(GL_CURRENT_COLOR)`) and disables GL fog for the dome,
   so it no longer fades toward the fog color near the horizon.
2. **Ground and void plates.** Right before each lower `glCallList`, the draw color is set to the
   captured sky color.
3. **Background and terrain fog.** At the end of `EntityRenderer.updateFogColor` the clear color is
   set to the sky color, and at the end of `EntityRenderer.setupFog` the GL fog color is too. Distant
   terrain now hazes into the sky color, so no band is left at the horizon even in dimensions whose
   natural fog differs from their sky (Mars, for example).

Step 3 only applies in the dimension whose dome was just captured, so dimensions Clear Skies doesn't
handle keep their own fog. Sun, moon, stars and the sunrise/sunset glow are left untouched.

It computes no colors of its own: the sky color is whatever the game, biome, weather or other mods
set for that frame.

### Dimensions that render vanilla-style

A dimension only needs its own mixin if its `WorldProvider` returns a custom sky renderer
(`getSkyRenderer()`). Witchery's Spirit World, Mirror and Dream World and Thaumcraft's Outer Lands don't,
so the vanilla mixin already covers them.

### Custom skies

Some mods replace the sky with their own `IRenderHandler`, so the vanilla `renderSky` mixin never runs
there. For those, Clear Skies applies the same dome/ground treatment to the mod's own renderer:

| Sky | Renderer | What's changed |
|-----|----------|----------------|
| Botania: Garden of Glass | `SkyblockSkyRenderer` | sky dome (there is no ground disc) |
| GalaxySpace planets, and PersonalSpace dims that borrow one (e.g. the Barnarda C sky) | `galaxyspace.core.render.sky.SkyProviderBase` (`renderSkyList` / `renderSkyList2`) | sky dome + ground disc |
| GalaxySpace: Mars | `galaxyspace...mars.dimension.sky.SkyProviderMars` | Mars draws its own atmosphere and resisted recoloring, so its whole sky is replaced by the Barnarda C sky, which is then unified |
| AmunRa planets and motherships | `SkyProviderDynamic` | sky dome + ground disc |
| Twilight Forest | `TFSkyRenderer` | sky dome + ground disc |
| Galacticraft: Moon, Mars (plain Galacticraft only) | `SkyProviderMoon` / `SkyProviderMars` | sky dome + ground disc. Not active in GTNH, where GalaxySpace replaces these skies with its own. |

Airless space dimensions (Orbit, Asteroids) draw no ground disc, so there's no border to remove and
they're left alone. Other GalaxySpace planets that draw their own atmosphere the way Mars does may still
show a horizon; they haven't been checked one by one.

These are **late** mixins, each gated on its target renderer class being present, so they cost nothing
if the mod isn't installed.

## Requirements

* Minecraft 1.7.10 with Forge
* [GTNHLib](https://github.com/GTNewHorizons/GTNHLib) (used for the in-game config GUI)
* [UniMixins](https://github.com/LegacyModdingMC/UniMixins) (the mixin runtime, already in GTNH)
* **Angelica is optional.** The mod targets vanilla `RenderGlobal`, so it works with or without it.
  It only helps when **no third-party shaderpack** is active: with a shaderpack loaded, the shaderpack
  draws its own sky and this mod's recoloring is bypassed.

Runs in GTNH 2.9.2 with Angelica 2.2.50 and GTNHLib 0.12.13.

## Install

Download `clearskies-<version>.jar` from the
[latest release](https://github.com/Willshaper/Clear-Skies-NH/releases/latest) and drop it into your
`mods` folder alongside GTNHLib and UniMixins. If you build it yourself, the jar is in `build/libs/`
(use the plain jar, **not** the `-dev` or `-sources` one). It's client-side only, so the server
doesn't need it.

## Configuration

In-game: **Mods → Clear Skies → Config**, or edit `config/clearskies.cfg`.

| Option | Default | Effect |
|--------|---------|--------|
| `Enabled` | `true` | The only option. On = every sky Clear Skies handles is unified to one flat color (the sky color) with no horizon border. Off = Clear Skies does nothing. |

Changes apply **live**: Clear Skies re-reads its config as soon as you close the in-game config menu,
and also reads it at startup.

## Building from source

Twilight Forest and AmunRa aren't on the GTNH maven, so the build compiles against the pack's own jars.
Copy them from a GTNH `mods` folder into `libs/` first, named as in `dependencies.gradle`
(`TwilightForest-2.7.33.jar`, `AmunRa-GC-0.8.12.jar`). They're only compile targets and are not
bundled.

```bash
# The GTNH buildscript needs JDK 25 to run Gradle: point JAVA_HOME at a JDK 25.
# The mod itself still compiles to Java 8.
./gradlew build
```

The jar's version comes from the current git tag, so the mod jar is
`build/libs/clearskies-<tag>.jar` (`clearskies-NO-GIT-TAG-SET.jar` without a tag).

## How to verify the fix

1. Launch GTNH with Angelica and **no shaderpack**.
2. Go somewhere the seam is obvious: a mountain top at night works well.
3. With the mod off (`Enabled = false`) you should see the hard sky/ground line. Turning it on (and
   closing the config menu) should make the sky one color immediately.

Each sky hook writes one line to the client log the first time it runs in a dimension, for example
`[Clear Skies] 'Vanilla' sky hook reached (dim 0). enabled=true`. If a sky still shows a horizon and its
line never appears, its injection didn't match the installed mod version:

* The vanilla and Botania injects use `require = 1`, so a mismatch crashes the game as soon as the
  target class loads instead of silently doing nothing.
* The GalaxySpace, AmunRa, Twilight Forest and Galacticraft injects use `require = 0`, so a mismatch
  is skipped quietly. The log line is the way to tell.

For more detail, set `usesMixinDebug = true` in `gradle.properties`, rebuild, and check the log.
