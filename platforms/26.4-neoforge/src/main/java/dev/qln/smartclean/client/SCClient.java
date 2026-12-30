package dev.qln.smartclean.client;

import dev.qln.smartclean.SmartClean;
import dev.qln.smartclean.menu.SCMenus;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;

/**
 * 26.4 把菜单屏幕挪进了 {@code MENU_SCREEN} 客户端注册表，
 * 原来的 RegisterMenuScreensEvent 换成了 DependentDeferredRegister.createMenuScreens。
 */
public final class SCClient {

    private static final DependentDeferredRegister.MenuScreen MENU_SCREENS =
            DependentDeferredRegister.createMenuScreens(SmartClean.MODID);

    static {
        MENU_SCREENS.registerScreen(SCMenus.TRASH, TrashScreen::new);
    }

    public static void registerScreens(IEventBus modBus) {
        MENU_SCREENS.register(modBus);
    }

    private SCClient() {}
}
