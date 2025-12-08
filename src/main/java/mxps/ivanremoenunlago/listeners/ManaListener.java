package mxps.ivanremoenunlago.listeners;

import dev.aurelium.auraskills.api.AuraSkillsApi;
import dev.aurelium.auraskills.api.event.mana.ManaAbilityActivateEvent;
import dev.aurelium.auraskills.api.event.mana.ManaRegenerateEvent;
import dev.aurelium.auraskills.api.user.SkillsUser;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import static mxps.ivanremoenunlago.utils.XPUtils.getExpAtLevel;
import static mxps.ivanremoenunlago.utils.XPUtils.setPlayerExperience;

/**
 * Listener encargado de sincronizar el Mana de AuraSkills con la XP del jugador.
 *
 * Listener responsible for syncing AuraSkills Mana with the player's XP.
 */
public class ManaListener implements Listener {

    private final AuraSkillsApi auraSkills;

    /**
     * Constructor del listener, recibe la instancia de AuraSkillsApi.
     * Constructor of the listener, receives the AuraSkillsApi instance.
     */
    public ManaListener(AuraSkillsApi auraSkills) {
        this.auraSkills = auraSkills;
    }

    /**
     * Evento que se dispara cuando el jugador regenera mana naturalmente.
     * Event triggered when the player naturally regenerates mana.
     */
    @EventHandler
    public void onManaRegen(ManaRegenerateEvent event) {
        syncXP(event.getPlayer());
    }

    /**
     * Evento que se dispara cuando el jugador activa una habilidad de mana (gasta mana).
     * Event triggered when the player activates a mana ability (spends mana).
     */
    @EventHandler
    public void onManaAbility(ManaAbilityActivateEvent event) {
        syncXP(event.getPlayer());
    }

    /**
     * Sincroniza la XP del jugador con su mana actual.
     * Syncs the player's XP with their current mana.
     */
    private void syncXP(Player player) {
        SkillsUser user = auraSkills.getUser(player.getUniqueId());
        int mana = (int) user.getMana();
        setPlayerExperience(player, mana);
    }





}
