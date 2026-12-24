package com.recipesgui.plugin.gui.holder;

import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.Recipe;

import java.util.List;

public class RecipeViewHolder implements InventoryHolder {

    private Inventory inventory;
    private final Material material;
    private final List<Recipe> recipes;
    private final int recipeIndex;
    private final ListContext returnContext;

    public RecipeViewHolder(Material material, List<Recipe> recipes, int recipeIndex, ListContext returnContext) {
        this.material = material;
        this.recipes = recipes;
        this.recipeIndex = recipeIndex;
        this.returnContext = returnContext;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public Material getMaterial() {
        return material;
    }

    public List<Recipe> getRecipes() {
        return recipes;
    }

    public int getRecipeIndex() {
        return recipeIndex;
    }

    public ListContext getReturnContext() {
        return returnContext;
    }
}
