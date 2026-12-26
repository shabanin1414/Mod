package com.shabanin.servermanager;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

public final class Joiner {
    private Joiner() {}

    public static boolean canJoin(ServerEntry e) {
        return ServerAddress.isValidAddress(e.address.trim());
    }

    public static void join(Screen parent, ServerEntry e) {
        String address = e.address.trim();
        ConnectScreen.startConnecting(parent, Minecraft.getInstance(),
                ServerAddress.parseString(address), new ServerData(e.title(), address, ServerData.Type.OTHER), false, null);
    }
}
