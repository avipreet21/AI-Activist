package com.aiactivist;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

//tests for BonusReward: its points and how it counts down and expires
public class BonusRewardTest {

    // A bonus reward is worth 20 points.
    @Test
    public void testPointsAreTwenty() {
        BonusReward bonus = new BonusReward(20);

        assertEquals(20, bonus.getPoints());
    }

    // Points stay 20 no matter how long the bonus lasts.
    @Test
    public void testPointsDoNotDependOnDuration() {
        assertEquals(20, new BonusReward(0).getPoints());
        assertEquals(20, new BonusReward(1).getPoints());
        assertEquals(20, new BonusReward(100).getPoints());
    }

    // getPoints() works when used as a Reward.
    @Test
    public void testPointsThroughRewardReference() {
        Reward reward = new BonusReward(20);

        assertEquals(20, reward.getPoints());
    }

    // Ticking down does not change the points.
    @Test
    public void testPointsUnchangedAfterTicking() {
        BonusReward bonus = new BonusReward(5);

        for (int i = 0; i < 5; i++) {
            bonus.tick();
        }

        assertEquals(20, bonus.getPoints());
    }

    // A new bonus with ticks left is not expired.
    @Test
    public void testNotExpiredWhenCreated() {
        BonusReward bonus = new BonusReward(20);

        assertFalse(bonus.isExpired());
    }

    // A bonus with 0 ticks is expired right away.
    @Test
    public void testZeroTicksExpiredImmediately() {
        BonusReward bonus = new BonusReward(0);

        assertTrue(bonus.isExpired());
    }

    // 1 tick expires after a single tick.
    @Test
    public void testOneTickExpiresAfterOneTick() {
        BonusReward bonus = new BonusReward(1);

        assertFalse(bonus.isExpired());
        bonus.tick();
        assertTrue(bonus.isExpired());
    }

    // One tick before the end, it is still active.
    @Test
    public void testNotExpiredBeforeLastTick() {
        BonusReward bonus = new BonusReward(20);

        for (int i = 0; i < 19; i++) {
            bonus.tick();
        }

        assertFalse(bonus.isExpired());
    }

    // It expires after exactly its number of ticks.
    @Test
    public void testExpiresAfterExactNumberOfTicks() {
        BonusReward bonus = new BonusReward(20);

        for (int i = 0; i < 20; i++) {
            bonus.tick();
        }

        assertTrue(bonus.isExpired());
    }

    // Extra ticks after expiring keep it expired.
    @Test
    public void testExtraTicksKeepItExpired() {
        BonusReward bonus = new BonusReward(3);

        for (int i = 0; i < 10; i++) {
            bonus.tick();
        }

        assertTrue(bonus.isExpired());
    }

    // Ticking an expired bonus does not go below 0.
    @Test
    public void testTickOnZeroStaysExpired() {
        BonusReward bonus = new BonusReward(0);

        bonus.tick();
        bonus.tick();

        assertTrue(bonus.isExpired());
    }
}