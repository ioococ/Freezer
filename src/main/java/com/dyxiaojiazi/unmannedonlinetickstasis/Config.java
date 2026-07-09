package com.dyxiaojiazi.unmannedonlinetickstasis;


import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec SERVER_CONFIG;

    public static final ModConfigSpec.IntValue DELAY_SECONDS;

    static {
        BUILDER.push("Pause Settings");

        DELAY_SECONDS = BUILDER
                .comment("Delay in seconds after the last player leaves before the server pauses. (Default: 0，-1: No pause)")
                .defineInRange("delaySeconds", 0, -1, Integer.MAX_VALUE);
        BUILDER.pop();

        SERVER_CONFIG = BUILDER.build();
    }
}