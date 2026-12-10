package me.lovelace.LoveAdaptation;

import me.lovelace.LoveAdaptation.commands.LoveAdaptationAdminCommand;
import me.lovelace.LoveAdaptation.commands.LoveAdaptationCommand;
import me.lovelace.LoveAdaptation.config.GuiConfig;
import me.lovelace.LoveAdaptation.database.DatabaseManager;
import me.lovelace.LoveAdaptation.gui.AdaptationMenu;
import me.lovelace.LoveAdaptation.listeners.AdaptationMenuListener;
import me.lovelace.LoveAdaptation.listeners.PlayerListener;
import me.lovelace.LoveAdaptation.managers.PluginManager;
import me.lovelace.LoveAdaptation.placeholders.LoveAdaptationExpansion;
import me.lovelace.LoveAdaptation.tasks.AdaptationTask;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.plugin.java.JavaPlugin;

public class LoveAdaptation extends JavaPlugin {

    private DatabaseManager databaseManager;
    private AdaptationTask adaptationTask;
    private AdaptationMenu adaptationMenu;

    @Override
    public void onEnable() {
        // Apply the bundled style update before any module reads its documents.
        try {
            Class.forName("dev.lovelace.lovecore.gui.GuiStyles")
                    .getMethod("migrate", org.bukkit.plugin.java.JavaPlugin.class).invoke(null, this);
        } catch (java.lang.reflect.InvocationTargetException error) {
            throw new IllegalStateException("Обновление оформления остановлено; проверьте конфиги и резервные копии", error.getCause());
        } catch (ReflectiveOperationException error) {
            getLogger().warning("Оформление не обновлено: обновите LoveCore. Причина: " + error);
        }

        saveDefaultConfig();

        GuiConfig guiConfig = new GuiConfig(this);
        guiConfig.load();
        adaptationMenu = new AdaptationMenu(this, guiConfig);

        // Initialize database manager
        databaseManager = new DatabaseManager(this);
        databaseManager.initialize();

        // Initialize managers
        PluginManager.getInstance().initialize(this);

        // Public API for sibling plugins (LoveBrew elixir, LoveContracts bestiary reward)
        getServer().getServicesManager().register(me.lovelace.LoveAdaptation.api.LoveAdaptationAPI.class,
                new me.lovelace.LoveAdaptation.api.LoveAdaptationAPIImpl(), this, org.bukkit.plugin.ServicePriority.Normal);

        // Register listeners
        getServer().getPluginManager().registerEvents(new PlayerListener(), this);
        getServer().getPluginManager().registerEvents(new AdaptationMenuListener(this), this);
        getServer().getPluginManager().registerEvents(new me.lovelace.LoveAdaptation.bestiary.BestiaryListener(this, PluginManager.getInstance().getBestiaryManager()), this);

        // Register commands
        LoveAdaptationCommand command = new LoveAdaptationCommand(this);
        if (getCommand("loveadaptation") != null) {
            getCommand("loveadaptation").setExecutor(command);
            getCommand("loveadaptation").setTabCompleter(command);
        }

        LoveAdaptationAdminCommand adminCommand = new LoveAdaptationAdminCommand(this);
        if (getCommand("loveadaptationadmin") != null) {
            getCommand("loveadaptationadmin").setExecutor(adminCommand);
            getCommand("loveadaptationadmin").setTabCompleter(adminCommand);
        }

        me.lovelace.LoveAdaptation.commands.BestiaryCommand bestiaryCommand = new me.lovelace.LoveAdaptation.commands.BestiaryCommand(this);
        if (getCommand("bestiary") != null) {
            getCommand("bestiary").setExecutor(bestiaryCommand);
            getCommand("bestiary").setTabCompleter(bestiaryCommand);
        }

        // Register PlaceholderAPI expansion if available
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new LoveAdaptationExpansion(this).register();
            getLogger().info("Registered PlaceholderAPI expansion for LoveAdaptation");
        }

        // Load currently online players (for reload support)
        for (Player player : Bukkit.getOnlinePlayers()) {
            PluginManager.getInstance().getAdaptationManager().loadPlayer(player);
        }

        // Start periodic background tasks
        adaptationTask = new AdaptationTask(this);
        adaptationTask.runTaskTimer(this, AdaptationTask.INTERVAL_TICKS, AdaptationTask.INTERVAL_TICKS);

        getLogger().info("LoveAdaptation v" + getDescription().getVersion() + " has been successfully enabled!");
    }

    @Override
    public void onDisable() {
        HandlerList.unregisterAll(this);
        getServer().getServicesManager().unregisterAll(this);
        if (adaptationTask != null) {
            adaptationTask.cancel();
        }

        if (databaseManager != null) {
            databaseManager.shutdownExecutor();
        }
        if (PluginManager.getInstance().getAdaptationManager() != null) {
            PluginManager.getInstance().getAdaptationManager().clearExternalBuffs();
        }
        // Save all player data synchronously before shutdown
        if (PluginManager.getInstance().getAdaptationManager() != null) {
            PluginManager.getInstance().getAdaptationManager().saveAllPlayersSync();
        }

        getLogger().info("LoveAdaptation has been disabled!");
    }

    public DatabaseManager getDatabaseManager() {
        return databaseManager;
    }

    public AdaptationMenu getAdaptationMenu() {
        return adaptationMenu;
    }
}