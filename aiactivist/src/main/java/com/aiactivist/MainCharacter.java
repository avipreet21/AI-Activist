package com.aiactivist;

/**
 * 
 * Represents activist(main character) of the game
 */
class MainCharacter extends MovingCharacter {
    private int score= 0;
    private int totalRewardsCollected = 0;

    public MainCharacter(Position pos){
        super(pos);
    }

    /**
     * if player collects petition, player gets 10 points.
     */
    public void collectRegularReward(RegularReward reward) {
        score = score + reward.getPoints();
        totalRewardsCollected++;
    }

    /**
     * if player collects shield, player gets 20 points.
     */
    public void collectBonusReward(BonusReward reward) {
        score = score + reward.getPoints();
    }

    /**
     * if player collects shield, 20 p oints debucts from score.
     */
    public void takePenalty(Punishment punishment) {
        score = score - punishment.getPenalty();
    }
    /**
     * getter for total rewards collected,
     */
    public int getTotalCollectedRewards() {
        return totalRewardsCollected;
    }

    /**
     * getter for score
     */
    public int getScore() {
        return score;
    }
    
}