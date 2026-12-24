package com.recipesgui.plugin.listener;

import com.recipesgui.plugin.RecipesPlugin;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plaintext.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Lets players search for an item by typing its name in chat after clicking
 * the Search button, using Paper's AsyncChatEvent (not the deprecated
 * Bukkit AsyncPlayerChatEvent).
 */
public class SearchListener implements Listener {

    private static final Set<UUID> awaitingSearch = new HashSet<>();

    private final RecipesPlugin plugin;

    public SearchListener(RecipesPlugin plugin) {
        this.plugin = plugin;
    }

    public static void promptSearch(RecipesPlugin plugin, Player player) {
        awaitingSearch.add(player.getUniqueId());
        player.closeInventory();
        player.sendMessage(plugin.getMessagesManager().get("search-prompt"));
    }

    @EventHandler
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        if (!awaitingSearch.contains(player.getUniqueId())) {
            return;
        }

        event.setCancelled(true);
        awaitingSearch.remove(player.getUniqueId());

        String message = PlainTextComponentSerializer.plainText().serialize(event.message());

        plugin.getServer().getScheduler().runTask(plugin, () -> {
            if (message.equalsIgnoreCase("cancel")) {
                player.sendMessage(plugin.getMessagesManager().get("search-cancelled"));
                return;
            }

            List<org.bukkit.Material> results = plugin.getRecipeCollector().search(message);
            if (results.isEmpty()) {
                player.sendMessage(plugin.getMessagesManager().get("search-no-results", "<query>", message));
                return;
            }

            plugin.getGuiManager().openRecipeList(player, null, message, 0);
        });
    }
}
