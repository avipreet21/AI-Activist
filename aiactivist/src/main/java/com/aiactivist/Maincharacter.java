package com.aiactivist;

// The activist controlled by the player. Tracks score and petition collected
public class Maincharacter extends MovingCharacter{

    private int score;
    private int regularRewardsCollected;

    public Maincharacter {
        super(start);
        score = 0;
        regularRewardsCollected = 0;
    }

    //Adds the reward's points
    public void collectReward(Reward reward) {
        if (reward == null) {
            return;
        }
        score += reward.getPoint();
        if (reward instanceof ReguralReward) {
            regularRewardsCollected++;
        }
    }

    //Subtracts a penalty. if score goes negative, player loses
    public void takePenalty(int points) {
        score -= Math.abs(points);
    }

    public getScore() {
        return score;
    }

    public int getRegularRewardsCollected() {
        return regularRewardsCollected
    }
}
