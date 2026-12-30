package dev.qln.smartclean.util;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.util.UUID;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;

/** Tests real Minecraft packet codecs, never a mock Bubble receiver. Run with tools/check-notice.gradle. */
public final class BusinessNoticeContract {
    private static final String PREFIX = "bubbleanyway.notice.v1/smartclean/";

    private static void require(boolean result, String message) {
        if (!result) throw new AssertionError(message);
    }

    private static Component roundTrip(Component source, boolean overlay) {
        ByteBuf raw = Unpooled.buffer();
        try {
            RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(raw, RegistryAccess.EMPTY);
            ClientboundSystemChatPacket.STREAM_CODEC.encode(buf, new ClientboundSystemChatPacket(source, overlay));
            ClientboundSystemChatPacket decoded = ClientboundSystemChatPacket.STREAM_CODEC.decode(buf);
            require(decoded.overlay() == overlay && !buf.isReadable(), "channel or packet framing changed");
            return decoded.content();
        } finally {
            raw.release();
        }
    }

    public static void main(String[] ignored) {
        net.minecraft.SharedConstants.tryDetectVersion();
        net.minecraft.server.Bootstrap.bootStrap();
        Component original = Component.translatable("smartclean.fixture", MessageUtil.render("<gradient:#112233:#EDAB78>Test</gradient>"))
                .append(Component.literal(" keep").setStyle(Style.EMPTY.withInsertion("original")));
        Component wrapped = BusinessNotice.mark(original);
        require(wrapped.getSiblings().get(1) == original, "business content was rebuilt");
        String prev = null;
        for (boolean overlay : new boolean[] {false, true}) {
            Component decoded = roundTrip(wrapped, overlay), fallback = roundTrip(original, overlay);
            require(decoded.getString().equals(fallback.getString()), "native plain fallback changed");
            require(Style.EMPTY.equals(decoded.getStyle()) && decoded.getSiblings().size() == 2, "invalid outer component: " + decoded);
            Component marker = decoded.getSiblings().get(0);
            String insertion = marker.getStyle().getInsertion();
            require(marker.getString().isEmpty() && insertion != null && insertion.startsWith(PREFIX), "invalid marker");
            String id = UUID.fromString(insertion.substring(PREFIX.length())).toString();
            require(prev == null || prev.equals(id), "channel altered event ID");
            prev = id;
            require(decoded.getSiblings().get(1).equals(fallback), "native visible styles/translatable payload changed");
        }
        require(!wrapped.getSiblings().get(0).equals(BusinessNotice.mark(original).getSiblings().get(0)), "distinct notices reused identity");
        System.out.println("PASS: real native chat and actionbar packet round trips, styles, fallback, identity");
    }
}
