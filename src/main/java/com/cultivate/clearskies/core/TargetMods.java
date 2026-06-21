package com.cultivate.clearskies.core;

import com.gtnewhorizon.gtnhmixins.builders.ITargetMod;
import com.gtnewhorizon.gtnhmixins.builders.TargetModBuilder;

/**
 * Mods/classes the late mixins depend on. Each late mixin is gated on the presence of the exact sky
 * renderer class it targets, so the mixin is only queued when that class can actually be loaded
 * (i.e. the owning mod/module is installed). This avoids "mixin target not found" errors when a mod
 * is absent.
 */
public enum TargetMods implements ITargetMod {

    BOTANIA_SKYBLOCK(new TargetModBuilder()
        .setTargetClass("vazkii.botania.client.render.world.SkyblockSkyRenderer")),

    GALACTICRAFT_MOON(new TargetModBuilder()
        .setTargetClass("micdoodle8.mods.galacticraft.core.client.SkyProviderMoon")),

    GALACTICRAFT_MARS(new TargetModBuilder()
        .setTargetClass("micdoodle8.mods.galacticraft.planets.mars.client.SkyProviderMars")),

    GALAXYSPACE(new TargetModBuilder()
        .setTargetClass("galaxyspace.core.render.sky.SkyProviderBase")),

    GALAXYSPACE_MARS(new TargetModBuilder()
        .setTargetClass("galaxyspace.SolarSystem.planets.mars.dimension.sky.SkyProviderMars")),

    AMUNRA(new TargetModBuilder()
        .setTargetClass("de.katzenpapst.amunra.world.SkyProviderDynamic")),

    TWILIGHT_FOREST(new TargetModBuilder()
        .setTargetClass("twilightforest.client.renderer.TFSkyRenderer"));

    private final TargetModBuilder builder;

    TargetMods(TargetModBuilder builder) {
        this.builder = builder;
    }

    @Override
    public TargetModBuilder getBuilder() {
        return this.builder;
    }
}
