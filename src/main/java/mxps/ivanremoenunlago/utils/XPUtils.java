package mxps.ivanremoenunlago.utils;

import org.bukkit.entity.Player;

/**
 * Clase utilitaria para cálculos de XP y niveles.
 * Utility class for XP and level calculations.
 */
public class XPUtils {

    /**
     * Calcula la cantidad de XP necesaria para subir al siguiente nivel.
     * Calculates the amount of XP needed to reach the next level.
     */
    public static int getExpAtLevel(int level) {
        if (level <= 15) return 2 * level + 7;
        if (level <= 30) return 5 * level - 38;
        return 9 * level - 158;
    }

    /**
     * Obtiene la XP total del jugador combinando nivel y progreso de XP.
     * Gets the player's total XP combining level and XP progress.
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
     * Calcula el nivel y la fracción de XP para un total de XP dado.
     * Calculates the level and fractional XP progress for a given total XP.
     */
    public static int[] getLevelAndProgress(int totalXP) {
        int level = 0;
        while (totalXP >= getExpAtLevel(level)) {
            totalXP -= getExpAtLevel(level);
            level++;
        }
        return new int[]{level, totalXP}; // [level, remaining XP]
    }
}
