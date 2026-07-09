package com.dyxiaojiazi.unmannedonlinetickstasis;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.TickRateManager;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = UnmannedOnlineTickStasis.MODID)
public class TickFreezeHandler {

    private static boolean frozen = false;

    // 记录计划执行冻结的真实物理时间戳（毫秒）。-1 表示当前没有倒计时任务。
    private static long freezeTime = -1L;

    /**
     * 当服务器启动完成时触发
     */
    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        int delay = Config.DELAY_SECONDS.get();
        if (delay == -1) return;

        MinecraftServer server = event.getServer();
        TickRateManager tickRateManager = server.tickRateManager();

        if (server.getPlayerCount() == 0 && !tickRateManager.isFrozen()) {
            tickRateManager.setFrozen(true);
            frozen = true;
            UnmannedOnlineTickStasis.LOGGER.info("Server started with no players. Server tick frozen.");
        }
    }

    /**
     * 当玩家加入服务器时触发
     */
    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        // 中断任何正在进行的倒计时
        freezeTime = -1L;

        MinecraftServer server = event.getEntity().getServer();
        if (server == null) return;

        TickRateManager tickRateManager = server.tickRateManager();

        if (tickRateManager.isFrozen() && frozen) {
            tickRateManager.setFrozen(false);
            frozen = false;
            UnmannedOnlineTickStasis.LOGGER.info("Player joined. Server tick resumed.");
        }
    }

    /**
     * 当玩家退出服务器时触发
     */
    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        MinecraftServer server = event.getEntity().getServer();
        if (server == null) return;

        int playerCount = server.getPlayerCount();

        if (playerCount <= 1) {
            int delay = Config.DELAY_SECONDS.get();

            if (delay == -1) return;
            else if (delay == 0) freezeServer(server);
            else {
                // 将配置的秒数转换为毫秒，并加上当前的真实系统时间
                freezeTime = System.currentTimeMillis() + (delay * 1000L);
                UnmannedOnlineTickStasis.LOGGER.info("Last player left. Server will pause in {} seconds.", delay);
            }
        }
    }

    /**
     * 每个服务端 Tick 结束时触发，检查真实时间是否已达标
     */
    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        // 如果设定了目标时间，并且当前的系统真实时间已经超过了目标时间
        if (freezeTime > 0 && System.currentTimeMillis() >= freezeTime) {
            freezeTime = -1L; // 重置目标时间
            freezeServer(event.getServer());
        }
    }

    /**
     * 封装的冻结执行方法
     */
    private static void freezeServer(MinecraftServer server) {
        TickRateManager tickRateManager = server.tickRateManager();

        if (!tickRateManager.isFrozen()) {
            tickRateManager.setFrozen(true);
            frozen = true;
            UnmannedOnlineTickStasis.LOGGER.info("Server is empty. Server tick frozen.");
        }
    }
}