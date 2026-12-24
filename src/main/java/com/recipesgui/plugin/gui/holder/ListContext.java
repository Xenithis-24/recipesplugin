package com.recipesgui.plugin.gui.holder;

import com.recipesgui.plugin.recipe.RecipeCategory;

/**
 * Remembers where a recipe list or recipe view was opened from, so the
 * "Back" button can return the player to the exact same page/category/search.
 */
public record ListContext(RecipeCategory category, String searchQuery, int page) {
}
