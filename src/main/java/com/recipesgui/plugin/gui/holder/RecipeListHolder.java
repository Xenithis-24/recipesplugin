package com.recipesgui.plugin.gui.holder;

import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.List;

public class RecipeListHolder implements InventoryHolder {

    private Inventory inventory;
    private final List<Material> items;
    private final ListContext context;

    public RecipeListHolder(List<Material> items, ListContext context) {
        this.items = items;
        this.context = context;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public List<Material> getItems() {
        return items;
    }

    public ListContext getContext() {
        return context;
    }
}
