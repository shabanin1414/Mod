package com.shabanin.servermanager;

import com.mojang.logging.LogUtils;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.listener.Priority;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

@Mod(ServerManagerMod.MOD_ID)
public class ServerManagerMod {
    public static final String MOD_ID = "servermanager";

    static final Logger LOGGER = LogUtils.getLogger();

    public ServerManagerMod() {
        ScreenEvent.Init.Post.BUS.addListener(Priority.LOWEST, MenuButtons::onInit);
        LOGGER.info("[servermanager] мод загружен");
    }
}
