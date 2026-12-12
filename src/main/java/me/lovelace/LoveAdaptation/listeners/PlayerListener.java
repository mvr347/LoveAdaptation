package me.lovelace.LoveAdaptation.listeners;

import me.lovelace.LoveAdaptation.managers.PluginManager;
import me.lovelace.LoveAdaptation.models.AdaptationData;
import me.lovelace.LoveAdaptation.models.AdaptationType;
import me.lovelace.LoveAdaptation.models.PlayerData;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class PlayerListener implements Listener {

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        PluginManager.getInstance().getAdaptationManager().loadPlayer(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        PluginManager.getInstance().getAdaptationManager().unloadPlayer(event.getPlayer());
        // Prevent travelAccumulator from growing forever with an entry per player who has
        // ever moved on this server - it is never read again once the player is offline.
        travelAccumulator.remove(event.getPlayer().getUniqueId());
    }

    private final java.util.Map<java.util.UUID, Double> travelAccumulator = new java.util.concurrent.ConcurrentHashMap<>();

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        PlayerData data = PluginManager.getInstance().getAdaptationManager().getPlayerData(player.getUniqueId());
        if (data == null)
            return;

        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null)
            return;

        // Calculate travel distance
        if (from.getWorld() != null && from.getWorld().equals(to.getWorld())) {
            double distance = from.distance(to);
            if (distance > 0.05 && distance < 10.0) { // Exclude teleports
                double accumulated = travelAccumulator.getOrDefault(player.getUniqueId(), 0.0) + distance;
                if (accumulated >= 1.0) {
                    long blocks = (long) accumulated;
                    PluginManager.getInstance().getAdaptationManager().addProgress(player, AdaptationType.TRAVEL, blocks);
                    travelAccumulator.put(player.getUniqueId(), accumulated - blocks);
                } else {
                    travelAccumulator.put(player.getUniqueId(), accumulated);
                }
            }
        }

        boolean blockChanged = from.getBlockX() != to.getBlockX() || from.getBlockY() != to.getBlockY() || from.getBlockZ() != to.getBlockZ();
        if (blockChanged) {
            // Water tracking - excludes drowning (remainingAir <= 0, actively taking suffocation
            // damage): a player just holding their breath underwater shouldn't level up "Дельфин",
            // only genuine swimming/diving time.
            if ((player.isInWater() || player.isSwimming()) && player.getRemainingAir() > 0) {
                PluginManager.getInstance().getAdaptationManager().addProgress(player, AdaptationType.WATER, 1);
            }

            // Nether tracking
            if (player.getWorld().getEnvironment() == World.Environment.NETHER) {
                PluginManager.getInstance().getAdaptationManager().addProgress(player, AdaptationType.NETHER, 1);
            }

            // Cave tracking (Y < 32)
            int caveY = PluginManager.getInstance().getPlugin().getConfig().getInt("adaptations.cave.y_threshold", 32);
            if (to.getBlockY() < caveY) {
                PluginManager.getInstance().getAdaptationManager().addProgress(player, AdaptationType.CAVE, 1);
            }

            // Abyss tracking (deep strata near bedrock, any dimension)
            int abyssY = PluginManager.getInstance().getPlugin().getConfig().getInt("adaptations.abyss.y_threshold", -40);
            if (to.getBlockY() < abyssY) {
                PluginManager.getInstance().getAdaptationManager().addProgress(player, AdaptationType.ABYSS, 1);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityPotionEffect(org.bukkit.event.entity.EntityPotionEffectEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (event.getNewEffect() == null || event.getNewEffect().getType() != PotionEffectType.DARKNESS) return;

        PlayerData data = PluginManager.getInstance().getAdaptationManager().getPlayerData(player.getUniqueId());
        if (data == null) return;

        boolean potionActive = data.isPotionActive();
        if (potionActive || data.getCurrentAdaptation() == AdaptationType.ABYSS) {
            AdaptationData abyssData = data.getAdaptationData(AdaptationType.ABYSS);
            boolean isMastery = potionActive || (abyssData != null && abyssData.getProgressPercent() >= 90.0);
            if (isMastery && PluginManager.getInstance().getPlugin().getConfig().getBoolean("adaptations.abyss.darkness_immunity", true)) {
                event.setCancelled(true);
                me.lovelace.LoveAdaptation.utils.Utils.sendActionBar(player, "&8[Страж Бездны] &aТьма не властна над тобой!");
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player))
            return;
        Player player = (Player) event.getEntity();
        PlayerData data = PluginManager.getInstance().getAdaptationManager().getPlayerData(player.getUniqueId());
        if (data == null)
            return;

        AdaptationType active = data.getCurrentAdaptation();
        boolean potionActive = data.isPotionActive();

        // "Боевой закал" отслеживает момент последнего урона (любого, не только от боя) -
        // пассивная регенерация в processCombatPassiveRegen выдаётся только после минуты
        // затишья, так что метку нужно обновлять здесь безусловно.
        PluginManager.getInstance().getAdaptationManager().recordDamageTaken(player.getUniqueId());

        if (event.getCause() == EntityDamageEvent.DamageCause.FALL) {
            // Height adaptation fall damage reduction
            PluginManager.getInstance().getAdaptationManager().addProgress(player, AdaptationType.HEIGHT, 1);

            if (potionActive || active == AdaptationType.HEIGHT) {
                AdaptationData heightData = data.getAdaptationData(AdaptationType.HEIGHT);
                boolean isMastery = potionActive || (heightData != null && heightData.getProgressPercent() >= 90.0);
                double reduction = isMastery
                        ? PluginManager.getInstance().getPlugin().getConfig()
                                .getDouble("adaptations.height.fall_damage_reduction_bonus", 0.7)
                        : PluginManager.getInstance().getPlugin().getConfig()
                                .getDouble("adaptations.height.fall_damage_reduction_base", 0.5);

                event.setDamage(event.getDamage() * (1.0 - reduction));

                if (isMastery) {
                    player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 40, 0, false, false));
                }
            }
        }

        // Nether adaptation fire/lava damage reduction
        if (event.getCause() == EntityDamageEvent.DamageCause.FIRE ||
                event.getCause() == EntityDamageEvent.DamageCause.FIRE_TICK ||
                event.getCause() == EntityDamageEvent.DamageCause.LAVA) {

            if (potionActive || active == AdaptationType.NETHER) {
                AdaptationData netherData = data.getAdaptationData(AdaptationType.NETHER);
                boolean isMastery = potionActive || (netherData != null && netherData.getProgressPercent() >= 90.0);
                double reduction = isMastery
                        ? PluginManager.getInstance().getPlugin().getConfig()
                                .getDouble("adaptations.nether.fire_damage_reduction_bonus", 0.5)
                        : PluginManager.getInstance().getPlugin().getConfig()
                                .getDouble("adaptations.nether.fire_damage_reduction_base", 0.4);

                event.setDamage(event.getDamage() * (1.0 - reduction));
            }
        }
    }


    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player))
            return;
        Player player = (Player) event.getEntity();
        PlayerData data = PluginManager.getInstance().getAdaptationManager().getPlayerData(player.getUniqueId());
        if (data == null)
            return;

        Entity damager = event.getDamager();
        if (damager instanceof org.bukkit.entity.Projectile) {
            org.bukkit.projectiles.ProjectileSource shooter = ((org.bukkit.entity.Projectile) damager).getShooter();
            if (shooter instanceof Entity) {
                damager = (Entity) shooter;
            }
        }

        if (damager instanceof Monster || damager instanceof Player) {
            long damageTaken = (long) event.getFinalDamage();
            // Регенерация за удар убрана - "Боевой закал" теперь лечит понемногу и не постоянно,
            // только после минуты без урона (см. AdaptationManager#processCombatPassiveRegen).
            PluginManager.getInstance().getAdaptationManager().addProgress(player, AdaptationType.COMBAT, damageTaken);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        if (!(event.getEntity() instanceof Player))
            return;
        Player player = (Player) event.getEntity();
        PlayerData data = PluginManager.getInstance().getAdaptationManager().getPlayerData(player.getUniqueId());
        if (data == null)
            return;

        // Apply hunger reduction for TRAVEL or WATER adaptation
        boolean potionActive = data.isPotionActive();
        AdaptationType active = data.getCurrentAdaptation();

        if (event.getFoodLevel() < player.getFoodLevel()) { // Hunger decreasing
            double modifier = 1.0;

            // The potion switches EVERY adaptation on at mastery, so both hunger rules apply and the stronger one wins
            // (before, the TRAVEL branch shadowed WATER and the potion never gave the water saving).
            org.bukkit.configuration.file.FileConfiguration cfg = PluginManager.getInstance().getPlugin().getConfig();
            if (potionActive || active == AdaptationType.TRAVEL) {
                AdaptationData travelData = data.getAdaptationData(AdaptationType.TRAVEL);
                boolean isMastery = potionActive || (travelData != null && travelData.getProgressPercent() >= 90.0);
                modifier = isMastery
                        ? cfg.getDouble("adaptations.travel.hunger_modifier_bonus", 0.5)
                        : cfg.getDouble("adaptations.travel.hunger_modifier_base", 0.7);
            }
            if (potionActive || active == AdaptationType.WATER) {
                AdaptationData waterData = data.getAdaptationData(AdaptationType.WATER);
                boolean isMastery = potionActive || (waterData != null && waterData.getProgressPercent() >= 90.0);
                if (isMastery) {
                    modifier = Math.min(modifier, cfg.getDouble("adaptations.water.hunger_modifier_bonus", 0.9));
                }
            }

            if (modifier < 1.0) {
                int loss = player.getFoodLevel() - event.getFoodLevel();
                int reducedLoss = (int) Math.round(loss * modifier);
                event.setFoodLevel(player.getFoodLevel() - reducedLoss);
            }
        }
    }

    @EventHandler
    public void onItemConsume(PlayerItemConsumeEvent event) {
        if (PluginManager.getInstance().getPotionManager().isAdaptationPotion(event.getItem())) {
            int level = PluginManager.getInstance().getPotionManager().getPotionLevel(event.getItem());
            PluginManager.getInstance().getPotionManager().applyAdaptationPotion(event.getPlayer(), level);
        }
    }
}