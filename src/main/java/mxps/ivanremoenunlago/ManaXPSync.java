package mxps.ivanremoenunlago;

import mxps.ivanremoenunlago.listeners.ManaListener;
import mxps.ivanremoenunlago.listeners.XPListener;
import org.bukkit.plugin.java.JavaPlugin;
import dev.aurelium.auraskills.api.AuraSkillsApi;

public final class ManaXPSync extends JavaPlugin {

    private AuraSkillsApi auraSkills;

    @Override
    public void onEnable() {

        // Obtener API de AuraSkills
        this.auraSkills = AuraSkillsApi.get();

        // Registrar listener
        getServer().getPluginManager().registerEvents(new XPListener(auraSkills), this);
        getServer().getPluginManager().registerEvents(new ManaListener(auraSkills), this);

        getLogger().info("ManaXPSync iniciado y sincronizando Mana <-> XP.");
    }

    @Override
    public void onDisable() {
        getLogger().info("ManaXPSync detenido.");
    }

    public AuraSkillsApi getAuraSkillsApi() {
        return auraSkills;
    }
}
