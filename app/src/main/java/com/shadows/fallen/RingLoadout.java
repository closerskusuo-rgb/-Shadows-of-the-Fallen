package com.shadows.fallen;

/** Four-slot ring system. Rings are distinct relics with focused passive effects. */
public final class RingLoadout {
    public static final class Ring {
        public final String name;
        public final String effect;
        private Ring(String name,String effect){this.name=name;this.effect=effect;}
    }

    private static final Ring[] RINGS={
        new Ring("Ashen Prayer Bead","+10% healing received"),
        new Ring("Tetsu no Mamori","+6% physical damage reduction"),
        new Ring("Kaze no Tabi","+6% movement and roll speed"),
        new Ring("Seishin no Ito","+12% stamina recovery"),
        new Ring("Oni no Kiba","+7% attack damage"),
        new Ring("Mizu no Kokoro","+8% maximum stamina"),
        new Ring("Shogun's Last Vow","+8% maximum health"),
        new Ring("Foxfire's Gaze","+12% souls from defeated foes"),
        new Ring("Blind Monk's Bell","+12% parry timing window"),
        new Ring("Moonlit Thread","+10% dodge invulnerability"),
        new Ring("Drowned Lotus","+10% stamina cost efficiency"),
        new Ring("Hollow Seal","+12% attack damage, +8% damage taken")
    };

    private RingLoadout(){}
    public static int count(){return RINGS.length;}
    public static Ring ring(int index){return RINGS[Math.max(0,Math.min(RINGS.length-1,index))];}
    public static int nextOwned(int ownedMask,int current){
        for(int step=1;step<=RINGS.length;step++){
            int candidate=(current+step)%RINGS.length;
            if((ownedMask&(1<<candidate))!=0)return candidate;
        }
        return current;
    }
    private static boolean has(int[] slots,int index){
        if(slots==null)return false;
        for(int slot:slots)if(slot==index)return true;
        return false;
    }
    public static float maxHealthMultiplier(int[] s){return has(s,6)?1.08f:1f;}
    public static float maxStaminaMultiplier(int[] s){return has(s,5)?1.08f:1f;}
    public static float healingMultiplier(int[] s){return has(s,0)?1.10f:1f;}
    public static float damageTakenMultiplier(int[] s){
        float m=has(s,1)?.94f:1f;
        if(has(s,11))m*=1.08f;
        return m;
    }
    public static float damageMultiplier(int[] s){
        float m=has(s,4)?1.07f:1f;
        if(has(s,11))m*=1.12f;
        return m;
    }
    public static float staminaRecoveryMultiplier(int[] s){return has(s,3)?1.12f:1f;}
    public static float movementMultiplier(int[] s){return has(s,2)?1.06f:1f;}
    public static float rollSpeedMultiplier(int[] s){return has(s,2)?1.08f:1f;}
    public static float parryWindowMultiplier(int[] s){return has(s,8)?1.12f:1f;}
    public static float dodgeInvulnerabilityMultiplier(int[] s){return has(s,9)?1.10f:1f;}
    public static float soulsMultiplier(int[] s){return has(s,7)?1.12f:1f;}
    public static float staminaCostMultiplier(int[] s){return has(s,10)?.90f:1f;}
}
