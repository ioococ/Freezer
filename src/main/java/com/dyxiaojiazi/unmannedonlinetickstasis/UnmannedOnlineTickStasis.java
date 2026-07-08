package com.dyxiaojiazi.unmannedonlinetickstasis;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(UnmannedOnlineTickStasis.MODID)
public class UnmannedOnlineTickStasis {
    public static final String MODID = "unmannedonlinetickstasis";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static boolean paused = false;

    public UnmannedOnlineTickStasis(IEventBus modEventBus, ModContainer modContainer) {

        modContainer.registerConfig(ModConfig.Type.SERVER, Config.SERVER_CONFIG);

        NeoForge.EVENT_BUS.register(new EventHandler());

        LOGGER.info("Unmanned Online Tick Stasis initialized.");
    }

    public static boolean isPaused() {
        return paused;
    }

    public static void setPaused(boolean p) {
        paused = p;
    }
}