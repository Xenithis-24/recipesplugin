package com.recipesgui.plugin.gui;

import com.recipesgui.plugin.RecipesPlugin;
import com.recipesgui.plugin.gui.holder.CategoryMenuHolder;
import com.recipesgui.plugin.gui.holder.ListContext;
import com.recipesgui.plugin.gui.holder.RecipeListHolder;
import com.recipesgui.plugin.gui.holder.RecipeViewHolder;
import com.recipesgui.plugin.recipe.RecipeCategory;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;

import java.util.List;

/**
 * Builds and opens every GUI screen used by the plugin: the category menu,
 * the paginated recipe list, and the single recipe view.
 */
public class GuiManager {

    private final RecipesPlugin plugin;
    private final MiniMessage mm = MiniMessage.miniMessage();

    private static final int[] CATEGORY_SLOTS = {10, 11, 12, 13, 14, 15};
    private static final int[] GRID_3X3 = {10, 11, 12, 19, 20, 21, 28, 29, 30};

    public GuiManager(RecipesPlugin plugin) {
        this.plugin = plugin;
    }

    // ---------- Category Menu ----------

    public void openCategoryMenu(Player player) {
        CategoryMenuHolder holder = new CategoryMenuHolder();
        String title = plugin.getConfigManager().getTitle("category-menu", "<dark_gray>Recipe Book");
        Inventory inv = Bukkit.createInventory(holder, 27, mm.deserialize(title));
        holder.setInventory(inv);

        fill(inv, 0, 27);

        RecipeCategory[] categories = RecipeCategory.values();
        for (int i = 0; i < categories.length && i < CATEGORY_SLOTS.length; i++) {
            RecipeCategory category = categories[i];
            Component name = plugin.getMessagesManager().getNoPrefix(category.getMessageKey());
            inv.setItem(CATEGORY_SLOTS[i], GuiItems.named(categoryIcon(category), name));
        }

        inv.setItem(22, GuiItems.named(Material.COMPASS,
                plugin.getMessagesManager().getNoPrefix("buttons.search")));

        player.openInventory(inv);
    }

    private Material categoryIcon(RecipeCategory category) {
        return switch (category) {
            case TOOLS_WEAPONS -> Material.DIAMOND_SWORD;
            case ARMOR -> Material.DIAMOND_CHESTPLATE;
            case BLOCKS -> Material.BRICKS;
            case REDSTONE -> Material.REDSTONE;
            case FOOD -> Material.COOKED_BEEF;
            case CUSTOM -> Material.NETHER_STAR;
        };
    }

    // ---------- Recipe List ----------

    public void openRecipeList(Player player, RecipeCategory category, String searchQuery, int page) {
        List<Material> items;
        if (searchQuery != null && !searchQuery.isBlank()) {
            items = plugin.getRecipeCollector().search(searchQuery);
        } else if (category != null) {
            items = plugin.getRecipeCollector().getItems(category);
        } else {
            items = List.of();
        }

        int perPage = plugin.getConfigManager().getItemsPerPage();
        int maxPage = Math.max(1, (int) Math.ceil(items.size() / (double) perPage));
        int clampedPage = Math.max(0, Math.min(page, maxPage - 1));

        ListContext context = new ListContext(category, searchQuery, clampedPage);
        RecipeListHolder holder = new RecipeListHolder(items, context);

        String rawTitle = plugin.getConfigManager().getTitle("recipe-list", "<dark_gray>Recipes - <category>");
        String categoryName = category != null
                ? plugin.getMessagesManager().raw(category.getMessageKey())
                : "Search Results";
        String title = rawTitle.replace("<category>", categoryName);

        Inventory inv = Bukkit.createInventory(holder, 54, mm.deserialize(title));
        holder.setInventory(inv);

        fill(inv, 0, 54);

        int start = clampedPage * perPage;
        int end = Math.min(items.size(), start + perPage);
        int slot = 0;
        for (int i = start; i < end && slot < 45; i++, slot++) {
            inv.setItem(slot, new ItemStack(items.get(i)));
        }

        inv.setItem(45, GuiItems.named(Material.ARROW, plugin.getMessagesManager().getNoPrefix("buttons.back")));

        if (clampedPage > 0) {
            inv.setItem(48, GuiItems.named(Material.SPECTRAL_ARROW,
                    plugin.getMessagesManager().getNoPrefix("buttons.previous-page")));
        }

        inv.setItem(49, GuiItems.named(Material.PAPER, plugin.getMessagesManager().getNoPrefix(
                "buttons.page-indicator", "<page>", String.valueOf(clampedPage + 1), "<max>", String.valueOf(maxPage))));

        if (clampedPage < maxPage - 1) {
            inv.setItem(50, GuiItems.named(Material.SPECTRAL_ARROW,
                    plugin.getMessagesManager().getNoPrefix("buttons.next-page")));
        }

        inv.setItem(53, GuiItems.named(Material.BARRIER, plugin.getMessagesManager().getNoPrefix("buttons.close")));

        player.openInventory(inv);
    }

    // ---------- Recipe View ----------

    public void openRecipeView(Player player, Material material, int recipeIndex, ListContext returnContext) {
        List<Recipe> recipes = plugin.getRecipeCollector().getRecipes(material);
        if (recipes.isEmpty()) {
            player.sendMessage(plugin.getMessagesManager().get("item-not-found", "<item>", material.name()));
            return;
        }

        int index = Math.max(0, Math.min(recipeIndex, recipes.size() - 1));
        Recipe recipe = recipes.get(index);

        RecipeViewHolder holder = new RecipeViewHolder(material, recipes, index, returnContext);
        String rawTitle = plugin.getConfigManager().getTitle("recipe-view", "<dark_gray>Recipe - <item>");
        String title = rawTitle.replace("<item>", material.name());

        Inventory inv = Bukkit.createInventory(holder, 54, mm.deserialize(title));
        holder.setInventory(inv);

        fill(inv, 0, 54);

        RecipeRenderer.render(inv, recipe, GRID_3X3);

        inv.setItem(45, GuiItems.named(Material.ARROW, plugin.getMessagesManager().getNoPrefix("buttons.back")));

        if (recipes.size() > 1) {
            inv.setItem(48, GuiItems.named(Material.SPECTRAL_ARROW, Component.text("« Previous Recipe")));
            inv.setItem(49, GuiItems.named(Material.PAPER,
                    Component.text("Recipe " + (index + 1) + "/" + recipes.size())));
            inv.setItem(50, GuiItems.named(Material.SPECTRAL_ARROW, Component.text("Next Recipe »")));
        }

        inv.setItem(53, GuiItems.named(Material.BARRIER, plugin.getMessagesManager().getNoPrefix("buttons.close")));

        player.openInventory(inv);
    }

    // ---------- Helpers ----------

    private void fill(Inventory inv, int from, int to) {
        ItemStack filler = GuiItems.filler(plugin.getConfigManager().getFillerItem());
        for (int i = from; i < to; i++) {
            inv.setItem(i, filler);
        }
    }
}
