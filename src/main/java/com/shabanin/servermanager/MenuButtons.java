package com.shabanin.servermanager;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.ScreenEvent;

/** Кнопка на экране «Сетевая игра» */
public final class MenuButtons {
    private static final int WIDTH = 80;
    private static final int HEIGHT = 20;
    private static final int GAP = 4;
    private static final int TOP = 6;

    private MenuButtons() {}

    public static void onInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof JoinMultiplayerScreen screen)) return;

        // встаём в ряд справа от кнопок других модов, чтобы не налезать на них
        int x = 6;
        boolean moved = true;
        while (moved) {
            moved = false;
            for (GuiEventListener listener : event.getListenersList()) {
                if (listener instanceof AbstractWidget w && w.visible
                        && w.getX() < x + WIDTH + GAP && w.getX() + w.getWidth() + GAP > x
                        && w.getY() < TOP + HEIGHT && w.getY() + w.getHeight() > TOP) {
                    x = w.getX() + w.getWidth() + GAP;
                    moved = true;
                }
            }
        }
        x = Math.min(x, screen.width - WIDTH - 6);

        event.addListener(Button.builder(Component.literal("★ Серверы"),
                        b -> Minecraft.getInstance().setScreen(new ServerListScreen(screen)))
                .bounds(x, TOP, WIDTH, HEIGHT).build());
        ServerManagerMod.LOGGER.info("[servermanager] кнопка добавлена в «Сетевую игру» (x={})", x);
    }
}
