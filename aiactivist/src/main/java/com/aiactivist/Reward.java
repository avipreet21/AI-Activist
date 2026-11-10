package com.aiactivist;

/**
 * 
 * Represents a reward that awards points to the player
 */
public abstract class Reward {
    protected int points;

    /**
     * Returns the points of this reward
     * 
     * @return the points of this reward
     */
    public int getPoints() {
        return points;
    }
}