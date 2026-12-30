package dev.qln.smartclean.item;

import dev.qln.smartclean.menu.TrashMenu;
import dev.qln.smartclean.net.SCNetwork;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/**
 * 收纳袋：右键打开分页回收站。左键的 collect / purge 由 {@link SCItems} 的方块挖掘事件处理。
 */
public class TrashBagItem extends Item {

    public TrashBagItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer) {
//? if >=26.4 {
/*            serverPlayer.openMenu(new SimpleMenuProvider(
                    (id, inventory, p) -> new TrashMenu(id, inventory), Component.literal("回收站")));
*///?} else {
            serverPlayer.openMenu(
                    new SimpleMenuProvider((id, inventory, p) -> new TrashMenu(id, inventory),
                            Component.literal("回收站")),
                    buf -> {
                    });
//?}
            if (serverPlayer.containerMenu instanceof TrashMenu menu) {
                SCNetwork.sendSync(serverPlayer, menu);
            }
        }
        return InteractionResult.SUCCESS;
    }
}
