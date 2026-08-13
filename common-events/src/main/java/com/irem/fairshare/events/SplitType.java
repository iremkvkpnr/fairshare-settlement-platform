package com.irem.fairshare.events;

/**
 * How an expense is divided among participants.
 *
 * <ul>
 *   <li>{@link #EQUAL} — split evenly (rounding remainder assigned to first participant)</li>
 *   <li>{@link #PERCENTAGE} — custom map of userId to percentage (must sum to 100)</li>
 *   <li>{@link #EXACT} — custom map of userId to exact amount (must sum to total)</li>
 *   <li>{@link #SHARES} — custom map of userId to share weight (2 shares pays 2x)</li>
 * </ul>
 */
public enum SplitType {
    EQUAL,
    PERCENTAGE,
    EXACT,
    SHARES
}
