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

import java.util.UUID;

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
        final UUID uuid = player.getUniqueId();

        // Marca que vamos a sincronizar este jugador para que el watcher lo ignore
        plugin.startPlayerSync(uuid);

        // Parámetros ajustables (valores por defecto razonables)
        final int maxAttempts = 10; // más intentos pero más rápidos
        final long period = 2L; // 2 ticks (~100ms) entre intentos - primer intento tras ~500ms (10 ticks)
        final long initialDelay = 5L; // Primer intento tras 5 ticks (~250ms)

        new BukkitRunnable() {
            int attempts = 0;
            int initialXP = -1; // Guardar XP inicial al primer intento

            private void finishAndCancel() {
                // Liberar bloqueo antes de cancelar
                plugin.endPlayerSync(uuid);
                cancel();
            }

            @Override
            public void run() {
                attempts++;

                if (!player.isOnline()) {
                    finishAndCancel();
                    return;
                }

                if (auraApi == null) {
                    plugin.getLogger().warning("[MXPS] AuraSkills API no disponible al sincronizar " + player.getName() + " (intento " + attempts + ")");
                    if (attempts >= maxAttempts) finishAndCancel();
                    return;
                }

                SkillsUser user = auraApi.getUser(player.getUniqueId());
                if (user == null) {
                    plugin.getLogger().fine("[MXPS] SkillsUser aún no disponible para " + player.getName() + " (intento " + attempts + ")");
                    if (attempts >= maxAttempts) finishAndCancel();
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
                        finishAndCancel();
                    }
                    return;
                }

                double mana = user.getMana();
                if (mana < 0) mana = 0;
                int manaAsXp = (int) Math.round(mana);

                int currentXP = XPUtils.getTotalExperience(player);

                // En el primer intento, guardar XP inicial para detectar ganancias
                if (initialXP == -1) {
                    initialXP = currentXP;
                }

                plugin.getLogger().fine("[MXPS] intento " + attempts + " - " + player.getName() + ": mana=" + mana + ", currentTotalXP=" + currentXP + ", targetXP=" + manaAsXp);

                // Calcular XP ganada desde el primer intento
                int xpGained = currentXP - initialXP;
                int finalXP = manaAsXp + xpGained; // Mana + XP que ganó durante sincronización

                if (currentXP != finalXP) {
                    plugin.getLogger().info("[MXPS] Sincronizando XP desde Mana para " + player.getName() + " -> " + finalXP + " (intento " + attempts + ")" + (xpGained > 0 ? " [+XP: " + xpGained + "]" : ""));
                    XPUtils.setPlayerExperience(player, finalXP);

                    // Verificación inmediata en el siguiente tick por si otro plugin sobrescribe en el mismo tick
                    Bukkit.getScheduler().runTask(plugin, () -> {
                        if (!player.isOnline()) return;
                        int afterXP = XPUtils.getTotalExperience(player);
                        if (afterXP == finalXP) {
                            plugin.getLogger().fine("[MXPS] Verificación: XP correctamente sincronizada para " + player.getName());
                            finishAndCancel();
                        } else {
                            plugin.getLogger().fine("[MXPS] Verificación: XP aún no igual a target (tiene=" + afterXP + ", espera=" + finalXP + ") para " + player.getName());
                        }
                    });

                } else {
                    // Ya está sincronizado
                    finishAndCancel();
                }

                if (attempts >= maxAttempts) {
                    plugin.getLogger().warning("[MXPS] No se pudo sincronizar completamente XP desde Mana para " + player.getName() + " tras " + attempts + " intentos.");
                    finishAndCancel();
                }
            }
        }.runTaskTimer(plugin, initialDelay, period);

        // Reintento final por si AuraSkills actualiza más tarde; 50L ≈ 2.5s
        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            try {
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
            } finally {
                // Asegurar desbloqueo pase lo que pase
                plugin.endPlayerSync(uuid);
            }
        }, 50L);
    }
}
