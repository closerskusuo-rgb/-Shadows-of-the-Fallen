package com.shadows.fallen;

/**
 * The game's capped three-katana loadout and combat profiles.
 * Pure Java so the rules can be tested independently of Android rendering.
 */
public final class KatanaLoadout {
    private KatanaLoadout() {}

    public enum Weapon {
        WORN_KATANA,
        ASHEN_FANG,
        MOONLIT_EDGE
    }

    public static final class Profile {
        public final String displayName;
        public final float lightDamage;
        public final float heavyDamage;
        public final float lightStamina;
        public final float heavyStamina;
        public final float lightDuration;
        public final float heavyDuration;
        public final float lightRecovery;
        public final float heavyRecovery;
        public final float reach;
        public final float stagger;

        private Profile(String name, float ld, float hd, float ls, float hs,
                        float lt, float ht, float lr, float hr, float reach, float stagger) {
            this.displayName = name;
            this.lightDamage = ld;
            this.heavyDamage = hd;
            this.lightStamina = ls;
            this.heavyStamina = hs;
            this.lightDuration = lt;
            this.heavyDuration = ht;
            this.lightRecovery = lr;
            this.heavyRecovery = hr;
            this.reach = reach;
            this.stagger = stagger;
        }
    }

    public static Profile profile(Weapon weapon) {
        switch (weapon) {
            case ASHEN_FANG:
                return new Profile("Ashen Fang", 29, 62, 24, 42,
                        0.34f, 0.78f, 0.32f, 0.58f, 88, 1.55f);
            case MOONLIT_EDGE:
                return new Profile("Moonlit Edge", 22, 39, 14, 27,
                        0.22f, 0.48f, 0.16f, 0.30f, 112, 0.78f);
            case WORN_KATANA:
            default:
                return new Profile("Worn Katana", 25, 46, 18, 32,
                        0.27f, 0.58f, 0.22f, 0.42f, 100, 1.0f);
        }
    }
}
