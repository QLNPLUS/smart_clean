package dev.qln.smartcleanqa;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/** Test-only: run the native component codec after real mod-loader registry bootstrap. */
@Mod("smartclean_notice_probe")
public final class NoticeProbe {
    public NoticeProbe() {
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) -> {
            try {
                BusinessNoticeContract.main(new String[0]);
                java.nio.file.Files.writeString(java.nio.file.Path.of("notice-contract.ok"), "PASS\n");
            } catch (Exception e) {
                throw new IllegalStateException(e);
            } finally {
                event.getServer().halt(false);
            }
        });
    }
}
