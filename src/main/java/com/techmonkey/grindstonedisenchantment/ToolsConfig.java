package com.techmonkey.grindstonedisenchantment;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ToolsConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir()
        .resolve("grindstone-disenchantment.json");

    private static boolean allowCurses = false;

    private ToolsConfig() {
    }

    public static void load() {
        try {
            if (!Files.exists(PATH)) {
                save();
                return;
            }
            JsonObject json = GSON.fromJson(Files.readString(PATH), JsonObject.class);
            if (json == null) {
                return;
            }
            if (json.has("allow_curses")) {
                allowCurses = json.get("allow_curses").getAsBoolean();
            }
        } catch (Exception exception) {
            GrindstoneDisenchantment.LOGGER.warn("Could not read {}; using defaults", PATH, exception);
        }
    }

    public static boolean allowCurses() {
        return allowCurses;
    }

    private static void save() throws IOException {
        Files.createDirectories(PATH.getParent());
        JsonObject json = new JsonObject();
        json.addProperty("allow_curses", allowCurses);
        Files.writeString(PATH, GSON.toJson(json) + System.lineSeparator(), StandardCharsets.UTF_8);
    }
}
