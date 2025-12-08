package mxps.ivanremoenunlago.watchers;

import dev.aurelium.auraskills.api.AuraSkillsApi;
import dev.aurelium.auraskills.api.user.SkillsUser;
import mxps.ivanremoenunlago.utils.XPUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

/**
 * Watcher that syncs AuraSkills mana -> Minecraft XP.
 */
public class ManaWatcherTask implements Runnable {

    private final AuraSkillsApi api;
    private final Map<Player, Double> lastMana = new HashMap<>();

    public ManaWatcherTask(AuraSkillsApi api) {
        this.api = api;
    }

    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            SkillsUser user = api.getUser(player.getUniqueId());
            double mana = user.getMana();
            double oldMana = lastMana.getOrDefault(player, -1.0);

            // Only sync if mana changed significantly
            if (mana != oldMana) {
                int manaInt = (int) mana;

                // XP is source of truth; only apply if different
                if (XPUtils.getTotalExperience(player) != manaInt) {
                    XPUtils.setPlayerExperience(player, manaInt);
                }

                lastMana.put(player, mana);
            }
        }
    }
}
