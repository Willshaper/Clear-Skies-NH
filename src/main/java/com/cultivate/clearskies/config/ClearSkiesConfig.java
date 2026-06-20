package com.cultivate.clearskies.config;

import com.cultivate.clearskies.ClearSkies;
import com.gtnewhorizon.gtnhlib.config.Config;

/**
 * Configuration for Clear Skies.
 *
 * <p>{@code enabled} is the master switch and controls the vanilla sky. {@code botaniaSky} and
 * {@code galacticraftSky} additionally unify those mods' custom skies (and only matter while the mod
 * is enabled and that mod is installed).</p>
 *
 * <p>Changes apply live: {@code ClearSkiesConfigHandler} re-reads this config whenever it is edited in
 * the in-game config menu, and it is also read from disk at startup.</p>
 */
@Config(modid = ClearSkies.MODID, category = "general")
public class ClearSkiesConfig {

    @Config.Comment({
        "Master switch. When enabled, the vanilla sky is unified so there is no border",
        "between the sky and the ground/void. When disabled, Clear Skies does nothing." })
    @Config.DefaultBoolean(true)
    @Config.Name("Enabled")
    public static boolean enabled = true;

    @Config.Comment({
        "Also unify Botania's Garden of Glass (Skyblock) sky.",
        "No effect when the mod is disabled or Botania is not installed." })
    @Config.DefaultBoolean(true)
    @Config.Name("Botania sky")
    public static boolean botaniaSky = true;

    @Config.Comment({
        "Also unify Galacticraft and GalaxySpace planet skies (Moon, Mars, and GalaxySpace",
        "planets such as Barnarda C, including PersonalSpace dimensions that borrow them).",
        "No effect when the mod is disabled or those mods are not installed." })
    @Config.DefaultBoolean(true)
    @Config.Name("Galacticraft sky")
    public static boolean galacticraftSky = true;

    @Config.Comment({
        "Also unify AmunRa's planet/mothership skies.",
        "No effect when the mod is disabled or AmunRa is not installed." })
    @Config.DefaultBoolean(true)
    @Config.Name("AmunRa sky")
    public static boolean amunRaSky = true;

    @Config.Comment({
        "Also unify the Twilight Forest sky.",
        "No effect when the mod is disabled or Twilight Forest is not installed." })
    @Config.DefaultBoolean(true)
    @Config.Name("Twilight Forest sky")
    public static boolean twilightForestSky = true;

    // Note: dimensions that render with the vanilla sky and only customize the sky/fog color
    // (e.g. Witchery's Spirit World, Thaumcraft's Outer Lands) are handled by the main vanilla
    // mixin and follow the master "Enabled" switch -- they need no toggle of their own.
}
