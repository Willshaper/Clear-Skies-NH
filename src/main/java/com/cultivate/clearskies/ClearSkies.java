package com.cultivate.clearskies;

import com.cultivate.clearskies.config.ClearSkiesConfig;
import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Clear Skies — a client-side rendering tweak for Minecraft 1.7.10 / GTNH that removes the visible
 * border between the sky and the "ground"/void by unifying the sky to one flat color (the sky color).
 * It handles the vanilla sky plus several mods' custom sky renderers. Designed to work alongside Angelica.
 *
 * <p>The rendering changes live in the {@code com.cultivate.clearskies.mixins} package, applied by
 * {@code ClearSkiesCore} (early/vanilla) and {@code ClearSkiesLateMixins} (late/mod skies). This class
 * only exists so the mod shows up in the mod list and so its configuration is registered (and gets an
 * auto-generated config GUI via GTNHLib).</p>
 */
@Mod(
    modid = ClearSkies.MODID,
    name = "Clear Skies",
    version = ClearSkies.VERSION,
    dependencies = "required-after:gtnhlib;after:angelica;after:Botania;after:GalacticraftCore;after:GalacticraftMars",
    acceptedMinecraftVersions = "[1.7.10]")
public class ClearSkies {

    public static final String MODID = "clearskies";
    public static final String VERSION = "1.9.0";

    public static final Logger LOG = LogManager.getLogger("ClearSkies");

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        try {
            ConfigurationManager.registerConfig(ClearSkiesConfig.class);
        } catch (ConfigException e) {
            LOG.error("Failed to register Clear Skies config; using defaults.", e);
        }
        LOG.info("Clear Skies config loaded: enabled={}", ClearSkiesConfig.enabled);

        // Re-read the config live when it's edited in-game. ConfigChangedEvent is client-only, so the
        // handler class must only be referenced on the client.
        if (event.getSide().isClient()) {
            FMLCommonHandler.instance().bus().register(new ClearSkiesConfigHandler());
        }
    }
}
