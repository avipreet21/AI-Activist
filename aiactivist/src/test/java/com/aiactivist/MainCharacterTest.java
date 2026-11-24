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

    @Test
    public void testMultipleRegularReward() {
        player.collectRegularReward(regularReward);
        player.collectRegularReward(regularReward);
        player.collectRegularReward(regularReward);

        assertEquals(30, player.getScore());
        assertEquals(3, player.getTotalCollectedRewards());
    }

    @Test
    public void testOneBonusReward() {
        player.collectBonusReward(bonusReward);

        assertEquals(20, player.getScore());
        assertEquals(0, player.getTotalCollectedRewards());
    }

    @Test
    public void testMultipleBonusReward() {
        player.collectBonusReward(bonusReward);
        player.collectBonusReward(bonusReward);
        player.collectBonusReward(bonusReward);

        assertEquals(60, player.getScore());
        assertEquals(0, player.getTotalCollectedRewards());
    }

    @Test
    public void testOnePunishment() {
        player.takePenalty(punishment);

        assertEquals(-20, player.getScore());
        assertEquals(0, player.getTotalCollectedRewards());
    }

    @Test
    public void testMultiplePunishment() {
        player.takePenalty(punishment);
        player.takePenalty(punishment);
        player.takePenalty(punishment);

        assertEquals(-60, player.getScore());
        assertEquals(0, player.getTotalCollectedRewards());
    }
}
