package dev.stellux.config;

import com.google.gson.*;
import dev.stellux.api.*;

import java.io.*;
import java.nio.file.*;
import java.util.Map;

public final class StelluxConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path configDir;

    private StelluxConfig() {}

    public static void init(Path gameConfigDir) {
        configDir = gameConfigDir.resolve("stellux");
        try {
            Files.createDirectories(configDir);
        } catch (IOException e) {
            System.err.println("[Stellux] Failed to create config dir: " + e.getMessage());
        }
    }

    public static void saveAll(Map<String, dev.stellux.api.ModRegistration> registry) {
        for (ModRegistration reg : registry.values()) {
            save(reg);
        }
    }

    public static void save(ModRegistration registration) {
        if (configDir == null) return;
        JsonObject root = new JsonObject();
        for (SettingsEntry<?> entry : registration.getEntries()) {
            if (entry.getType() == SettingsEntry.EntryType.LABEL) continue;
            Object value = entry.getValue();
            if (value instanceof Boolean b) root.addProperty(entry.getId(), b);
            else if (value instanceof Integer i) root.addProperty(entry.getId(), i);
            else if (value instanceof Float f) root.addProperty(entry.getId(), f);
            else if (value instanceof Double d) root.addProperty(entry.getId(), d);
            else if (value != null) root.addProperty(entry.getId(), value.toString());
        }
        Path file = configDir.resolve(registration.getModId() + ".json");
        try (Writer w = Files.newBufferedWriter(file)) {
            GSON.toJson(root, w);
        } catch (IOException e) {
            System.err.println("[Stellux] Failed to save config for " + registration.getModId() + ": " + e.getMessage());
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void load(ModRegistration registration) {
        if (configDir == null) return;
        Path file = configDir.resolve(registration.getModId() + ".json");
        if (!Files.exists(file)) return;
        try (Reader r = Files.newBufferedReader(file)) {
            JsonObject root = GSON.fromJson(r, JsonObject.class);
            if (root == null) return;
            for (SettingsEntry entry : registration.getEntries()) {
                if (entry.getType() == SettingsEntry.EntryType.LABEL) continue;
                JsonElement el = root.get(entry.getId());
                if (el == null || el.isJsonNull()) continue;
                try {
                    switch (entry.getType()) {
                        case TOGGLE -> entry.setValue(el.getAsBoolean());
                        case SLIDER_INT, KEYBIND, COLOR -> entry.setValue(el.getAsInt());
                        case SLIDER_FLOAT -> entry.setValue(el.getAsFloat());
                        case DROPDOWN -> entry.setValue(parseDropdown((DropdownEntry) entry, el.getAsString()));
                    }
                } catch (Exception ignored) {}
            }
        } catch (IOException e) {
            System.err.println("[Stellux] Failed to load config for " + registration.getModId() + ": " + e.getMessage());
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Object parseDropdown(DropdownEntry entry, String raw) {
        for (Object opt : entry.getOptions()) {
            if (opt.toString().equals(raw)) return opt;
        }
        return entry.getValue();
    }
}
