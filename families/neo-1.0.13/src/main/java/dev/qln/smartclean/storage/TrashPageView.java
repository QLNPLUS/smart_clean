package dev.qln.smartclean.storage;

import dev.qln.smartclean.config.SCConfig;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 把某一页的回收站存储包装成原版 {@link Container}，供菜单槽位读写。
 * 翻页时只切换页码，菜单本身不重建。
 */
public class TrashPageView implements Container {

    private final TrashStore store;
    private int page;
    /**
     * 是否允许真正改动底层存储。单人游戏里客户端与服务端共享同一个 TrashStore 实例，
     * 客户端的点击预测若直接改动它，服务端再处理同一个点击时就取不到物品，
     * 表现为"点一下就消失"。因此客户端视图只读，一律由服务端权威修改。
     */
    private final boolean canMutateStore;
    /**
     * 服务端通过 TrashSync 下发的当前页内容。客户端与服务端不共享回收站存储实例，
     * 客户端只读视图显示的必须是服务端权威数据，否则取出物品后界面还显示原物品。
     */
    private ItemStack[] remoteContents;

    public TrashPageView(TrashStore store, int page) {
        this(store, page, true);
    }

    public TrashPageView(TrashStore store, int page, boolean canMutateStore) {
        this.store = store;
        this.page = Math.max(0, page);
        this.canMutateStore = canMutateStore;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        int max = Math.max(0, store.pageCount() - 1);
        this.page = Math.max(0, Math.min(page, max));
        // 换页后旧页的同步内容作废，等下一次 TrashSync 覆盖。
        this.remoteContents = null;
        store.markChanged();
    }

    public TrashStore getStore() {
        return store;
    }

    /** 记录服务端同步来的当前页内容（客户端专用）。 */
    public void setRemoteContents(ItemStack[] contents) {
        this.remoteContents = contents == null ? null : contents.clone();
    }

    @Override
    public int getContainerSize() {
        return TrashStore.SLOTS_PER_PAGE;
    }

    @Override
    public boolean isEmpty() {
        return store.isEmptyPage(page);
    }

    @Override
    public ItemStack getItem(int slot) {
        if (remoteContents != null && slot >= 0 && slot < remoteContents.length) {
            ItemStack remote = remoteContents[slot];
            if (remote == null) return ItemStack.EMPTY;
            return canMutateStore ? remote : remote.copy();
        }
        ItemStack current = store.getItem(page, slot);
        // 只读视图（客户端）一律返回副本：单人游戏里这份 store 与服务端共享，
        // 客户端任何 shrink/merge 都会改到服务端看到的那份对象。
        if (canMutateStore || current.isEmpty()) return current;
        return current.copy();
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
//? if >=26.1 {
/*        if (!canMutateStore) {
*///?} else {
        if (!canMutateStore) {
            // 客户端预测：只读，返回按数量切出的副本，绝不改共享存储
//?}
            ItemStack cur = store.getItem(page, slot);
            if (cur.isEmpty() || amount <= 0) return ItemStack.EMPTY;
            return cur.copyWithCount(Math.min(amount, cur.getCount()));
        }
//? if >=26.1 {
/*        return store.removeItem(page, slot, amount);
*///?} else {
        ItemStack out = store.removeItem(page, slot, amount);
        return out;
//?}
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack current = store.getItem(page, slot);
        if (current.isEmpty()) return ItemStack.EMPTY;
        if (!canMutateStore) return current.copy();
        store.setItem(page, slot, ItemStack.EMPTY, 0L);
        return current;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (!canMutateStore) return;
        long expiry = store.getExpiry(page, slot);
        store.setItem(page, slot, stack, expiry);
    }

    @Override
    public void setChanged() {
        if (!canMutateStore) return;
        store.markChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return SCConfig.PLAYER_INSERT.get();
    }

    @Override
    public void clearContent() {
        if (!canMutateStore) return;
        store.clearPage(page);
    }
}
