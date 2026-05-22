package mxps.ivanremoenunlago.watchers;

import dev.aurelium.auraskills.api.AuraSkillsApi;
import dev.aurelium.auraskills.api.user.SkillsUser;
import mxps.ivanremoenunlago.ManaXPSync;
import mxps.ivanremoenunlago.utils.XPUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Periodic task that synchronizes XP <-> Mana using a "change-based" system.
 */
public class ManaXPWatcherTask implements Runnable {

    private final AuraSkillsApi api;
    private final ManaXPSync plugin;

    // Use UUID instead of Player as key
    private final Map<UUID, Integer> lastXP = new HashMap<>();
    private final Map<UUID, Integer> lastMana = new HashMap<>();

    public ManaXPWatcherTask(AuraSkillsApi api, ManaXPSync plugin) {
        this.api = api;
        this.plugin = plugin;
    }

    @Override
    public void run() {

        for (Player player : Bukkit.getOnlinePlayers()) {

            UUID id = player.getUniqueId();

            // Si el jugador está siendo sincronizado por el listener, saltarlo
            if (plugin != null && plugin.isPlayerSyncing(id)) {
                Bukkit.getLogger().fine("[MXPS] [Watcher] Saltando sincronización del watcher para " + player.getName() + " (join en progreso)");
                continue;
            }

            SkillsUser user = api.getUser(id);

            int currentXP = XPUtils.getTotalExperience(player);
            int currentMana = (int) user.getMana();

            // FIRST TICK INITIALIZATION
            if (!lastXP.containsKey(id) || !lastMana.containsKey(id)) {
                lastXP.put(id, currentXP);
                lastMana.put(id, currentMana);
                //Bukkit.getLogger().info("[MXPS] First tick for " + player.getName() + ". Cache initialized.");
                continue;
            }

            int oldXP = lastXP.get(id);
            int oldMana = lastMana.get(id);

            // Calculate changes
            int xpChange = currentXP - oldXP;
            int manaChange = currentMana - oldMana;

            // If nothing changed, skip
            if (xpChange == 0 && manaChange == 0) {
                continue;
            }

            // Combined change
            int changeAmount = xpChange + manaChange;

            // Apply change to previous XP value
            int newValue = oldXP + changeAmount;

            // Sync XP
            if (currentXP != newValue) {
                XPUtils.setPlayerExperience(player, newValue);
            }

            // Sync Mana
            if (currentMana != newValue) {
                user.setMana(newValue);
            }

            // Update cache ONLY AFTER syncing
            lastXP.put(id, newValue);
            lastMana.put(id, newValue);
        }
    }
}
