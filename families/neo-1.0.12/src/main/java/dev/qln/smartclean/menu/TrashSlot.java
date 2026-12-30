package dev.qln.smartclean.menu;

import dev.qln.smartclean.config.SCConfig;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** 回收站槽位：默认只取出，不允许放入；config 里的 trash.playerInsert 打开后才允许玩家主动放入。 */
public class TrashSlot extends Slot {

    private final TrashMenu menu;

    public TrashSlot(Container container, int slot, int x, int y, TrashMenu menu) {
//? if >=26.4 {
/*        super(container, slot, x, y, Slot.Section.CONTAINER);
*///?} else {
        super(container, slot, x, y);
//?}
        this.menu = menu;
    }

    /**
     * 物品被取走时通知菜单：服务端下一 tick 就把新内容推给客户端，
     * 不必等 TrashSync 的 20 tick 周期（真实服务器上那是肉眼可见的延迟）。
     */
    @Override
    public void onTake(Player player, ItemStack stack) {
        super.onTake(player, stack);
        if (this.menu != null) this.menu.markDirty();
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return SCConfig.PLAYER_INSERT.get();
    }

    @Override
    public boolean mayPickup(Player player) {
        return true;
    }
}
