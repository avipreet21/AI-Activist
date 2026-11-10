package com.aiactivist;

/**
 * 
 * Represents a bonus reward that awards points to the player
 */
public class BonusReward extends Reward {
    // Will be adjusted
    private int remainingTicks;

    public BonusReward(int remainingTicks) {
        points = 20;
        this.remainingTicks = remainingTicks;
    }

    /**
     * Decreases the remaining ticks by one if the bonus reward has not expired 
     */
    public void tick() {
        if (!isExpired()) {
            remainingTicks--;
        }
    }

    /**
     * returns whether the bonus reward is still avaliable
     * 
     * @return whether the bonus reward is still avaliable
     */
    public boolean isExpired() {
        return remainingTicks == 0;
    }
}