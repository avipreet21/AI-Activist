package com.aiactivist;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

public class MainCharacterTest {
    private MainCharacter player;

    private final RegularReward regularReward = new RegularReward();
    private final BonusReward bonusReward = new BonusReward(20);
    private final Punishment punishment = new Punishment();

    @BeforeEach
    public void setUp() {
        player = new MainCharacter(new Position(0,0));
    }

    // Parameters: regularReward, bonusReward, punishment
    // Characteristics: 0, 1 or multiple regularReward, bonusReward, or punishment
    // Constraints: N/A
    // 

    @Test
    public void testInitialState() {
        assertEquals(0, player.getScore());
        assertEquals(0, player.getTotalCollectedRewards());
    }

    @Test
    public void testOneRegularReward() {
        player.collectRegularReward(regularReward);

        assertEquals(10, player.getScore());
        assertEquals(1, player.getTotalCollectedRewards());
    }


}
