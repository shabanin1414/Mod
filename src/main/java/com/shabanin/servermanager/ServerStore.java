package com.shabanin.servermanager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Список серверов в config/servermanager.json */
public final class ServerStore {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static List<ServerEntry> servers;

    private ServerStore() {}

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("servermanager.json");
    }

    public static List<ServerEntry> servers() {
        if (servers == null) load();
        return servers;
    }

    private static void load() {
        servers = new ArrayList<>();
        Path file = file();
        if (!Files.exists(file)) return;
        try {
            String json = Files.readString(file, StandardCharsets.UTF_8);
            List<ServerEntry> read = GSON.fromJson(json, new TypeToken<List<ServerEntry>>() {}.getType());
            if (read == null) return;
            for (ServerEntry e : read) {
                if (e == null) continue;
                e.name = Objects.requireNonNullElse(e.name, "");
                e.address = Objects.requireNonNullElse(e.address, "");
                e.password = Objects.requireNonNullElse(e.password, "");
                e.notes = Objects.requireNonNullElse(e.notes, "");
                servers.add(e);
            }
        } catch (Exception ex) {
            LOGGER.error("Не удалось прочитать {}", file, ex);
            // сохраняем копию, чтобы заметки не пропали
            try {
                Files.copy(file, file.resolveSibling("servermanager.broken.json"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException copy) {
                LOGGER.error("Не удалось сделать копию", copy);
            }
        }
    }

    public static void save() {
        try {
            Path tmp = file().resolveSibling("servermanager.json.tmp");
            Files.writeString(tmp, GSON.toJson(servers()), StandardCharsets.UTF_8);
            Files.move(tmp, file(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            LOGGER.error("Не удалось сохранить список серверов", ex);
        }
    }
}
