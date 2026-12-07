package com.frymaker.game;

import com.frymaker.customers.QueueRules;
import com.frymaker.stations.CuttingBoard;
import java.util.Set;

/**
 * Everything that changes from day to day: the money goal, how demanding customers are,
 * and what the player's upgrades do (docs/DESIGN.md §6b).
 *
 * Each day the goal goes up by $8, customers arrive about a second sooner and have two
 * seconds less patience, down to a floor so late days stay playable.
 */
public record DayRules(int day, int goal, QueueRules customers, int chopsNeeded, double cookSpeed,
                       boolean ketchup) {

    public static final int FIRST_GOAL = 25;
    public static final int GOAL_STEP = 8;

    public static DayRules forDay(int day, Set<Upgrade> owned) {
        int d = Math.max(0, day - 1); // days after the first

        double patience = Math.max(18, 30 - 2 * d);
        if (owned.contains(Upgrade.COMFY_LINE)) {
            patience *= 1.25;
        }
        double minGap = Math.max(6, 12 - d);
        double maxGap = Math.max(10, 18 - 1.5 * d);
        int maxTip = owned.contains(Upgrade.TIP_JAR) ? 3 : 2;
        boolean ketchup = owned.contains(Upgrade.KETCHUP);

        return new DayRules(
                day,
                FIRST_GOAL + GOAL_STEP * d,
                new QueueRules(patience, minGap, maxGap, maxTip, ketchup ? 0.4 : 0),
                owned.contains(Upgrade.SHARP_KNIFE) ? 2 : CuttingBoard.CHOPS_NEEDED,
                owned.contains(Upgrade.HOT_OIL) ? 1.25 : 1.0,
                ketchup);
    }
}
