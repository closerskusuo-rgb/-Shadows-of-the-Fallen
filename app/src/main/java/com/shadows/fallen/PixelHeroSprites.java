package com.shadows.fallen;

import android.graphics.Canvas;
import android.graphics.Paint;

/** Original Ronin pixel animation set: idle, four-frame run, attack, and bonfire rest. */
final class PixelHeroSprites {
    private static final int P=3;
    private static final Paint ink=new Paint();
    private PixelHeroSprites(){}
    private static void block(Canvas c,int x,int y,int w,int h,int color){
        ink.setColor(color);ink.setStyle(Paint.Style.FILL);
        c.drawRect(x*P,y*P,(x+w)*P,(y+h)*P,ink);
    }
    private static void stroke(Canvas c,int x1,int y1,int x2,int y2,int color){
        int dx=Math.abs(x2-x1),dy=Math.abs(y2-y1),sx=x1<x2?1:-1,sy=y1<y2?1:-1,err=dx-dy;
        while(true){block(c,x1,y1,1,1,color);if(x1==x2&&y1==y2)break;int e=2*err;if(e>-dy){err-=dy;x1+=sx;}if(e<dx){err+=dx;y1+=sy;}}
    }
    static void draw(Canvas c,float x,float baseline,float time,boolean running,boolean facingLeft,
                     boolean resting,float attack,float attackDuration,float dodge,int loadTier,
                     float jumpHeight,float jumpVelocity,float landing,boolean jumpAttack,float criticalStab,
                     int weaponStyle,boolean heavyAttack){
        c.save();
        c.translate(x-16*P,baseline-jumpHeight-40*P);
        if(facingLeft){c.translate(32*P,0);c.scale(-1,1);}
        if(resting) seated(c,x,baseline,time);
        else if(dodge>0) rollFrame(c,dodge,loadTier);
        else if(criticalStab>0) criticalStabFrame(c,criticalStab);
        else if(jumpHeight>0&&jumpAttack&&attack>0) jumpAttackFrame(c,attack,attackDuration,weaponStyle,heavyAttack);
        else if(jumpHeight>0&&jumpVelocity>250f) jumpTakeoffFrame(c);
        else if(jumpHeight>0&&jumpVelocity>0) jumpAirFrame(c);
        else if(jumpHeight>0&&jumpVelocity<=0) jumpFallFrame(c);
        else if(landing>0) landingFrame(c);
        else if(attack>0) attackFrame(c,x,baseline,attack,attackDuration,weaponStyle,heavyAttack);
        else if(running) runFrame(c,x,baseline,((int)(time*10))&3,weaponStyle);
        else idle(c,x,baseline,time,weaponStyle);
        c.restore();
    }
    private static void baseTorso(Canvas c,int x,int y,int lean){
        // Nameless Ronin: layered indigo lamellar, iron kabuto, red scarf and weathered cloak.
        // Every mark is snapped to the 3px pixel grid; no vector silhouette or polygon body.
        // Rear mantle and shoulder silhouette.
        block(c,x-12+lean,y-25,4,10,0xff51262e);
        block(c,x-14+lean,y-18,4,9,0xff702e35);
        block(c,x+8+lean,y-24,4,8,0xff26313e);
        block(c,x-10+lean,y-27,20,4,0xff202b39);
        block(c,x-9+lean,y-26,18,2,0xff4b5966);
        // Left and right armored shoulders.
        block(c,x-11+lean,y-27,5,5,0xff536071);
        block(c,x+6+lean,y-27,5,5,0xff536071);
        block(c,x-10+lean,y-25,3,2,0xffa58b62);
        block(c,x+7+lean,y-25,3,2,0xffa58b62);
        // Torso under-robe and lamellar cuirass.
        block(c,x-7+lean,y-25,14,13,0xff202b3a);
        block(c,x-6+lean,y-24,12,11,0xff34465a);
        block(c,x-5+lean,y-23,10,2,0xff65717c);
        block(c,x-5+lean,y-19,10,2,0xff596777);
        block(c,x-5+lean,y-15,10,2,0xff46586a);
        for(int r=0;r<3;r++){
            block(c,x-6+lean,y-21+r*3,2,1,0xffa28a64);
            block(c,x+4+lean,y-21+r*3,2,1,0xffa28a64);
        }
        block(c,x-2+lean,y-23,4,8,0xff202a36);
        block(c,x-1+lean,y-22,2,6,0xff7b8790);
        // Red waist sash and layered skirt plates.
        block(c,x-8+lean,y-13,16,3,0xff87343a);
        block(c,x-7+lean,y-12,14,1,0xffc16a50);
        block(c,x+3+lean,y-11,4,8,0xff702e35);
        block(c,x+5+lean,y-8,3,7,0xff51262e);
        block(c,x-6+lean,y-10,12,2,0xff1c2735);
        block(c,x-7+lean,y-8,5,6,0xff29394b);
        block(c,x+2+lean,y-8,5,6,0xff29394b);
        block(c,x-6+lean,y-7,4,1,0xff78808a);
        block(c,x+3+lean,y-7,4,1,0xff78808a);
        // Neck, face shadow and cheek highlight.
        block(c,x-3+lean,y-31,6,5,0xff9b765f);
        block(c,x-4+lean,y-36,8,7,0xffa9856e);
        block(c,x-4+lean,y-35,8,3,0xffc19a7c);
        block(c,x-4+lean,y-31,8,2,0xff765747);
        block(c,x-3+lean,y-33,6,1,0xff171d26);
        block(c,x+1+lean,y-34,2,1,0xffe0c09a);
        // Kabuto helmet with broad iron brim and a small gold crest.
        block(c,x-7+lean,y-40,14,4,0xff202936);
        block(c,x-6+lean,y-42,12,3,0xff394653);
        block(c,x-4+lean,y-43,8,2,0xff68717a);
        block(c,x-8+lean,y-39,16,2,0xff171e29);
        block(c,x-5+lean,y-38,10,1,0xffa58b62);
        block(c,x-1+lean,y-45,3,3,0xffb18c53);
        block(c,x+1+lean,y-46,4,2,0xffd2ad6a);
        block(c,x+4+lean,y-45,2,2,0xff8b653c);
        // Forearm guards and hands.
        block(c,x-11+lean,y-21,4,7,0xff303d4c);
        block(c,x-10+lean,y-18,3,2,0xff8b765c);
        block(c,x+7+lean,y-21,4,7,0xff303d4c);
        block(c,x+8+lean,y-17,3,2,0xffb18a73);
    }
    private static void idle(Canvas c,float x,float b,float t,int weaponStyle){
        int y=40+(int)(Math.sin(t*2.2)*.35);
        baseTorso(c,16,y,0);
        block(c,9,y-10,5,10,0xff202936);block(c,18,y-10,5,10,0xff202936);
        block(c,8,y-1,7,2,0xff77736c);block(c,17,y-1,7,2,0xff77736c);
        if(weaponStyle==KatanaLoadout.Weapon.ASHEN_FANG.ordinal()){
            stroke(c,22,y-25,25,y-20,0xff303b49);stroke(c,25,y-20,32,y-9,0xffd0d7dc);
            stroke(c,20,y-24,24,y-23,0xff9c744b);
        }else if(weaponStyle==KatanaLoadout.Weapon.MOONLIT_EDGE.ordinal()){
            stroke(c,22,y-25,28,y-26,0xff303b49);stroke(c,28,y-26,35,y-26,0xffd0d7dc);
            stroke(c,20,y-24,25,y-25,0xff9c744b);
        }else{
            stroke(c,22,y-25,27,y-31,0xff303b49);
            stroke(c,27,y-31,32,y-36,0xffd0d7dc);
            stroke(c,20,y-24,24,y-27,0xff9c744b);
        }
        place(c,x,b);
    }
    private static void runFrame(Canvas c,float x,float b,int f,int weaponStyle){
        int[] frontKnee={-3,1,4,0},backKnee={3,-1,-4,0};
        int fk=frontKnee[f],bk=backKnee[f];
        int lean=f==1||f==2?2:1;
        baseTorso(c,16,40,lean);
        // Four distinct alternating stride poses, with separated feet and bent knees.
        stroke(c,13,29,13+fk,34,0xff202936);stroke(c,13+fk,34,10+fk,39,0xff202936);
        stroke(c,19,29,19+bk,34,0xff202936);stroke(c,19+bk,34,22+bk,39,0xff202936);
        block(c,7+fk,39,6,1,0xff77736c);block(c,18+bk,39,6,1,0xff77736c);
        stroke(c,9,17,5+(f==0?2:f==2?-2:0),22,0xff303b49);
        stroke(c,22,17,25+(f==1?2:f==3?-2:0),22,0xff303b49);
        if(weaponStyle==KatanaLoadout.Weapon.ASHEN_FANG.ordinal()){
            stroke(c,23,23,28,28,0xff9c744b);stroke(c,28,28,36,35,0xffd0d7dc);
        }else if(weaponStyle==KatanaLoadout.Weapon.MOONLIT_EDGE.ordinal()){
            stroke(c,23,22,29,22,0xff9c744b);stroke(c,29,22,37,22,0xffd0d7dc);
        }else{
            stroke(c,24,23,29,18,0xff9c744b);stroke(c,29,18,34,12,0xffd0d7dc);
        }
        block(c,2,22,5,2,0xff87343a);block(c,0,24,4,5,0xff51262e);
        place(c,x,b);
    }
    private static float mix(float a,float b,float t){return a+(b-a)*t;}
    private static void attackFrame(Canvas c,float x,float b,float attack,float duration,
                                     int weaponStyle,boolean heavyAttack){
        float progress=duration<=0?1f:Math.max(0f,Math.min(1f,1f-attack/duration));
        // Wind-up, committed strike, and recovery blend continuously instead of snapping
        // between three static poses.
        float wind=Math.max(0f,1f-progress/.30f);
        float strike=Math.max(0f,1f-Math.abs(progress-.53f)/.27f);
        float recover=Math.max(0f,(progress-.72f)/.28f);
        int lean=(int)(strike*(heavyAttack?5:3)-recover*2);
        baseTorso(c,16,40,lean);
        block(c,10,29,6,10,0xff202936);block(c,18,29,6,10,0xff202936);
        if(weaponStyle==KatanaLoadout.Weapon.ASHEN_FANG.ordinal()){
            // Broad, weighty cleave. Heavy attack rises overhead, then drives down.
            float handX=heavyAttack?mix(25,29,wind):mix(23,32,strike);
            float handY=heavyAttack?mix(17,8,wind)+mix(0,13,progress):mix(14,20,strike);
            float tipX=heavyAttack?mix(34,29,progress):mix(35,40,strike);
            float tipY=heavyAttack?mix(-2,23,progress):mix(5,28,strike);
            stroke(c,21,18,(int)handX,(int)handY,0xff9c744b);
            stroke(c,(int)handX,(int)handY,(int)tipX,(int)tipY,0xffd0d7dc);
            if(strike>.18f){
                stroke(c,(int)handX-1,(int)handY-4,(int)tipX+2,(int)tipY-5,0x99c6d2d8);
                stroke(c,(int)handX+2,(int)handY+3,(int)tipX+1,(int)tipY+4,0x667f9aa5);
            }
        }else if(weaponStyle==KatanaLoadout.Weapon.MOONLIT_EDGE.ordinal()){
            // A quick thrust: compact guard, straight extension, immediate withdrawal.
            float extension=strike;
            float handX=mix(24,30,extension)-recover*3;
            float handY=mix(19,17,extension);
            float tipX=mix(33,46,extension)-recover*8;
            float tipY=mix(15,17,extension);
            if(heavyAttack){tipX-=2;handY+=1;}
            stroke(c,20,19,(int)handX,(int)handY,0xff9c744b);
            stroke(c,(int)handX,(int)handY,(int)tipX,(int)tipY,0xffd0d7dc);
            if(strike>.12f){
                stroke(c,(int)tipX-8,(int)tipY-3,(int)tipX+1,(int)tipY-3,0x99c6d2d8);
                stroke(c,(int)tipX-8,(int)tipY+3,(int)tipX+1,(int)tipY+3,0x668da6b4);
            }
        }else{
            // Balanced diagonal draw-cut with a readable recoil and return to guard.
            float handX=mix(24,32,strike)-recover*5;
            float handY=mix(10,20,strike)-wind*2;
            float tipX=mix(33,39,strike)-recover*7;
            float tipY=mix(1,17,strike)+wind*2;
            stroke(c,22,17,(int)handX,(int)handY,0xff9c744b);
            stroke(c,(int)handX,(int)handY,(int)tipX,(int)tipY,0xffd0d7dc);
            if(strike>.16f){
                stroke(c,(int)handX-2,(int)handY-5,(int)tipX+1,(int)tipY-5,0x99c6d2d8);
            }
        }
        // The red mantle follows the body through the committed part of the swing.
        if(strike>.25f){
            block(c,1-(int)(strike*2),22,5,2,0xff87343a);
            block(c,-1-(int)(strike*3),24,5,5,0xff51262e);
        }
        place(c,x,b);
    }
    private static void jumpTakeoffFrame(Canvas c){
        baseTorso(c,16,39,2);
        stroke(c,13,28,9,33,0xff202936);stroke(c,9,33,7,37,0xff202936);
        stroke(c,19,28,22,32,0xff202936);stroke(c,22,32,25,36,0xff202936);
        stroke(c,9,17,5,23,0xff303b49);stroke(c,22,17,25,22,0xff303b49);
        stroke(c,24,23,29,18,0xff9c744b);stroke(c,29,18,34,12,0xffd0d7dc);
        block(c,2,22,5,2,0xff87343a);block(c,0,24,4,5,0xff51262e);
    }
    private static void jumpAirFrame(Canvas c){
        baseTorso(c,16,37,-1);
        stroke(c,12,27,8,31,0xff202936);stroke(c,8,31,11,34,0xff202936);
        stroke(c,19,27,23,30,0xff202936);stroke(c,23,30,21,34,0xff202936);
        stroke(c,9,17,5,22,0xff303b49);stroke(c,22,17,25,22,0xff303b49);
        stroke(c,24,23,29,18,0xff9c744b);stroke(c,29,18,34,12,0xffd0d7dc);
        block(c,2,22,5,2,0xff87343a);block(c,0,24,4,5,0xff51262e);
    }
    private static void jumpFallFrame(Canvas c){
        baseTorso(c,16,39,-2);
        stroke(c,12,28,8,33,0xff202936);stroke(c,8,33,5,38,0xff202936);
        stroke(c,19,28,23,33,0xff202936);stroke(c,23,33,27,38,0xff202936);
        stroke(c,9,17,4,22,0xff303b49);stroke(c,22,17,26,22,0xff303b49);
        stroke(c,24,23,29,18,0xff9c744b);stroke(c,29,18,34,12,0xffd0d7dc);
        block(c,2,22,5,2,0xff87343a);block(c,0,24,4,5,0xff51262e);
    }
    private static void landingFrame(Canvas c){
        baseTorso(c,16,41,2);
        block(c,7,29,8,8,0xff202936);block(c,17,29,8,8,0xff202936);
        block(c,5,36,11,3,0xff77736c);block(c,17,36,11,3,0xff77736c);
        stroke(c,22,19,27,24,0xff9c744b);stroke(c,27,24,33,19,0xffd0d7dc);
        block(c,2,22,5,2,0xff87343a);block(c,0,24,4,5,0xff51262e);
    }
    private static void jumpAttackFrame(Canvas c,float attack,float duration,int weaponStyle,boolean heavyAttack){
        float progress=duration<=0?0:1f-attack/duration;
        baseTorso(c,16,37,progress<.5f?2:-1);
        stroke(c,12,27,8,31,0xff202936);stroke(c,8,31,11,34,0xff202936);
        stroke(c,19,27,23,30,0xff202936);stroke(c,23,30,21,34,0xff202936);
        if(weaponStyle==KatanaLoadout.Weapon.MOONLIT_EDGE.ordinal()){
            stroke(c,22,17,29,progress<.5f?18:19,0xff9c744b);
            stroke(c,29,progress<.5f?18:19,progress<.5f?43:39,progress<.5f?18:20,0xffd0d7dc);
        }else if(weaponStyle==KatanaLoadout.Weapon.ASHEN_FANG.ordinal()||heavyAttack){
            stroke(c,22,17,progress<.5f?29:26,progress<.5f?5:12,0xff9c744b);
            stroke(c,progress<.5f?29:26,progress<.5f?5:12,progress<.5f?38:37,progress<.5f?0:24,0xffd0d7dc);
            if(progress>.25f&&progress<.8f)stroke(c,28,5,39,12,0xffaebec9);
        }else{
            stroke(c,22,17,progress<.5f?29:26,progress<.5f?8:5,0xff9c744b);
            stroke(c,progress<.5f?29:26,progress<.5f?8:5,progress<.5f?37:35,progress<.5f?1:15,0xffd0d7dc);
        }
        block(c,2,22,5,2,0xff87343a);block(c,0,24,4,5,0xff51262e);
    }
    private static void rollFrame(Canvas c,float timer,int loadTier){
        int phase=((int)(timer*24f))&1;
        if(loadTier==EquipmentLoadout.LoadTier.LIGHT.ordinal()){
            baseTorso(c,16,40,4);
            block(c,8,27,7,7,0xff202936);block(c,17,28,7,7,0xff202936);
            stroke(c,8,17,3,22,0xff303b49);stroke(c,22,17,28,21,0xff303b49);
            stroke(c,22,24,31,22+phase,0xff9c744b);stroke(c,31,22+phase,37,17+phase,0xffd0d7dc);
            block(c,1,21,6,2,0xff87343a);block(c,0,23,5,5,0xff51262e);
        }else if(loadTier==EquipmentLoadout.LoadTier.HEAVY.ordinal()){
            baseTorso(c,16,41,-3);
            block(c,6,27,10,8,0xff202936);block(c,17,28,10,8,0xff202936);
            block(c,4,35,12,3,0xff77736c);block(c,17,35,12,3,0xff77736c);
            stroke(c,8,18,5,24,0xff303b49);stroke(c,23,17,26,24,0xff303b49);
            stroke(c,22,23,28,25,0xff9c744b);stroke(c,28,25,35,20,0xffd0d7dc);
            block(c,1,22,6,2,0xff87343a);block(c,0,24,5,5,0xff51262e);
        }else{
            baseTorso(c,16,40,1);
            block(c,7,28,9,8,0xff202936);block(c,17,28,9,8,0xff202936);
            stroke(c,8,17,4,23,0xff303b49);stroke(c,22,17,27,23,0xff303b49);
            stroke(c,22,23,29,24,0xff9c744b);stroke(c,29,24,36,19,0xffd0d7dc);
            block(c,2,22,5,2,0xff87343a);block(c,0,24,4,5,0xff51262e);
        }
    }
    private static void criticalStabFrame(Canvas c,float timer){
        float progress=1f-Math.max(0,Math.min(1,timer/.42f));
        baseTorso(c,16,40,progress<.35f?2:progress<.75f?4:0);
        block(c,10,29,6,10,0xff202936);block(c,18,29,6,10,0xff202936);
        stroke(c,22,19,27,20,0xff9c744b);
        int tip=progress<.35f?32:progress<.75f?42:35;
        stroke(c,27,20,tip,20,0xffd0d7dc);
        if(progress>.3f&&progress<.8f){stroke(c,33,16,42,16,0xffb9c8cf);stroke(c,33,24,42,24,0xffb9c8cf);}
        block(c,2,22,5,2,0xff87343a);block(c,0,24,4,5,0xff51262e);
    }
    private static void seated(Canvas c,float x,float b,float t){
        int breath=(int)(Math.sin(t*1.6)*.35);
        // Kneeling at the flame, sword laid across the lap; mantle settles behind.
        block(c,5,22,8,10,0xff51262e);block(c,2,29,10,3,0xff702e35);
        block(c,11,24,13,8,0xff293647);
        block(c,8,31,10,5,0xff202936);block(c,17,31,10,5,0xff202936);
        block(c,6,35,13,2,0xff171c25);block(c,17,35,11,2,0xff171c25);
        block(c,12,14+breath,11,13,0xff293647);
        block(c,10,16+breath,4,8,0xff3c4a5a);block(c,20,16+breath,4,8,0xff3c4a5a);
        for(int r=0;r<3;r++)block(c,13,18+r*3+breath,9,1,0xff78808a);
        block(c,13,25+breath,10,3,0xff87343a);
        block(c,14,6+breath,9,9,0xffb18a73);
        block(c,11,4+breath,15,4,0xff202936);block(c,14,2+breath,10,3,0xff59616a);
        block(c,15,12+breath,6,1,0xff171c25);
        stroke(c,22,22,29,25,0xff9c744b);stroke(c,29,25,35,20,0xffd0d7dc);
        block(c,3,21,6,7,0xff702e35);block(c,1,27,6,5,0xff51262e);
        place(c,x,b);
    }
    private static void place(Canvas c,float x,float b){
        // Canvas coordinates are translated to the Ronin's world position.
    }
}
