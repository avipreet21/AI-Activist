package com.aiactivist;

/**
 * 
 * Represents the main character of the game
 */
class MainCharacter extends MovingCharacter {
    private int score = 0;
    private int totalRewardsCollected = 0;

    public MainCharacter(Position pos){
        super(pos);
    }

    /**
     * gives the player points for collecting this reward
     * 
     * @param reward the reward that the player collects
     */
    public void collectRegularReward(RegularReward reward) {
        score = score + reward.getPoints();
        totalRewardsCollected++;
    }

     /**
     * gives the player points for collecting this bonus reward
     * 
     * @param reward the bonus reward that the player collects
     */
    public void collectBonusReward(BonusReward reward) {
        score = score + reward.getPoints();
    }

    /**
     * reduces the player point for colliding with a punishment
     * 
     * @param punishment the punishment that the player collides with
     */
    public void takePenalty(Punishment punishment) {
        score = score - punishment.getPenalty();
    }

    /**
     * gets the player score
     * 
     * @return the player score
     */
    public int getScore() {
        return score;
    }

    /**
     * gets the total number of regular petition collected
     * 
     * @return the total number of regular petition collected
     */
    public int getTotalCollectedRewards() {
        return totalRewardsCollected;
    }
}