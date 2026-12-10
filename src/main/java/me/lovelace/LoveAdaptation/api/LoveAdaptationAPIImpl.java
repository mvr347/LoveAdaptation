package me.lovelace.LoveAdaptation.api;

import me.lovelace.LoveAdaptation.managers.PluginManager;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/** Delegates to the plugin's managers. */
public final class LoveAdaptationAPIImpl implements LoveAdaptationAPI {

    @Override
    public boolean applyPotion(Player player, int level, int durationSeconds) {
        if (player == null) return false;
        return PluginManager.getInstance().getPotionManager().applyAdaptationPotion(player, level, durationSeconds);
    }

    @Override
    public int defaultDurationSeconds(int level) {
        return PluginManager.getInstance().getPotionManager().defaultDurationSeconds(level);
    }

    @Override
    public ItemStack createBestiaryBook(Player player) {
        return PluginManager.getInstance().getBestiaryManager().createBestiaryBook(player);
    }
}
