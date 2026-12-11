package me.lovelace.LoveAdaptation.api;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

/**
 * Small public surface of LoveAdaptation for sibling plugins (LoveBrew drinks the adaptation elixir,
 * LoveContracts hands out the Field Bestiary). Registered in the Bukkit {@code ServicesManager}; sibling plugins
 * soft-depend on LoveAdaptation and call it by reflection, so none of them needs it on the class path.
 * Main thread only.
 */
public interface LoveAdaptationAPI {

    /**
     * Switches every adaptation on for the player for a limited time, like drinking an adaptation potion.
     *
     * @param level           1 for the plain elixir, 2 for the strengthened one (only changes the label shown to the player)
     * @param durationSeconds how long the effect lasts; a non-positive value uses the configured default of that level
     * @return {@code false} when the player's data is not loaded yet, nothing was applied
     */
    boolean applyPotion(Player player, int level, int durationSeconds);

    /** The configured default duration of the legacy potion of this level (seconds). */
    int defaultDurationSeconds(int level);

    /** A fresh Field Bestiary book for the player (never {@code null}). */
    ItemStack createBestiaryBook(Player player);
}
