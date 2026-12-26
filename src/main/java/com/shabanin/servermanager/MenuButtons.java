package com.shabanin.servermanager;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.ScreenEvent;

import java.util.List;

/** Кнопки в главном меню */
public final class MenuButtons {
    private static final int MAX_QUICK = 6;

    private MenuButtons() {}

    public static void onInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof TitleScreen screen)) return;

        int width = Math.max(60, Math.min(110, screen.width / 2 - 112));
        event.addListener(Button.builder(Component.literal("★ Серверы"),
                        b -> Minecraft.getInstance().setScreen(new ServerListScreen(screen)))
                .bounds(6, 6, width, 20).build());
        ServerManagerMod.LOGGER.info("[servermanager] кнопка добавлена в главное меню ({}x{})",
                screen.width, screen.height);

        int y = 30;
        int shown = 0;
        List<ServerEntry> servers = ServerStore.servers();
        for (ServerEntry e : servers) {
            if (!Joiner.canJoin(e)) continue;
            if (shown++ >= MAX_QUICK || y + 20 > screen.height - 30) break;
            event.addListener(joinButton(screen, e, 6, y, width));
            y += 22;
        }
    }

    private static Button joinButton(Screen screen, ServerEntry e, int x, int y, int width) {
        return Button.builder(Component.literal(e.title()), b -> Joiner.join(screen, e))
                .bounds(x, y, width, 20).build();
    }
}
