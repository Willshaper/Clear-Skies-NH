package com.cultivate.clearskies;

import com.cultivate.clearskies.config.ClearSkiesConfig;
import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;

import cpw.mods.fml.client.event.ConfigChangedEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Re-reads the Clear Skies config into its static fields whenever it is changed in the in-game config
 * menu, so toggles take effect immediately.
 *
 * <p>This is necessary because GTNHLib's own config-changed handler only re-syncs GTNHLib's config, and
 * not every config GUI routes edits through GTNHLib's live write-back. Re-registering the config simply
 * re-parses the (now-updated) configuration into the fields; it does not fire another change event, so
 * there is no recursion.</p>
 *
 * <p>This class is CLIENT-only because {@link ConfigChangedEvent} is client-only; it must only ever be
 * constructed/registered on the client (see {@link ClearSkies#preInit}).</p>
 */
public class ClearSkiesConfigHandler {

    @SubscribeEvent
    public void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
        if (!ClearSkies.MODID.equals(event.modID)) {
            return;
        }
        try {
            ConfigurationManager.registerConfig(ClearSkiesConfig.class);
        } catch (Exception e) {
            ClearSkies.LOG.error("Failed to reload Clear Skies config after a config change", e);
        }
    }
}
