package io.github.mcipos.mcstory.api.model;

import java.util.Objects;

/**
 * The outcome of awarding an achievement.
 *
 * @param awarded     True when the player did not hold it before.
 * @param achievement The achievement the player now holds; on a repeat, the
 *                    first award, unchanged.
 */
public record AwardResult(boolean awarded, Achievement achievement) {

    /**
     * Checks the values.
     */
    public AwardResult {
        Objects.requireNonNull(achievement, "achievement");
    }
}
