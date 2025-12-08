package mxps.ivanremoenunlago.watchers;

import dev.aurelium.auraskills.api.AuraSkillsApi;
import dev.aurelium.auraskills.api.user.SkillsUser;
import mxps.ivanremoenunlago.utils.XPUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

/**
 * Task that synchronizes XP <-> Mana periodically.
 * If both change at the same time, the highest value wins.
 *
 * Tarea que sincroniza XP <-> Mana periódicamente.
 * Si ambos cambian a la vez, gana el valor más alto.
 */
public class ManaXPWatcherTask implements Runnable {

    private final AuraSkillsApi api;
    private final Map<Player, Integer> lastXP = new HashMap<>();
    private final Map<Player, Integer> lastMana = new HashMap<>();

    public ManaXPWatcherTask(AuraSkillsApi api) {
        this.api = api;
    }

    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {

            SkillsUser user = api.getUser(player.getUniqueId());

            int currentXP = XPUtils.getTotalExperience(player);
            int currentMana = (int) user.getMana();

            int oldXP = lastXP.getOrDefault(player, -1);
            int oldMana = lastMana.getOrDefault(player, -1);

            boolean xpChanged = (currentXP != oldXP);
            boolean manaChanged = (currentMana != oldMana);

            // If nothing changed, skip
            if (!xpChanged && !manaChanged) continue;

            // Priority rule: highest value wins
            int finalValue = Math.max(currentXP, currentMana);

            // Sync XP if needed
            if (currentXP != finalValue) {
                XPUtils.setPlayerExperience(player, finalValue);
            }

            // Sync Mana if needed
            if (currentMana != finalValue) {
                user.setMana(finalValue);
            }

            // Update cache
            lastXP.put(player, finalValue);
            lastMana.put(player, finalValue);
        }
    }
}
