package mxps.ivanremoenunlago;

import mxps.ivanremoenunlago.watchers.ManaXPWatcherTask;
import org.bukkit.plugin.java.JavaPlugin;
import dev.aurelium.auraskills.api.AuraSkillsApi;

/**
 * Main plugin class for synchronizing AuraSkills mana with player XP.
 * Clase principal del plugin para sincronizar el mana de AuraSkills con la XP del jugador.
 */
public final class ManaXPSync extends JavaPlugin {

    private AuraSkillsApi auraSkills;

    @Override
    public void onEnable() {
        // Get AuraSkills API
        this.auraSkills = AuraSkillsApi.get();

        // Register listeners
        //getServer().getPluginManager().registerEvents(new XPListener(auraSkills), this);
        //getServer().getPluginManager().registerEvents(new ManaListener(auraSkills), this);
        // Register our PlayerJoin listener to sync mana -> XP on join
        getServer().getPluginManager().registerEvents(new mxps.ivanremoenunlago.listeners.PlayerJoinListener(this), this);

        // Start combined watcher task
        getServer().getScheduler().runTaskTimer(this, new ManaXPWatcherTask(auraSkills), 20L, 10L);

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
}
