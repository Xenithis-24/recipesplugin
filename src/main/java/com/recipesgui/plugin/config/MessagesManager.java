package com.recipesgui.plugin.config;

import com.recipesgui.plugin.RecipesPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class MessagesManager {

    private final RecipesPlugin plugin;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();
    private FileConfiguration config;

    public MessagesManager(RecipesPlugin plugin) {
        this.plugin = plugin;
        load();
    }

    public void reload() {
        load();
    }

    private void load() {
        File file = new File(plugin.getDataFolder(), "messages.yml");
        if (!file.exists()) {
            plugin.saveResource("messages.yml", false);
        }
        this.config = YamlConfiguration.loadConfiguration(file);

        try (InputStream defStream = plugin.getResource("messages.yml")) {
            if (defStream != null) {
                YamlConfiguration defaults = YamlConfiguration.loadConfiguration(
                        new InputStreamReader(defStream, StandardCharsets.UTF_8));
                config.setDefaults(defaults);
            }
        } catch (IOException ignored) {
            // Fall back to whatever was loaded from disk.
        }
    }

    public String raw(String path) {
        return config.getString(path, "<red>Missing message: " + path);
    }

    /**
     * Gets a message with the configured prefix applied, replacing pairs of
     * placeholder/value arguments, e.g. get("item-not-found", "<item>", "diamond").
     */
    public Component get(String path, String... placeholders) {
        String prefix = path.equals("prefix") ? "" : config.getString("prefix", "");
        String text = applyPlaceholders(prefix + raw(path), placeholders);
        return miniMessage.deserialize(text);
    }

    /**
     * Gets a message without the prefix applied (used for GUI item names/lore).
     */
    public Component getNoPrefix(String path, String... placeholders) {
        return miniMessage.deserialize(applyPlaceholders(raw(path), placeholders));
    }

    private String applyPlaceholders(String text, String... placeholders) {
        for (int i = 0; i + 1 < placeholders.length; i += 2) {
            text = text.replace(placeholders[i], placeholders[i + 1]);
        }
        return text;
    }

    public MiniMessage getMiniMessage() {
        return miniMessage;
    }
}
