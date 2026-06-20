# Clear Skies

A small **client-side** Minecraft **1.7.10 / GTNH** mod that removes the visible border between the
sky and the "ground"/void, so the sky reads as one continuous color with no hard horizon line.
Built to run alongside **Angelica** (and works fine without it).

Works with the **vanilla** sky and, as of 1.1.0, with the custom skies from **Botania** (Garden of
Glass) and **Galacticraft** (Moon, Mars).

![what it fixes](docs/before-after.png)

## What it actually does

Vanilla draws the overworld sky as a few flat planes inside `RenderGlobal.renderSky`:

| Plane | List | Color in vanilla |
|-------|------|------------------|
| Upper sky dome | `glSkyList` (y = +16) | sky color, with GL fog |
| Void plate (only below the horizon) | `glSkyList2` | **pure black** |
| "Ground" plate (below the horizon) | `glSkyList2` | **darkened** sky color (`sky*0.2 + 0.04`) |

The hard line you see — especially at night or high up — is the seam between the brighter upper dome
and that **darkened/black lower plate**.

Clear Skies injects right before each of those `glCallList` draws and sets the draw color to the
**current clear/fog color** (read via `glGetFloat(GL_COLOR_CLEAR_VALUE)`) — i.e. the exact color the
screen background and distant-terrain fog already fade to. Because the GL fog color equals the clear
color:

* the fogged upper dome fades color-to-itself and stays flat,
* the lower plates lose their darkening / blackness, and
* the framebuffer background already matches.

Net result: the whole sky is one continuous color, with no boundary. Sun, moon, stars and the
sunrise/sunset glow are left untouched.

It does **not** recompute any colors of its own, so it always matches whatever the game, biome, weather,
or other mods picked for the fog.

### Custom skies (Botania / Galacticraft)

Some mods replace the sky with their own `IRenderHandler`, so the vanilla `renderSky` mixin never runs
there. For those, Clear Skies applies the same recolor to the mod's own renderer:

| Sky | Renderer | What's recolored |
|-----|----------|------------------|
| Botania — Garden of Glass | `SkyblockSkyRenderer` | sky dome (no ground disc exists) |
| Galacticraft — Moon | `SkyProviderMoon` | sky dome + ground disc |
| Galacticraft — Mars | `SkyProviderMars` | sky dome + ground disc |

Galacticraft's airless dimensions (Orbit, Asteroids) draw no ground disc, so there's no horizon border
to remove and they're intentionally untouched. These are **late** mixins, each gated on its target
renderer class being present, so they cost nothing if the mod isn't installed.

## Requirements

* Minecraft 1.7.10 with Forge
* [GTNHLib](https://github.com/GTNewHorizons/GTNHLib) (used for the in-game config GUI)
* [UniMixins](https://github.com/LegacyModdingMC/UniMixins) (the mixin runtime — already in GTNH)
* **Angelica is optional.** The mod targets vanilla `RenderGlobal`, so it works with or without it.
  This is a Forge/Mixin mod, so it only helps when **no third-party shaderpack** is active — with a
  shaderpack loaded, the shaderpack draws its own sky and this mod's recoloring is bypassed.

## Install

Drop the built jar (`build/libs/clearskies-1.1.0.jar`, **not** the `-dev` or `-sources` jar) into your
`mods` folder alongside GTNHLib and UniMixins. Prebuilt jars for each version are also kept in
`releases/`.

## Configuration

In-game: **Mods → Clear Skies → Config**, or edit `config/clearskies.cfg`. All options apply live (no
restart needed):

| Option | Default | Effect |
|--------|---------|--------|
| `Enabled` | `true` | Master switch. Off = vanilla/Angelica sky again. |
| `Unify upper sky` | `true` | Recolor the upper dome to the fog color (whole sky becomes one flat color). Set **false** to keep the natural blue overhead and only remove the lower seam. |
| `Unify lower sky` | `true` | Recolor the lower "ground"/void plates to the fog color. This is the main border fix. |
| `Botania skyblock sky` | `true` | Apply the fix to Botania's Garden of Glass sky. No effect without Botania. |
| `Galacticraft planet skies` | `true` | Apply the fix to Galacticraft's Moon/Mars skies. No effect without Galacticraft. |

If you want a **natural gradient with no hard line** (rather than a single flat color), set
`Unify upper sky = false` and leave `Unify lower sky = true`. (The Botania/Galacticraft toggles only
affect those mods' skies and are independent of the vanilla ones.)

## Building from source

```bash
# Needs a JDK 17 or 21 to run Gradle.
./gradlew build
```

The runnable mod is `build/libs/clearskies-1.0.0.jar`.

## How to verify the fix

1. Launch GTNH with Angelica and **no shaderpack**.
2. Go somewhere the seam is obvious — a mountain top at night works well (that's the screenshot case).
3. With the mod off (`Enabled = false`) you should see the hard sky/ground line; turning it on should
   make the sky uniform. Toggle `Unify upper sky` to compare "flat color" vs "natural gradient".

If an injection ever fails to find its target (e.g. another mod rewired `renderSky` first), set
`usesMixinDebug = true` in `gradle.properties`, rebuild, and check the log — the mixin uses
`require = 1` so it will fail loudly rather than silently doing nothing.
