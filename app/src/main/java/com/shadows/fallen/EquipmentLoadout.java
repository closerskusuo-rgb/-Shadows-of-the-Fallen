package com.shadows.fallen;

/** Armor weight, protection, and movement rules for the hybrid Fashion Souls system. */
public final class EquipmentLoadout {
    public enum LoadTier { LIGHT, MEDIUM, HEAVY, OVERLOADED }

    public static final class Armor {
        public final String name;
        public final float weight;
        public final float physicalDefense;
        public final float staminaRecovery;
        public final int cost;
        public final String passive;

        private Armor(String name,float weight,float defense,float staminaRecovery,int cost,String passive) {
            this.name=name;
            this.weight=weight;
            this.physicalDefense=defense;
            this.staminaRecovery=staminaRecovery;
            this.cost=cost;
            this.passive=passive;
        }
    }

    private static final Armor[] ARMORS = {
        new Armor("Ashen Ronin",12f,.06f,1.00f,0,"Balanced protection"),
        new Armor("Grave Warden",27f,.18f,.90f,600,"Heavy plates reduce physical damage"),
        new Armor("Silent Moon",8f,.03f,1.08f,450,"Light weave aids stamina recovery")
    };

    private EquipmentLoadout() {}

    public static int count() { return ARMORS.length; }
    public static Armor armor(int index) {
        return ARMORS[Math.max(0,Math.min(ARMORS.length-1,index))];
    }
    public static float weaponWeight(KatanaLoadout.Weapon weapon) {
        switch (weapon) {
            case ASHEN_FANG: return 8f;
            case MOONLIT_EDGE: return 4f;
            case WORN_KATANA:
            default: return 5f;
        }
    }
    public static float maximumLoad(int endurance) {
        return 42f + Math.max(0,endurance)*2.5f;
    }
    public static float totalWeight(int armorIndex,KatanaLoadout.Weapon weapon) {
        return armor(armorIndex).weight+weaponWeight(weapon);
    }
    public static float ratio(int armorIndex,KatanaLoadout.Weapon weapon,int endurance) {
        return totalWeight(armorIndex,weapon)/maximumLoad(endurance);
    }
    public static LoadTier tier(int armorIndex,KatanaLoadout.Weapon weapon,int endurance) {
        float ratio=ratio(armorIndex,weapon,endurance);
        if(ratio<.30f) return LoadTier.LIGHT;
        if(ratio<.70f) return LoadTier.MEDIUM;
        if(ratio<1f) return LoadTier.HEAVY;
        return LoadTier.OVERLOADED;
    }
    public static float movementMultiplier(LoadTier tier) {
        switch(tier) {
            case LIGHT: return 1.08f;
            case HEAVY: return .84f;
            case OVERLOADED: return .65f;
            case MEDIUM:
            default: return 1f;
        }
    }
    public static float rollSpeedMultiplier(LoadTier tier) {
        switch(tier) {
            case LIGHT: return 1.20f;
            case HEAVY: return .72f;
            case OVERLOADED: return 0f;
            case MEDIUM:
            default: return 1f;
        }
    }
    public static float rollDurationMultiplier(LoadTier tier) {
        switch(tier) {
            case LIGHT: return .92f;
            case HEAVY: return 1.25f;
            case OVERLOADED: return 1f;
            case MEDIUM:
            default: return 1f;
        }
    }
    public static float staminaRecoveryMultiplier(int armorIndex,LoadTier tier) {
        float tierFactor=tier==LoadTier.HEAVY?.94f:tier==LoadTier.OVERLOADED?.82f:1f;
        return armor(armorIndex).staminaRecovery*tierFactor;
    }
    public static float damageTakenMultiplier(int armorIndex) {
        return 1f-armor(armorIndex).physicalDefense;
    }
    public static String tierLabel(LoadTier tier) {
        switch(tier) {
            case LIGHT: return "LIGHT";
            case HEAVY: return "HEAVY";
            case OVERLOADED: return "OVERLOADED";
            case MEDIUM:
            default: return "MEDIUM";
        }
    }
}
