package dev.qln.smartclean.item;

import dev.qln.smartclean.SmartClean;
import dev.qln.smartclean.util.BusinessNotice;
import dev.qln.smartclean.config.SCConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import net.minecraftforge.fml.loading.FMLPaths;

/**
 * 收纳袋物品的注册与左键行为。
 *
 * <p>配置 {@code general.enableTrashBag} 关闭时完全不注册，注册表里没有 smartclean:trash_bag，
 * 合成表也就无从匹配。左键点方块时先取消这次挖掘，再按潜行与否触发 collect / purge。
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
        if (!event.getRegistryKey().equals(ForgeRegistries.Keys.ITEMS)) return;
        boolean enabled = trashBagEnabled();
        SmartClean.LOGGER.info("[SmartClean] 收纳袋开关：{}（spec isLoaded={}）",
                enabled, SCConfig.SERVER_SPEC.isLoaded());
        if (!enabled) {
            SmartClean.LOGGER.info("[SmartClean] 已关闭收纳袋，不注册 smartclean:{}", TRASH_BAG_PATH);
            return;
        }
        event.register(ForgeRegistries.Keys.ITEMS, helper -> {
            Item item = new TrashBagItem(new Item.Properties().stacksTo(1));
            helper.register(new ResourceLocation(SmartClean.MODID, TRASH_BAG_PATH), item);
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
            player.getServer().getPlayerList().getPlayers().forEach(p -> p.sendSystemMessage(message));
        } else {
            int moved = SmartClean.SERVICE.collectNow();
            player.sendSystemMessage(BusinessNotice.mark(Component.literal("已回收掉落物（" + moved + " 个实体）")), SCConfig.USE_ACTION_BAR.get());
        }
    }

    /**
     * 注册阶段 Forge 还没加载 COMMON 配置（spec.isLoaded() 为 false），这里先问 spec，
     * 问不到就直接解析 smartclean-common.toml，保证「关掉就不注册」是真实生效的。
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
