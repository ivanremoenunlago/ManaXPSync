package mxps.ivanremoenunlago.utils;

import org.bukkit.entity.Player;

/**
 * Utility class for XP and level calculations.
 * Clase utilitaria para cálculos de XP y niveles.
 */
public class XPUtils {

    /**
     * Calculates the XP needed for the next level.
     * Calcula la XP necesaria para subir al siguiente nivel.
     */
    public static int getExpAtLevel(int level) {
        if (level <= 15) return 2 * level + 7;
        if (level <= 30) return 5 * level - 38;
        return 9 * level - 158;
    }

    /**
     * Gets total XP of the player combining level and progress.
     * Obtiene la XP total del jugador combinando nivel y progreso.
     */
    public static int getTotalExperience(Player player) {
        int exp = Math.round(player.getExp() * player.getExpToLevel());
        int level = player.getLevel();

        int total = 0;
        for (int i = 0; i < level; i++) {
            total += getExpAtLevel(i);
        }
        return total + exp;
    }

    /**
     * Calculates level and remaining XP from a total XP value.
     * Calcula el nivel y XP restante a partir de una XP total.
     */
    public static int[] getLevelAndProgress(int totalXP) {
        int level = 0;
        while (totalXP >= getExpAtLevel(level)) {
            totalXP -= getExpAtLevel(level);
            level++;
        }
        return new int[]{level, totalXP}; // [level, remaining XP]
    }

    /**
     * Sets the player's XP and level according to a total XP value.
     * Actualiza la XP y nivel del jugador según el valor total de XP.
     */
    public static void setPlayerExperience(Player player, int xp) {

        // Evitar valores negativos que rompen Bukkit
        if (xp < 0) xp = 0;

        player.setExp(0);
        player.setLevel(0);
        player.setTotalExperience(0);

        int level = 0;
        int remaining = xp;

        while (remaining >= getExpAtLevel(level)) {
            remaining -= getExpAtLevel(level);
            level++;
        }

        player.setLevel(level);

        int xpForNext = getExpAtLevel(level);
        if (xpForNext > 0) {

            float progress = (float) remaining / (float) xpForNext;

            // Bukkit exige 0.0–1.0
            if (Float.isNaN(progress) || progress < 0f) progress = 0f;
            if (progress > 1f) progress = 1f;

            player.setExp(progress);
        }

        player.setTotalExperience(xp);
    }

}
