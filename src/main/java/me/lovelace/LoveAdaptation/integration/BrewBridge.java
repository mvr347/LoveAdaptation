package me.lovelace.LoveAdaptation.integration;

import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.lang.reflect.Method;

/**
 * Soft link to LoveBrew's {@code BreweryAPI}: the adaptation elixir is a LoveBrew drink now, and the admin command can hand
 * one out by stars. Reflection only, LoveAdaptation neither builds against nor requires LoveBrew.
 */
public final class BrewBridge {
    private static final String API_CLASS = "dev.lovelace.lovebrew.api.BreweryAPI";

    private BrewBridge() {
    }

    /** LoveBrew recipe id of the elixir of this level (1 or 2). */
    public static String recipeIdFor(int level) {
        return level == 2 ? "adaptation_elixir_ii" : "adaptation_elixir";
    }

    /** Stars 0..5 from a command argument, or -1 when it is not a number in that range. */
    public static int parseStars(String raw) {
        try {
            int stars = Integer.parseInt(raw.trim());
            return stars >= 0 && stars <= 5 ? stars : -1;
        } catch (NumberFormatException | NullPointerException e) {
            return -1;
        }
    }

    /** The LoveBrew drink of this level and quality, or {@code null} when LoveBrew is missing or does not know the recipe. */
    public static ItemStack createElixir(int level, int stars) {
        try {
            Plugin plugin = Bukkit.getPluginManager().getPlugin("LoveBrewing");
            if (plugin == null || !plugin.isEnabled()) return null;
            Class<?> apiClass = Class.forName(API_CLASS, true, plugin.getClass().getClassLoader());
            RegisteredServiceProvider<?> registration = Bukkit.getServicesManager().getRegistration(apiClass);
            if (registration == null) return null;
            Method method = apiClass.getMethod("createBeverageItem", String.class, int.class);
            return (ItemStack) method.invoke(registration.getProvider(), recipeIdFor(level), stars);
        } catch (ReflectiveOperationException | LinkageError e) {
            return null;
        }
    }
}
