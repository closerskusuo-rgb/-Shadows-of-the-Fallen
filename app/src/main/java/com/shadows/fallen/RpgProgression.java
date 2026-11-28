package com.shadows.fallen;

/** Persistent character growth rules for Shadows of the Fallen. */
public final class RpgProgression {
    public enum Attribute { VIGOR, ENDURANCE, STRENGTH, DEXTERITY }
    private RpgProgression() {}

    public static int level(int vigor,int endurance,int strength,int dexterity) {
        return 1+vigor+endurance+strength+dexterity;
    }
    public static int nextLevelCost(int currentLevel) {
        return 100+Math.max(0,currentLevel-1)*55;
    }
    public static float maxHealth(int vigor) { return 100f+Math.max(0,vigor)*12f; }
    public static float maxStamina(int endurance) { return 100f+Math.max(0,endurance)*8f; }
    public static float damageMultiplier(int strength,int dexterity,int weaponUpgrade) {
        return 1f+Math.max(0,strength)*.04f+Math.max(0,dexterity)*.02f+Math.max(0,weaponUpgrade)*.08f;
    }
    public static int weaponUpgradeCost(int upgradeLevel) {
        return 120+Math.max(0,upgradeLevel)*100;
    }
}
