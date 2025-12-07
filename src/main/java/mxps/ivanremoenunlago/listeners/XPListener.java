package mxps.ivanremoenunlago.listeners;

import dev.aurelium.auraskills.api.AuraSkillsApi;
import dev.aurelium.auraskills.api.user.SkillsUser;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerExpChangeEvent;
import org.bukkit.event.player.PlayerLevelChangeEvent;

import static mxps.ivanremoenunlago.utils.XPUtils.getTotalExperience;

/**
 * Listener encargado de sincronizar la XP del jugador con su Mana en AuraSkills.
 *
 * Listener responsible for syncing the player's XP with their Mana in AuraSkills.
 */
public class XPListener implements Listener {

    private final AuraSkillsApi auraSkills;

    /**
     * Constructor del listener, recibe la instancia de AuraSkillsApi.
     * Constructor of the listener, receives the AuraSkillsApi instance.
     */
    public XPListener(AuraSkillsApi auraSkills) {
        this.auraSkills = auraSkills;
    }

    /**
     * Evento que se dispara cuando el jugador gana experiencia.
     * Event triggered when the player gains experience.
     */
    @EventHandler
    public void onExpChange(PlayerExpChangeEvent event) {
        Player player = event.getPlayer();
        SkillsUser user = auraSkills.getUser(player.getUniqueId());

        int totalXP = getTotalExperience(player);
        // Actualiza el mana del jugador según su XP total
        // Update player's mana based on their total XP
        user.setMana(totalXP);
    }

    /**
     * Evento que se dispara cuando el nivel del jugador cambia.
     * Event triggered when the player's level changes.
     */
    @EventHandler
    public void onLevelChange(PlayerLevelChangeEvent event) {
        Player player = event.getPlayer();
        SkillsUser user = auraSkills.getUser(player.getUniqueId());

        int totalXP = getTotalExperience(player);
        // Actualiza el mana del jugador según su XP total
        // Update player's mana based on their total XP
        user.setMana(totalXP);
    }

    /**
     * Calcula la XP total del jugador combinando nivel y progreso de XP.
     * Calculates the player's total XP combining level and XP progress.
     */

}
