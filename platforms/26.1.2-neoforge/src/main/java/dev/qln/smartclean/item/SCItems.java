package dev.qln.smartclean.item;

import dev.qln.smartclean.SmartClean;
import dev.qln.smartclean.util.BusinessNotice;
import dev.qln.smartclean.config.SCConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 收纳袋物品的注册与左键行为。
 *
 * <p>配置 {@code general.enableTrashBag} 关闭时完全不注册。注册阶段 NeoForge 可能还没加载
 * COMMON 配置，所以开关先问 spec，问不到就直接解析配置文件。
 */
public final class SCItems {

    public static final String TRASH_BAG_PATH = "trash_bag";

    private static Item trashBag;

    /** 已注册的收纳袋；配置关闭时为 null。 */
    public static Item trashBag() {
        return trashBag;
    }

    /** 走 {@code modBus.addListener(SCItems::onRegister)}，不需要 @SubscribeEvent。 */
    public static void onRegister(RegisterEvent event) {
        if (!event.getRegistryKey().equals(Registries.ITEM)) return;
        boolean enabled = trashBagEnabled();
        if (!enabled) {
            SmartClean.LOGGER.info("[SmartClean] 已关闭收纳袋，不注册 smartclean:{}", TRASH_BAG_PATH);
            return;
        }
        event.register(Registries.ITEM, helper -> {
            ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
                    Identifier.fromNamespaceAndPath(SmartClean.MODID, TRASH_BAG_PATH));
            Item item = new TrashBagItem(new Item.Properties().stacksTo(1).setId(key));
            helper.register(key.identifier(), item);
            trashBag = item;
        });
    }

    /** 手持收纳袋左键点方块：普通 = 回收世界掉落物，潜行 = 清空回收站。 */
    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (trashBag == null) return;
        ItemStack held = player.getMainHandItem();
        if (!held.is(trashBag)) return;

        event.setCanceled(true);
        if (player.isShiftKeyDown()) {
            int cleared = SmartClean.SERVICE.purgeNow();
            Component message = BusinessNotice.mark(Component.literal("已清除回收站物品（" + cleared + " 格）"));
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server != null) {
                server.getPlayerList().getPlayers().forEach(p -> p.sendSystemMessage(message, SCConfig.USE_ACTION_BAR.get()));
            }
        } else {
            int moved = SmartClean.SERVICE.collectNow();
            player.sendSystemMessage(BusinessNotice.mark(Component.literal("已回收掉落物（" + moved + " 个实体）")), SCConfig.USE_ACTION_BAR.get());
        }
    }

    /**
     * 注册阶段配置可能尚未加载（spec.isLoaded() 为 false），此时直接解析配置文件。
     */
    private static boolean trashBagEnabled() {
        try {
            if (SCConfig.SERVER_SPEC.isLoaded()) {
                return SCConfig.ENABLE_TRASH_BAG.get();
            }
        } catch (Throwable ignored) {
            // 配置尚未加载，走下面的文件回退
        }
        Path file = FMLPaths.CONFIGDIR.get().resolve("smartclean-common.toml");
        if (!Files.exists(file)) return true;
        try {
            for (String raw : Files.readAllLines(file)) {
                String line = raw.strip();
                if (!line.startsWith("enableTrashBag")) continue;
                int eq = line.indexOf('=');
                return eq > 0 && line.substring(eq + 1).strip().equalsIgnoreCase("true");
            }
        } catch (IOException ignored) {
            // 读不到就按开启处理
        }
        return true;
    }

    private SCItems() {}
}
