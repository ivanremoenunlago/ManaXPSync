package mxps.ivanremoenunlago;

import mxps.ivanremoenunlago.watchers.ManaXPWatcherTask;
import org.bukkit.plugin.java.JavaPlugin;
import dev.aurelium.auraskills.api.AuraSkillsApi;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Main plugin class for synchronizing AuraSkills mana with player XP.
 * Clase principal del plugin para sincronizar el mana de AuraSkills con la XP del jugador.
 */
public final class ManaXPSync extends JavaPlugin {

    private AuraSkillsApi auraSkills;

    // Set concurrente de jugadores que están siendo sincronizados por el listener
    private final Set<UUID> syncingPlayers = ConcurrentHashMap.newKeySet();

    @Override
    public void onEnable() {
        // Get AuraSkills API
        this.auraSkills = AuraSkillsApi.get();

        // Register listeners
        //getServer().getPluginManager().registerEvents(new XPListener(auraSkills), this);
        //getServer().getPluginManager().registerEvents(new ManaListener(auraSkills), this);
        // Register our PlayerJoin listener to sync mana -> XP on join
        getServer().getPluginManager().registerEvents(new mxps.ivanremoenunlago.listeners.PlayerJoinListener(this), this);

        // Start combined watcher task (pass plugin reference so it can skip players locked by join)
        getServer().getScheduler().runTaskTimer(this, new ManaXPWatcherTask(auraSkills, this), 20L, 10L);

        getLogger().info("ManaXPSync enabled and synchronizing Mana <-> XP.");
    }

    @Override
    public void onDisable() {
        getLogger().info("ManaXPSync disabled.");
    }

    /**
     * Returns the AuraSkills API instance.
     * Devuelve la instancia de la API de AuraSkills.
     */
    public AuraSkillsApi getAuraSkillsApi() {
        return auraSkills;
    }

    // --- Sync lock API for listeners and watcher ---

    public void startPlayerSync(UUID player) {
        syncingPlayers.add(player);
    }

    public void endPlayerSync(UUID player) {
        syncingPlayers.remove(player);
    }

    public boolean isPlayerSyncing(UUID player) {
        return syncingPlayers.contains(player);
    }
}
