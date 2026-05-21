package mxps.ivanremoenunlago.listeners;

import dev.aurelium.auraskills.api.AuraSkillsApi;
import dev.aurelium.auraskills.api.user.SkillsUser;
import mxps.ivanremoenunlago.ManaXPSync;
import mxps.ivanremoenunlago.utils.XPUtils;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * Listener que sincroniza el mana a XP cuando el jugador entra al servidor.
 * Usa directamente user.isLoaded() (disponible en la interfaz SkillsUser) para
 * comprobar si los datos del jugador están inicializados.
 */
public class PlayerJoinListener implements Listener {

    private final ManaXPSync plugin;
    private final AuraSkillsApi auraApi;

    public PlayerJoinListener(ManaXPSync plugin) {
        this.plugin = plugin;
        this.auraApi = plugin.getAuraSkillsApi();
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        final Player player = event.getPlayer();

        // Parámetros ajustables (valores por defecto razonables)
        final int maxAttempts = 12; // aumentar reintentos cortos
        final long period = 2L; // 2 ticks (~100ms) entre intentos - primer intento tras ~100ms

        new BukkitRunnable() {
            int attempts = 0;

            @Override
            public void run() {
                attempts++;

                if (!player.isOnline()) {
                    cancel();
                    return;
                }

                if (auraApi == null) {
                    plugin.getLogger().warning("[MXPS] AuraSkills API no disponible al sincronizar " + player.getName() + " (intento " + attempts + ")");
                    if (attempts >= maxAttempts) cancel();
                    return;
                }

                SkillsUser user = auraApi.getUser(player.getUniqueId());
                if (user == null) {
                    plugin.getLogger().fine("[MXPS] SkillsUser aún no disponible para " + player.getName() + " (intento " + attempts + ")");
                    if (attempts >= maxAttempts) cancel();
                    return;
                }

                // Comprobación directa: la interfaz SkillsUser expone isLoaded()
                boolean loaded;
                try {
                    loaded = user.isLoaded();
                } catch (Throwable t) {
                    // Muy improbable dado que isLoaded está en la interfaz, pero por seguridad
                    plugin.getLogger().info("[MXPS] isLoaded() lanzó excepción para " + player.getName() + ": " + t.getMessage());
                    loaded = false;
                }

                if (!loaded) {
                    plugin.getLogger().fine("[MXPS] SkillsUser aún no inicializado para " + player.getName() + " (intento " + attempts + ")");
                    if (attempts >= maxAttempts) {
                        plugin.getLogger().warning("[MXPS] SkillsUser nunca inicializó correctamente para " + player.getName() + " tras " + attempts + " intentos.");
                        cancel();
                    }
                    return;
                }

                double mana = user.getMana();
                if (mana < 0) mana = 0;
                int manaAsXp = (int) Math.round(mana);

                int currentXP = XPUtils.getTotalExperience(player);

                plugin.getLogger().fine("[MXPS] intento " + attempts + " - " + player.getName() + ": mana=" + mana + ", currentTotalXP=" + currentXP + ", targetXP=" + manaAsXp);

                if (currentXP != manaAsXp) {
                    plugin.getLogger().info("[MXPS] Sincronizando XP desde Mana para " + player.getName() + " -> " + manaAsXp + " (intento " + attempts + ")");
                    XPUtils.setPlayerExperience(player, manaAsXp);

                    // Verificación inmediata en el siguiente tick por si otro plugin sobrescribe en el mismo tick
                    Bukkit.getScheduler().runTask(plugin, () -> {
                        if (!player.isOnline()) return;
                        int afterXP = XPUtils.getTotalExperience(player);
                        if (afterXP == manaAsXp) {
                            plugin.getLogger().fine("[MXPS] Verificación: XP correctamente sincronizada para " + player.getName());
                            cancel();
                        } else {
                            plugin.getLogger().fine("[MXPS] Verificación: XP aún no igual a target (tiene=" + afterXP + ", espera=" + manaAsXp + ") para " + player.getName());
                        }
                    });

                } else {
                    // Ya está sincronizado
                    cancel();
                }

                if (attempts >= maxAttempts) {
                    plugin.getLogger().warning("[MXPS] No se pudo sincronizar completamente XP desde Mana para " + player.getName() + " tras " + attempts + " intentos.");
                    cancel();
                }
            }
        }.runTaskTimer(plugin, period, period);

        // Reintento final por si AuraSkills actualiza más tarde; 40L ≈ 2s
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) return;
            if (auraApi == null) return;
            SkillsUser user = auraApi.getUser(player.getUniqueId());
            if (user == null) return;
            double mana = user.getMana();
            if (mana < 0) mana = 0;
            int manaAsXp = (int) Math.round(mana);
            int currentXP = XPUtils.getTotalExperience(player);
            plugin.getLogger().fine("[MXPS] Reintento final - " + player.getName() + ": mana=" + mana + ", currentTotalXP=" + currentXP + ", targetXP=" + manaAsXp);
            if (currentXP != manaAsXp) {
                plugin.getLogger().info("[MXPS] Reintento final: sincronizando XP desde Mana para " + player.getName() + " -> " + manaAsXp);
                XPUtils.setPlayerExperience(player, manaAsXp);
            }
        }, 40L);
    }
}
