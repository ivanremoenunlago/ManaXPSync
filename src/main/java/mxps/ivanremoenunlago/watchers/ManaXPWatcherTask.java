package mxps.ivanremoenunlago.watchers;

import dev.aurelium.auraskills.api.AuraSkillsApi;
import dev.aurelium.auraskills.api.user.SkillsUser;
import mxps.ivanremoenunlago.utils.XPUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Periodic task that synchronizes XP <-> Mana using a "change-based" system.
 *
 * XP and Mana changes are compared to their previous values.
 * The combined change determines the final adjustment.
 *
 * Example:
 *  - XP decreases by 5
 *  - Mana increases by 4
 *  => Combined change = -1
 *  => XP and Mana both decrease by 1
 */
public class ManaXPWatcherTask implements Runnable {

    private final AuraSkillsApi api;

    // Use UUID instead of Player as key
    private final Map<UUID, Integer> lastXP = new HashMap<>();
    private final Map<UUID, Integer> lastMana = new HashMap<>();

    // Control de ticks desde que el jugador entró (Inmunidad de 1.5 segundos)
    private final Map<UUID, Integer> ticksSinceJoin = new HashMap<>();
    private static final int SAFETY_TICKS = 30; // 30 ticks = 1.5 segundos (corriendo a 20 ticks/s)

    public ManaXPWatcherTask(AuraSkillsApi api) {
        this.api = api;
    }

    @Override
    public void run() {
        // Limpieza automática para evitar fugas de memoria si los jugadores se desconectan
        ticksSinceJoin.keySet().removeIf(id -> Bukkit.getPlayer(id) == null);
        lastXP.keySet().removeIf(id -> Bukkit.getPlayer(id) == null);
        lastMana.keySet().removeIf(id -> Bukkit.getPlayer(id) == null);

        for (Player player : Bukkit.getOnlinePlayers()) {

            UUID id = player.getUniqueId();

            // --- SISTEMA DE SEGURIDAD POST-LOGIN ---
            int currentTicks = ticksSinceJoin.getOrDefault(id, 0);

            if (currentTicks < SAFETY_TICKS) {
                // Como esta tarea corre cada 10 ticks, sumamos 10 al contador
                ticksSinceJoin.put(id, currentTicks + 10);

                // Limpiamos rastros del caché viejo mientras esté en el periodo de espera
                lastXP.remove(id);
                lastMana.remove(id);

                // Log de depuración para el periodo de seguridad
                //Bukkit.getLogger().info("[MXPS] " + player.getName() + " en periodo de seguridad (" + (currentTicks + 10) + "/" + SAFETY_TICKS + " ticks). Saltando.");
                continue;
            }
            // ----------------------------------------

            SkillsUser user = api.getUser(id);
            if (user == null) continue;

            int currentXP = XPUtils.getTotalExperience(player);
            int currentMana = (int) user.getMana();

            // FIRST TICK INITIALIZATION (Ocurrirá en el primer ciclo tras pasar la inmunidad)
            if (!lastXP.containsKey(id) || !lastMana.containsKey(id)) {
                lastXP.put(id, currentXP);
                lastMana.put(id, currentMana);
                //Bukkit.getLogger().info("[MXPS] First tick for " + player.getName() + ". Cache initialized.");
                continue;
            }

            int oldXP = lastXP.get(id);
            int oldMana = lastMana.get(id);

            // Log current state
            //Bukkit.getLogger().info("[MXPS] Checking " + player.getName());
            //Bukkit.getLogger().info("[MXPS] XP old=" + oldXP + " current=" + currentXP);
            //Bukkit.getLogger().info("[MXPS] Mana old=" + oldMana + " current=" + currentMana);

            // Calculate changes
            int xpChange = currentXP - oldXP;
            int manaChange = currentMana - oldMana;

            //Bukkit.getLogger().info("[MXPS] XP change=" + xpChange);
            //Bukkit.getLogger().info("[MXPS] Mana change=" + manaChange);

            // If nothing changed, skip
            if (xpChange == 0 && manaChange == 0) {
                //Bukkit.getLogger().info("[MXPS] No changes detected. Skipping.");
                continue;
            }

            // Combined change
            int changeAmount = xpChange + manaChange;
            //Bukkit.getLogger().info("[MXPS] Combined changeAmount=" + changeAmount);

            // Apply change to previous XP value
            int newValue = oldXP + changeAmount;
            //Bukkit.getLogger().info("[MXPS] New synchronized value=" + newValue);

            // Sync XP
            if (currentXP != newValue) {
                //Bukkit.getLogger().info("[MXPS] Updating XP -> " + newValue);
                XPUtils.setPlayerExperience(player, newValue);
            }

            // Sync Mana
            if (currentMana != newValue) {
                //Bukkit.getLogger().info("[MXPS] Updating Mana -> " + newValue);
                user.setMana(newValue);
            }

            // Update cache ONLY AFTER syncing
            lastXP.put(id, newValue);
            lastMana.put(id, newValue);

            //Bukkit.getLogger().info("[MXPS] Cache updated for " + player.getName());
        }
    }
}