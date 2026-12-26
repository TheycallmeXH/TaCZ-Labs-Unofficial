package com.txttext.taczlabs.config;

import com.txttext.taczlabs.config.fileconfig.CompatConfig;
import com.txttext.taczlabs.config.fileconfig.HudConfig;
import com.txttext.taczlabs.config.fileconfig.IndicatorConfig;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Initializes all client-side configuration specifications.
 */
public class ClientConfig {
    public static ForgeConfigSpec init() {
        ForgeConfigSpec.Builder client = new ForgeConfigSpec.Builder();
        HudConfig.init(client);
        IndicatorConfig.init(client);
        CompatConfig.init(client);
        return client.build();
    }
}
