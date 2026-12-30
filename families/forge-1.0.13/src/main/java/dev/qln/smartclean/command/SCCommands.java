package dev.qln.smartclean.command;

import dev.qln.smartclean.SmartClean;
import dev.qln.smartclean.util.BusinessNotice;
import dev.qln.smartclean.config.SCConfig;
import dev.qln.smartclean.menu.TrashMenu;
import dev.qln.smartclean.net.SCNetwork;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.network.NetworkHooks;

public final class SCCommands {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("smartclean")
                        .then(Commands.literal("help").executes(ctx -> help(ctx.getSource())))
                        .then(Commands.literal("collect")
                                .requires(src -> src.hasPermission(2))
                                .executes(ctx -> collect(ctx.getSource())))
                        .then(Commands.literal("gui").executes(ctx -> openGui(ctx.getSource())))
                        .then(Commands.literal("purge")
                                .requires(src -> src.hasPermission(2))
                                .executes(ctx -> purge(ctx.getSource())))
                        .then(Commands.literal("status").executes(ctx -> status(ctx.getSource())))
                        .then(Commands.literal("reload")
                                .requires(src -> src.hasPermission(2))
                                .executes(ctx -> reload(ctx.getSource())))
        );
    }

    private static int help(CommandSourceStack src) {
        //? if >=1.20.1 {
        /*src.sendSuccess(() -> SmartClean.SERVICE.helpMessage(), false);
        *///?} else {
        src.sendSuccess(SmartClean.SERVICE.helpMessage(), false);
        //?}
        return 1;
    }

    private static int collect(CommandSourceStack src) {
        int moved = SmartClean.SERVICE.collectNow();
        if (moved > 0) {
            //? if >=1.20.1 {
            /*src.sendSuccess(() -> feedback(src, SmartClean.SERVICE.cmdCollectFeedback(moved)), true);
            *///?} else {
            src.sendSuccess(feedback(src, SmartClean.SERVICE.cmdCollectFeedback(moved)), true);
            //?}
        } else {
            //? if >=1.20.1 {
            /*src.sendSuccess(() -> feedback(src, SmartClean.SERVICE.cmdCollectNoneFeedback()), true);
            *///?} else {
            src.sendSuccess(feedback(src, SmartClean.SERVICE.cmdCollectNoneFeedback()), true);
            //?}
        }
        return 1;
    }

    private static int openGui(CommandSourceStack src) {
        if (!(src.getEntity() instanceof ServerPlayer player)) {
            src.sendFailure(Component.literal("只能由玩家执行。"));
            return 0;
        }
        MenuProvider provider = new SimpleMenuProvider(
                (windowId, playerInventory, p) -> new TrashMenu(windowId, playerInventory),
                Component.literal("回收站")
        );
        NetworkHooks.openScreen(player, provider, buf -> {
        });
        if (player.containerMenu instanceof TrashMenu menu) {
            SCNetwork.sendSync(player, menu);
        }
        return 1;
    }

    private static int purge(CommandSourceStack src) {
        int cleared = SmartClean.SERVICE.purgeNow();
        //? if >=1.20.1 {
        /*src.sendSuccess(() -> feedback(src, SmartClean.SERVICE.cmdPurgeFeedback(cleared)), true);
        *///?} else {
        src.sendSuccess(feedback(src, SmartClean.SERVICE.cmdPurgeFeedback(cleared)), true);
        //?}
        return 1;
    }

    private static int status(CommandSourceStack src) {
        //? if >=1.20.1 {
        /*src.sendSuccess(() -> SmartClean.SERVICE.statusMessage(), false);
        *///?} else {
        src.sendSuccess(SmartClean.SERVICE.statusMessage(), false);
        //?}
        return 1;
    }

    private static int reload(CommandSourceStack src) {
        SCConfig.reloadFromDisk();
        //? if >=1.20.1 {
        /*src.sendSuccess(() -> feedback(src, Component.literal("已从配置文件重新读取参数。")), true);
        *///?} else {
        src.sendSuccess(feedback(src, Component.literal("已从配置文件重新读取参数。")), true);
        //?}
        return 1;
    }

    private static Component feedback(CommandSourceStack source, Component message) {
        // Keep console output and command-block feedback native; sendSuccess still owns
        // feedback gamerules and the original administrative broadcast.
        return source.getEntity() instanceof ServerPlayer ? BusinessNotice.mark(message) : message;
    }

    private SCCommands() {}
}
