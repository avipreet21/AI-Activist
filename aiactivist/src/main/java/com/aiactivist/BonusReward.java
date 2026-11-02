package com.aiactivist;

public class BonusReward extends Reward {
    // Will be adjusted
    private int remainingTicks = 10;

    public BonusReward() {
        points = 20;
    }

    public void tick() {
        if (!isExpired()) {
            remainingTicks--;
        }
    }

    public boolean isExpired() {
        return remainingTicks == 0;
    }
}