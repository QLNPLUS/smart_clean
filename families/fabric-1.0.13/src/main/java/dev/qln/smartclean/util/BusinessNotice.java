package dev.qln.smartclean.util;

import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

/** Native system-message fallback with an optional Bubble Anyway v1 presentation hint. */
public final class BusinessNotice {
    private static final String PREFIX = "bubbleanyway.notice.v1/smartclean/";

    private BusinessNotice() {}

    public static Component mark(Component original) {
        // A zero-width sibling, not a parent: no insertion/formatting is inherited by the
        // visible text. Keep translatable text, gradient spans, and interactive styles intact.
        Component marker = Component.empty().setStyle(Style.EMPTY.withInsertion(PREFIX + UUID.randomUUID()));
        return Component.empty().append(marker).append(original);
    }
}
