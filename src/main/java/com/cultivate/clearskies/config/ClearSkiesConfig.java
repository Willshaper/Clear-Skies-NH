package com.cultivate.clearskies.config;

import com.cultivate.clearskies.ClearSkies;
import com.gtnewhorizon.gtnhlib.config.Config;

/**
 * Configuration for Clear Skies.
 *
 * <p>A single master switch. When enabled, every sky Clear Skies knows how to handle is unified
 * (vanilla, Botania, Galacticraft/GalaxySpace, AmunRa, Twilight Forest, and any vanilla-style modded
 * dimension); when disabled, the mod does nothing.</p>
 *
 * <p>Changes apply live: {@code ClearSkiesConfigHandler} re-reads this config whenever it is edited in
 * the in-game config menu, and it is also read from disk at startup.</p>
 */
@Config(modid = ClearSkies.MODID, category = "general")
public class ClearSkiesConfig {

    @Config.Comment({
        "Master switch. When enabled, the sky is unified to one flat color (the sky color) so there",
        "is no border between the sky and the ground/void, in every dimension Clear Skies handles.",
        "When disabled, Clear Skies does nothing." })
    @Config.DefaultBoolean(true)
    @Config.Name("Enabled")
    public static boolean enabled = true;
}
