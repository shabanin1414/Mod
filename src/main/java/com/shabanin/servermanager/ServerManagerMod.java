package com.shabanin.servermanager;

import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.fml.common.Mod;

@Mod(ServerManagerMod.MOD_ID)
public class ServerManagerMod {
    public static final String MOD_ID = "servermanager";

    public ServerManagerMod() {
        ScreenEvent.Init.Post.BUS.addListener(MenuButtons::onInit);
    }
}
