package com.recipesgui.plugin;

import com.recipesgui.plugin.command.RecipesCommand;
import com.recipesgui.plugin.config.ConfigManager;
import com.recipesgui.plugin.config.MessagesManager;
import com.recipesgui.plugin.gui.GuiManager;
import com.recipesgui.plugin.listener.GuiListener;
import com.recipesgui.plugin.listener.SearchListener;
import com.recipesgui.plugin.recipe.RecipeCollector;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class RecipesPlugin extends JavaPlugin {

    private static RecipesPlugin instance;

    private ConfigManager configManager;
    private MessagesManager messagesManager;
    private RecipeCollector recipeCollector;
    private GuiManager guiManager;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();
        this.configManager = new ConfigManager(this);
        this.messagesManager = new MessagesManager(this);
        this.recipeCollector = new RecipeCollector(this);
        this.recipeCollector.rebuildCache();
        this.guiManager = new GuiManager(this);

        RecipesCommand recipesCommand = new RecipesCommand(this);
        PluginCommand command = getCommand("recipes");
        if (command != null) {
            command.setExecutor(recipesCommand);
            command.setTabCompleter(recipesCommand);
        }

        getServer().getPluginManager().registerEvents(new GuiListener(this), this);
        getServer().getPluginManager().registerEvents(new SearchListener(this), this);

        getLogger().info("RecipesPlugin enabled. Cached " + recipeCollector.getRecipeCount() + " recipes.");
    }

    @Override
    public void onDisable() {
        instance = null;
    }

    public void reload() {
        reloadConfig();
        configManager.reload();
        messagesManager.reload();
        recipeCollector.rebuildCache();
    }

    public static RecipesPlugin getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public MessagesManager getMessagesManager() {
        return messagesManager;
    }

    public RecipeCollector getRecipeCollector() {
        return recipeCollector;
    }

    public GuiManager getGuiManager() {
        return guiManager;
    }
}
