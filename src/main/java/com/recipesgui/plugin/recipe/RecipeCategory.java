package com.recipesgui.plugin.recipe;

public enum RecipeCategory {
    TOOLS_WEAPONS("categories.tools_weapons"),
    ARMOR("categories.armor"),
    BLOCKS("categories.blocks"),
    REDSTONE("categories.redstone"),
    FOOD("categories.food"),
    CUSTOM("categories.custom");

    private final String messageKey;

    RecipeCategory(String messageKey) {
        this.messageKey = messageKey;
    }

    public String getMessageKey() {
        return messageKey;
    }
}
