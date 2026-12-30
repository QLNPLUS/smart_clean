package dev.qln.smartclean.item;

import dev.qln.smartclean.SmartClean;
import dev.qln.smartclean.util.BusinessNotice;
import dev.qln.smartclean.config.SCConfig;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 收纳袋物品的注册与左键行为。
 *
 * <p>Fabric 的物品注册发生在 {@link SmartClean#onInitialize()}，此时配置已经读好，
 * 所以 {@code general.enableTrashBag} 关闭时直接不注册。
 */
public final class SCItems {

    public static final String TRASH_BAG_PATH = "trash_bag";

    private static Item trashBag;

    public static Item trashBag() {
        return trashBag;
    }

    public static void register() {
        if (!SCConfig.ENABLE_TRASH_BAG) {
            SmartClean.LOGGER.info("[SmartClean] 已关闭收纳袋，不注册 smartclean:{}", TRASH_BAG_PATH);
            return;
        }
        trashBag = Registry.register(
                BuiltInRegistries.ITEM,
                ResourceLocation.fromNamespaceAndPath(SmartClean.MODID, TRASH_BAG_PATH),
                new TrashBagItem(new Item.Properties().stacksTo(1)));

        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) -> {
            if (world.isClientSide() || trashBag == null) return InteractionResult.PASS;
            ItemStack held = player.getMainHandItem();
            if (!held.is(trashBag)) return InteractionResult.PASS;

            if (player.isShiftKeyDown()) {
                int cleared = SmartClean.SERVICE.purgeNow();
                Component message = BusinessNotice.mark(Component.literal("已清除回收站物品（" + cleared + " 格）"));
                var server = player.getServer();
                if (server != null) {
                    server.getPlayerList().getPlayers().forEach(p -> p.displayClientMessage(message, SCConfig.USE_ACTION_BAR));
                }
            } else {
                int moved = SmartClean.SERVICE.collectNow();
                player.displayClientMessage(BusinessNotice.mark(Component.literal("已回收掉落物（" + moved + " 个实体）")), SCConfig.USE_ACTION_BAR);
            }
            return InteractionResult.FAIL;
        });
    }

    private SCItems() {}
}
