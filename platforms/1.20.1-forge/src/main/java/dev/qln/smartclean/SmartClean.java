package dev.qln.smartclean;

import com.mojang.logging.LogUtils;
import dev.qln.smartclean.command.SCCommands;
import dev.qln.smartclean.config.SCConfig;
import dev.qln.smartclean.menu.SCMenus;
import dev.qln.smartclean.net.SCNetwork;
import dev.qln.smartclean.service.TrashService;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(SmartClean.MODID)
public class SmartClean {

    public static final String MODID = "smartclean";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final TrashService SERVICE = new TrashService();

    public SmartClean() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();

        SCConfig.register();
        modBus.addListener(SCConfig::onLoad);
        modBus.addListener(SCConfig::onReload);

        SCMenus.MENUS.register(modBus);
        SCNetwork.register();
        modBus.addListener(dev.qln.smartclean.item.SCItems::onRegister);

        MinecraftForge.EVENT_BUS.register(SCCommands.class);
        MinecraftForge.EVENT_BUS.addListener(SERVICE::onServerTick);
        MinecraftForge.EVENT_BUS.addListener(SERVICE::onEntityJoin);
        MinecraftForge.EVENT_BUS.addListener(SERVICE::onEntityLeave);
        MinecraftForge.EVENT_BUS.addListener(SCNetwork::onServerTick);
        MinecraftForge.EVENT_BUS.register(dev.qln.smartclean.item.SCItems.class);

        // 配置改为 COMMON 后，构造阶段配置尚未加载（读取会抛 IllegalStateException），
        // 改为完全依赖 SCConfig.onLoad / onReload 事件来应用配置。
        LOGGER.info("[SmartClean] Server + client mod initialized (Forge 1.20.1).");
    }
}
