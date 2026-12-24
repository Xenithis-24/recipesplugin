package com.recipesgui.plugin.config;

import com.recipesgui.plugin.RecipesPlugin;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashSet;
import java.util.Set;

public class ConfigManager {

    private final RecipesPlugin plugin;
    private boolean showVanillaRecipes;
    private int itemsPerPage;
    private Set<Material> blacklistedItems;
    private Material fillerItem;
    private boolean whitelistMode;
    private Set<Material> whitelistedItems;

    public ConfigManager(RecipesPlugin plugin) {
        this.plugin = plugin;
        load();
    }

    public void reload() {
        load();
    }

    private void load() {
        FileConfiguration cfg = plugin.getConfig();

        this.showVanillaRecipes = cfg.getBoolean("settings.show-vanilla-recipes", true);
        this.itemsPerPage = Math.min(45, Math.max(1, cfg.getInt("settings.items-per-page", 45)));

        this.blacklistedItems = new HashSet<>();
        for (String name : cfg.getStringList("settings.blacklisted-items")) {
            Material material = Material.matchMaterial(name);
            if (material != null) {
                blacklistedItems.add(material);
            }
        }

        Material filler = Material.matchMaterial(cfg.getString("gui.filler-item", "GRAY_STAINED_GLASS_PANE"));
        this.fillerItem = filler != null ? filler : Material.GRAY_STAINED_GLASS_PANE;

        this.whitelistMode = cfg.getBoolean("settings.whitelist-mode", false);
        this.whitelistedItems = new HashSet<>();
        for (String name : cfg.getStringList("settings.whitelisted-items")) {
            Material material = Material.matchMaterial(name);
            if (material != null) {
                whitelistedItems.add(material);
            }
        }
    }

    public String getTitle(String path, String def) {
        return plugin.getConfig().getString("gui.titles." + path, def);
    }

    public boolean isShowVanillaRecipes() {
        return showVanillaRecipes;
    }

    public int getItemsPerPage() {
        return itemsPerPage;
    }

    public Set<Material> getBlacklistedItems() {
        return blacklistedItems;
    }

    public Material getFillerItem() {
        return fillerItem;
    }

    public boolean isWhitelistMode() {
        return whitelistMode;
    }

    public Set<Material> getWhitelistedItems() {
        return whitelistedItems;
    }
}
