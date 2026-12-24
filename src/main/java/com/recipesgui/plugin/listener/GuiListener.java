package com.recipesgui.plugin.listener;

import com.recipesgui.plugin.RecipesPlugin;
import com.recipesgui.plugin.gui.holder.CategoryMenuHolder;
import com.recipesgui.plugin.gui.holder.ListContext;
import com.recipesgui.plugin.gui.holder.RecipeListHolder;
import com.recipesgui.plugin.gui.holder.RecipeViewHolder;
import com.recipesgui.plugin.recipe.RecipeCategory;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.InventoryHolder;

/**
 * Cancels every click/drag inside plugin GUIs (anti-steal) and routes clicks
 * on navigation/action buttons to the right GuiManager call.
 */
public class GuiListener implements Listener {

    private static final int[] CATEGORY_SLOTS = {10, 11, 12, 13, 14, 15};

    private final RecipesPlugin plugin;

    public GuiListener(RecipesPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        InventoryHolder topHolder = event.getView().getTopInventory().getHolder();
        if (!isPluginGui(topHolder)) {
            return;
        }

        // Anti-steal: always cancel, whichever inventory/slot was clicked.
        event.setCancelled(true);

        boolean clickedTop = event.getClickedInventory() != null
                && event.getClickedInventory().equals(event.getView().getTopInventory());
        if (!clickedTop) {
            return;
        }

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        int slot = event.getRawSlot();

        if (topHolder instanceof CategoryMenuHolder) {
            handleCategoryMenuClick(player, slot);
        } else if (topHolder instanceof RecipeListHolder listHolder) {
            handleRecipeListClick(player, slot, listHolder);
        } else if (topHolder instanceof RecipeViewHolder viewHolder) {
            handleRecipeViewClick(player, slot, viewHolder);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        InventoryHolder topHolder = event.getView().getTopInventory().getHolder();
        if (isPluginGui(topHolder)) {
            event.setCancelled(true);
        }
    }

    private boolean isPluginGui(InventoryHolder holder) {
        return holder instanceof CategoryMenuHolder
                || holder instanceof RecipeListHolder
                || holder instanceof RecipeViewHolder;
    }

    private void handleCategoryMenuClick(Player player, int slot) {
        RecipeCategory[] categories = RecipeCategory.values();
        for (int i = 0; i < CATEGORY_SLOTS.length && i < categories.length; i++) {
            if (CATEGORY_SLOTS[i] == slot) {
                plugin.getGuiManager().openRecipeList(player, categories[i], null, 0);
                return;
            }
        }
        if (slot == 22) {
            SearchListener.promptSearch(plugin, player);
        }
    }

    private void handleRecipeListClick(Player player, int slot, RecipeListHolder holder) {
        ListContext context = holder.getContext();

        if (slot == 45) {
            plugin.getGuiManager().openCategoryMenu(player);
            return;
        }
        if (slot == 48) {
            plugin.getGuiManager().openRecipeList(player, context.category(), context.searchQuery(), context.page() - 1);
            return;
        }
        if (slot == 50) {
            plugin.getGuiManager().openRecipeList(player, context.category(), context.searchQuery(), context.page() + 1);
            return;
        }
        if (slot == 53) {
            player.closeInventory();
            return;
        }

        if (slot >= 0 && slot < 45 && slot < holder.getItems().size()) {
            Material material = holder.getItems().get(slot);
            plugin.getGuiManager().openRecipeView(player, material, 0, context);
        }
    }

    private void handleRecipeViewClick(Player player, int slot, RecipeViewHolder holder) {
        if (slot == 45) {
            ListContext back = holder.getReturnContext();
            if (back == null) {
                plugin.getGuiManager().openCategoryMenu(player);
            } else if (back.searchQuery() != null && !back.searchQuery().isBlank()) {
                plugin.getGuiManager().openRecipeList(player, back.category(), back.searchQuery(), back.page());
            } else if (back.category() != null) {
                plugin.getGuiManager().openRecipeList(player, back.category(), null, back.page());
            } else {
                plugin.getGuiManager().openCategoryMenu(player);
            }
            return;
        }

        int recipeCount = holder.getRecipes().size();

        if (slot == 48 && recipeCount > 1) {
            int newIndex = (holder.getRecipeIndex() - 1 + recipeCount) % recipeCount;
            plugin.getGuiManager().openRecipeView(player, holder.getMaterial(), newIndex, holder.getReturnContext());
            return;
        }

        if (slot == 50 && recipeCount > 1) {
            int newIndex = (holder.getRecipeIndex() + 1) % recipeCount;
            plugin.getGuiManager().openRecipeView(player, holder.getMaterial(), newIndex, holder.getReturnContext());
            return;
        }

        if (slot == 53) {
            player.closeInventory();
        }
    }
}
