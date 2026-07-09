package com.dyxiaojiazi.unmannedonlinetickstasis;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

@Mod(UnmannedOnlineTickStasis.MODID)
public class UnmannedOnlineTickStasis {
    public static final String MODID = "unmannedonlinetickstasis";
    public static final Logger LOGGER = LogUtils.getLogger();

    public UnmannedOnlineTickStasis(IEventBus modEventBus, ModContainer modContainer) {

        modContainer.registerConfig(ModConfig.Type.SERVER, Config.SERVER_CONFIG);

        LOGGER.info("Unmanned Online Tick Stasis initialized.");
    }
}