package com.recipesgui.plugin.gui;

import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.inventory.CookingRecipe;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.inventory.SmithingTransformRecipe;
import org.bukkit.inventory.SmithingTrimRecipe;
import org.bukkit.inventory.StonecuttingRecipe;

import java.util.Map;

/**
 * Draws the ingredient layout of a Recipe into an already-open Inventory,
 * matching the recipe type (shaped, shapeless, cooking, stonecutting, smithing).
 */
public final class RecipeRenderer {

    private RecipeRenderer() {
    }

    public static void render(Inventory inv, Recipe recipe, int[] gridSlots) {
        if (recipe instanceof ShapedRecipe shaped) {
            renderShaped(inv, shaped, gridSlots);
        } else if (recipe instanceof ShapelessRecipe shapeless) {
            renderShapeless(inv, shapeless, gridSlots);
        } else if (recipe instanceof CookingRecipe<?> cooking) {
            renderCooking(inv, cooking);
        } else if (recipe instanceof StonecuttingRecipe stonecutting) {
            renderStonecutting(inv, stonecutting);
        } else if (recipe instanceof SmithingTransformRecipe smithing) {
            renderSmithingTransform(inv, smithing);
        } else if (recipe instanceof SmithingTrimRecipe trim) {
            renderSmithingTrim(inv, trim);
        } else {
            renderGeneric(inv, recipe);
        }
    }

    private static void renderShaped(Inventory inv, ShapedRecipe recipe, int[] gridSlots) {
        String[] shape = recipe.getShape();
        Map<Character, RecipeChoice> choiceMap = recipe.getChoiceMap();

        for (int row = 0; row < shape.length; row++) {
            String line = shape[row];
            for (int col = 0; col < line.length(); col++) {
                int slotIndex = row * 3 + col;
                if (slotIndex >= gridSlots.length) {
                    continue;
                }
                char symbol = line.charAt(col);
                if (symbol == ' ') {
                    continue;
                }
                ItemStack example = choiceToItemStack(choiceMap.get(symbol));
                if (example != null) {
                    inv.setItem(gridSlots[slotIndex], example);
                }
            }
        }

        inv.setItem(22, arrowIcon());
        inv.setItem(24, resultItem(recipe.getResult()));
    }

    private static void renderShapeless(Inventory inv, ShapelessRecipe recipe, int[] gridSlots) {
        var choices = recipe.getChoiceList();
        for (int i = 0; i < choices.size() && i < gridSlots.length; i++) {
            ItemStack example = choiceToItemStack(choices.get(i));
            if (example != null) {
                inv.setItem(gridSlots[i], example);
            }
        }
        inv.setItem(22, arrowIcon());
        inv.setItem(24, resultItem(recipe.getResult()));
    }

    private static void renderCooking(Inventory inv, CookingRecipe<?> recipe) {
        ItemStack input = choiceToItemStack(recipe.getInputChoice());
        if (input != null) {
            inv.setItem(20, input);
        }
        inv.setItem(29, fuelIcon());
        inv.setItem(22, arrowIcon());
        inv.setItem(24, resultItem(recipe.getResult()));
    }

    private static void renderStonecutting(Inventory inv, StonecuttingRecipe recipe) {
        ItemStack input = choiceToItemStack(recipe.getInputChoice());
        if (input != null) {
            inv.setItem(20, input);
        }
        inv.setItem(22, arrowIcon());
        inv.setItem(24, resultItem(recipe.getResult()));
    }

    private static void renderSmithingTransform(Inventory inv, SmithingTransformRecipe recipe) {
        ItemStack template = choiceToItemStack(recipe.getTemplate());
        ItemStack base = choiceToItemStack(recipe.getBase());
        ItemStack addition = choiceToItemStack(recipe.getAddition());

        if (template != null) inv.setItem(19, template);
        if (base != null) inv.setItem(20, base);
        if (addition != null) inv.setItem(21, addition);

        inv.setItem(23, arrowIcon());
        inv.setItem(24, resultItem(recipe.getResult()));
    }

    private static void renderSmithingTrim(Inventory inv, SmithingTrimRecipe recipe) {
        ItemStack template = choiceToItemStack(recipe.getTemplate());
        ItemStack base = choiceToItemStack(recipe.getBase());
        ItemStack addition = choiceToItemStack(recipe.getAddition());

        if (template != null) inv.setItem(19, template);
        if (base != null) inv.setItem(20, base);
        if (addition != null) inv.setItem(21, addition);

        inv.setItem(23, arrowIcon());
        inv.setItem(24, GuiItems.named(Material.PAPER, Component.text("Applies a trim to the base armor")));
    }

    private static void renderGeneric(Inventory inv, Recipe recipe) {
        ItemStack result;
        try {
            result = recipe.getResult();
        } catch (UnsupportedOperationException ex) {
            result = new ItemStack(Material.BARRIER);
        }
        inv.setItem(24, resultItem(result));
        inv.setItem(31, GuiItems.named(Material.BOOK, Component.text("This is a special crafting recipe.")));
    }

    private static ItemStack choiceToItemStack(RecipeChoice choice) {
        if (choice == null) {
            return null;
        }
        ItemStack stack = choice.getItemStack();
        return stack == null ? null : stack.clone();
    }

    private static ItemStack resultItem(ItemStack result) {
        return result != null ? result.clone() : new ItemStack(Material.BARRIER);
    }

    private static ItemStack arrowIcon() {
        return GuiItems.named(Material.ARROW, Component.text(" "));
    }

    private static ItemStack fuelIcon() {
        return GuiItems.named(Material.COAL, Component.text("Fuel"));
    }
}
