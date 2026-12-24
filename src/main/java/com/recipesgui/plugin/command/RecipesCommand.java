package com.recipesgui.plugin.command;

import com.recipesgui.plugin.RecipesPlugin;
import com.recipesgui.plugin.gui.holder.ListContext;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class RecipesCommand implements CommandExecutor, TabCompleter {

    private final RecipesPlugin plugin;

    public RecipesCommand(RecipesPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("recipes.admin")) {
                sender.sendMessage(plugin.getMessagesManager().get("no-permission"));
                return true;
            }
            plugin.reload();
            sender.sendMessage(plugin.getMessagesManager().get("reload-success"));
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.getMessagesManager().get("player-only"));
            return true;
        }

        if (!player.hasPermission("recipes.use")) {
            player.sendMessage(plugin.getMessagesManager().get("no-permission"));
            return true;
        }

        if (args.length == 0) {
            plugin.getGuiManager().openCategoryMenu(player);
            return true;
        }

        String query = String.join(" ", args);
        Material material = Material.matchMaterial(query);

        if (material != null && plugin.getRecipeCollector().hasRecipe(material)) {
            plugin.getGuiManager().openRecipeView(player, material, 0, new ListContext(null, null, 0));
            return true;
        }

        List<Material> results = plugin.getRecipeCollector().search(query);
        if (results.isEmpty()) {
            player.sendMessage(plugin.getMessagesManager().get("item-not-found", "<item>", query));
            return true;
        }

        if (results.size() == 1) {
            plugin.getGuiManager().openRecipeView(player, results.get(0), 0, new ListContext(null, query, 0));
            return true;
        }

        plugin.getGuiManager().openRecipeList(player, null, query, 0);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) {
            return List.of();
        }

        List<String> options = new ArrayList<>();
        if (sender.hasPermission("recipes.admin")) {
            options.add("reload");
        }

        String partial = args[0].toUpperCase(Locale.ROOT);
        options.addAll(plugin.getRecipeCollector().search(args[0]).stream()
                .map(Material::name)
                .filter(name -> name.startsWith(partial))
                .limit(20)
                .collect(Collectors.toList()));

        return options;
    }
}
