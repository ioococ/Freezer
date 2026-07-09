package com.dyxiaojiazi.unmannedonlinetickstasis;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = UnmannedOnlineTickStasis.MODID)
public class CommandHandler {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("uots")
                .requires(source -> source.hasPermission(2))

                // ==========================================
                // 子命令 1：/uots set <秒数>
                // ==========================================
                .then(Commands.literal("set")
                        .then(Commands.argument("seconds", IntegerArgumentType.integer(-1))
                                .executes(context -> {
                                    int newDelay = IntegerArgumentType.getInteger(context, "seconds");
                                    Config.DELAY_SECONDS.set(newDelay);

                                    // 使用 Component.translatable，传入键名和变量 newDelay
                                    context.getSource().sendSuccess(
                                            () -> Component.translatable("commands.uots.set.success", newDelay),
                                            true
                                    );

                                    return 1;
                                })
                        )
                )

                // ==========================================
                // 子命令 2：/uots status
                // ==========================================
                .then(Commands.literal("status")
                        .executes(context -> {
                            boolean isFrozen = context.getSource().getServer().tickRateManager().isFrozen();
                            int currentDelay = Config.DELAY_SECONDS.get();

                            // 动态获取状态的翻译组件
                            Component stateComponent = Component.translatable(isFrozen ? "commands.uots.state.frozen" : "commands.uots.state.running");

                            // 将状态组件和延迟秒数作为参数传入主翻译文本中
                            context.getSource().sendSuccess(
                                    () -> Component.translatable("commands.uots.status.info", stateComponent, currentDelay),
                                    false
                            );

                            return 1;
                        })
                )
        );
    }
}