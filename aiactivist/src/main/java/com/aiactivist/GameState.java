package com.aiactivist;

/**
 * 
 * The possible states of the game
 */
public enum GameState {
    /** The game is being played and ticks are advancing */
    RUNNING,

    /** The player paused the game */
    PAUSED,

    /** The activist collected every privacy petition and reached the exit */
    WON,

    /** The activist is caught by an enemy or the time ran out */
    LOST
}