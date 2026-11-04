package com.aiactivist;
/**
 * 
 * Represents activist(main character) of the game
 */
class MainCharacter extends MovingCharacter {
    private int score= 0;
    private int total_rewards_collected= 0;

    public MainCharacter(Position pos){
        super(pos);
    }

    /**
     * if player collects petition, player gets 10 points.
     */
    public void collectRewards() {
        score = score + 10;
        total_rewards_collected++;
    }

    /**
     * if player collects shield, player gets 20 points.
     */
    public void collectedBonus() {
        score = score + 20;
    }

    /**
     * if player collects shield, 20 p oints debucts from score.
     */
    public void takePenalty() {
        score = score - 20;
    }
    /**
     * getter for total rewards collected,
     */
    public int get_total_collectedRewards() {
        return total_rewards_collected;
    }
}