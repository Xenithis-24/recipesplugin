package com.recipesgui.plugin.recipe;

import com.recipesgui.plugin.RecipesPlugin;
import org.bukkit.Keyed;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Scans every recipe registered with the server (vanilla + plugin-added) and
 * organizes them by result material and category for the GUI to display.
 */
public class RecipeCollector {

    private final RecipesPlugin plugin;
    private final Map<Material, List<Recipe>> recipesByResult = new EnumMap<>(Material.class);
    private final Map<RecipeCategory, List<Material>> itemsByCategory = new EnumMap<>(RecipeCategory.class);

    public RecipeCollector(RecipesPlugin plugin) {
        this.plugin = plugin;
    }

    public void rebuildCache() {
        recipesByResult.clear();
        itemsByCategory.clear();
        for (RecipeCategory category : RecipeCategory.values()) {
            itemsByCategory.put(category, new ArrayList<>());
        }

        boolean whitelistMode = plugin.getConfigManager().isWhitelistMode();
        Set<Material> whitelisted = plugin.getConfigManager().getWhitelistedItems();
        Set<Material> blacklisted = plugin.getConfigManager().getBlacklistedItems();
        boolean showVanilla = plugin.getConfigManager().isShowVanillaRecipes();

        Iterator<Recipe> iterator = plugin.getServer().recipeIterator();
        while (iterator.hasNext()) {
            Recipe recipe = iterator.next();
            ItemStack result = safeResult(recipe);
            if (result == null || result.getType() == Material.AIR) {
                continue;
            }

            Material material = result.getType();
            RecipeCategory category;

            if (whitelistMode) {
                // Whitelist mode ignores vanilla/custom detection entirely (useful when
                // a datapack overrides vanilla recipe IDs, so they can't be told apart
                // from untouched vanilla recipes by namespace alone). Everything listed
                // is shown, grouped together under Custom Items.
                if (!whitelisted.contains(material)) {
                    continue;
                }
                category = RecipeCategory.CUSTOM;
            } else {
                if (blacklisted.contains(material)) {
                    continue;
                }
                boolean vanilla = isVanilla(recipe);
                if (vanilla && !showVanilla) {
                    continue;
                }
                category = vanilla ? categorize(material) : RecipeCategory.CUSTOM;
            }

            recipesByResult.computeIfAbsent(material, m -> new ArrayList<>()).add(recipe);

            List<Material> list = itemsByCategory.get(category);
            if (!list.contains(material)) {
                list.add(material);
            }
        }

        for (List<Material> list : itemsByCategory.values()) {
            list.sort(Comparator.comparing(Enum::name));
        }
    }

    private ItemStack safeResult(Recipe recipe) {
        try {
            return recipe.getResult();
        } catch (UnsupportedOperationException ex) {
            return null;
        }
    }

    private boolean isVanilla(Recipe recipe) {
        if (recipe instanceof Keyed keyed) {
            NamespacedKey key = keyed.getKey();
            return key.getNamespace().equals(NamespacedKey.MINECRAFT);
        }
        return true;
    }

    private RecipeCategory categorize(Material material) {
        String name = material.name();

        if (name.endsWith("_SWORD") || name.endsWith("_AXE") || name.endsWith("_PICKAXE")
                || name.endsWith("_SHOVEL") || name.endsWith("_HOE") || name.equals("BOW")
                || name.equals("CROSSBOW") || name.equals("TRIDENT") || name.equals("MACE")) {
            return RecipeCategory.TOOLS_WEAPONS;
        }

        if (name.endsWith("_HELMET") || name.endsWith("_CHESTPLATE") || name.endsWith("_LEGGINGS")
                || name.endsWith("_BOOTS") || name.equals("SHIELD") || name.endsWith("_HORSE_ARMOR")) {
            return RecipeCategory.ARMOR;
        }

        if (material.isEdible()) {
            return RecipeCategory.FOOD;
        }

        if (name.contains("REDSTONE") || name.contains("REPEATER") || name.contains("COMPARATOR")
                || name.contains("PISTON") || name.contains("OBSERVER") || name.contains("DISPENSER")
                || name.contains("DROPPER") || name.contains("HOPPER") || name.contains("RAIL")
                || name.contains("LEVER") || name.contains("BUTTON") || name.contains("PRESSURE_PLATE")
                || name.contains("TARGET") || name.equals("TNT") || name.contains("LAMP")
                || name.contains("DAYLIGHT_DETECTOR")) {
            return RecipeCategory.REDSTONE;
        }

        if (material.isBlock()) {
            return RecipeCategory.BLOCKS;
        }

        return RecipeCategory.TOOLS_WEAPONS;
    }

    public List<Material> getItems(RecipeCategory category) {
        return itemsByCategory.getOrDefault(category, Collections.emptyList());
    }

    public List<Material> search(String query) {
        String lower = query.toLowerCase(Locale.ROOT).replace(' ', '_');
        List<Material> results = new ArrayList<>();
        for (Material material : recipesByResult.keySet()) {
            if (material.name().toLowerCase(Locale.ROOT).contains(lower)) {
                results.add(material);
            }
        }
        results.sort(Comparator.comparing(Enum::name));
        return results;
    }

    public List<Recipe> getRecipes(Material material) {
        return recipesByResult.getOrDefault(material, Collections.emptyList());
    }

    public boolean hasRecipe(Material material) {
        return recipesByResult.containsKey(material);
    }

    public int getRecipeCount() {
        int count = 0;
        for (List<Recipe> list : recipesByResult.values()) {
            count += list.size();
        }
        return count;
    }
}
