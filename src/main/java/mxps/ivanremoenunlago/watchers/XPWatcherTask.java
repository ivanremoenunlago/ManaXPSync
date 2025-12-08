package mxps.ivanremoenunlago.watchers;

import dev.aurelium.auraskills.api.AuraSkillsApi;
import dev.aurelium.auraskills.api.user.SkillsUser;
import mxps.ivanremoenunlago.utils.XPUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

/**
 * Watcher that syncs Minecraft XP -> AuraSkills mana.
 */
public class XPWatcherTask implements Runnable {

    private final AuraSkillsApi api;
    private final Map<Player, Integer> lastXP = new HashMap<>();

    public XPWatcherTask(AuraSkillsApi api) {
        this.api = api;
    }

    @Override
    public void run() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            int totalXP = XPUtils.getTotalExperience(player);
            int oldXP = lastXP.getOrDefault(player, -1);

            if (totalXP != oldXP) {
                SkillsUser user = api.getUser(player.getUniqueId());
                user.setMana(totalXP);
                lastXP.put(player, totalXP);
            }
        }
    }
}
