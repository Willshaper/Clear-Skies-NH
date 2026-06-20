package com.cultivate.clearskies.config;

import com.cultivate.clearskies.ClearSkies;
import com.gtnewhorizon.gtnhlib.config.Config;

/**
 * Configuration for Clear Skies.
 *
 * <p>All options are read live every frame by the sky mixin, so toggling them in the in-game
 * config menu takes effect immediately without a restart.</p>
 */
@Config(modid = ClearSkies.MODID, category = "general")
public class ClearSkiesConfig {

    @Config.Comment({
        "Master switch for Clear Skies.",
        "When false, the sky renders exactly like vanilla/Angelica again." })
    @Config.DefaultBoolean(true)
    @Config.Name("Enabled")
    public static boolean enabled = true;

    @Config.Comment({
        "Recolor the upper sky dome to the current horizon/fog color.",
        "This removes the brighter overhead band so the whole sky is one flat color.",
        "Set this to false if you would rather keep the natural blue overhead and only",
        "remove the hard line at the horizon (the lower discs will still be unified)." })
    @Config.DefaultBoolean(true)
    @Config.Name("Unify upper sky")
    public static boolean unifyUpperSky = true;

    @Config.Comment({
        "Recolor the lower 'ground'/void discs to the current horizon/fog color.",
        "This is the main fix: it erases the hard border between the dark ground plate",
        "and the sky that is visible at night and at high altitude." })
    @Config.DefaultBoolean(true)
    @Config.Name("Unify lower sky")
    public static boolean unifyLowerSky = true;

    @Config.Comment({
        "Apply the same sky unification to Botania's Garden of Glass (Skyblock) sky.",
        "Only has any effect when Botania is installed." })
    @Config.DefaultBoolean(true)
    @Config.Name("Botania skyblock sky")
    public static boolean botaniaSky = true;

    @Config.Comment({
        "Apply the same sky unification to Galacticraft's planet skies (Moon, Mars).",
        "Recolors their sky dome and ground disc to the fog color so there is no horizon",
        "border. The airless space dimensions (Orbit, Asteroids) have no ground disc and",
        "are unaffected. Only has any effect when Galacticraft is installed." })
    @Config.DefaultBoolean(true)
    @Config.Name("Galacticraft planet skies")
    public static boolean galacticraftSky = true;
}
