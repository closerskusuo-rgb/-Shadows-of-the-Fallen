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
        // Signature charcoal-indigo lamellar, red sash and torn mantle.
        block(c,x-7+lean,y-25,14,13,0xff293647);
        block(c,x-9+lean,y-24,4,9,0xff3c4a5a);block(c,x+5+lean,y-24,4,9,0xff3c4a5a);
        for(int r=0;r<3;r++)block(c,x-6+lean,y-23+r*4,12,1,0xff78808a);
        block(c,x-8+lean,y-14,16,3,0xff87343a);
        block(c,x-6+lean,y-11,12,2,0xff1c2735);
        block(c,x-10+lean,y-25,4,8,0xff702e35);
        block(c,x-12+lean,y-19,4,6,0xff51262e);
        block(c,x-4+lean,y-35,8,9,0xffb18a73);
        block(c,x-7+lean,y-38,14,4,0xff202936);
        block(c,x-5+lean,y-40,10,3,0xff59616a);
        block(c,x-1+lean,y-42,2,3,0xffa88b5a);
        block(c,x+1+lean,y-43,5,2,0xffa88b5a);
        block(c,x+2+lean,y-33,4,1,0xff171c25);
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
    private static void attackFrame(Canvas c,float x,float b,float attack,float duration,
                                     int weaponStyle,boolean heavyAttack){
        float progress=duration<=0?0:1f-attack/duration;
        int pose=progress<.30f?0:progress<.72f?1:2;
        baseTorso(c,16,40,pose==1?3:0);
        block(c,10,29,6,10,0xff202936);block(c,18,29,6,10,0xff202936);
        if(weaponStyle==KatanaLoadout.Weapon.ASHEN_FANG.ordinal()){
            // Ashen Fang: weighty, broad cleaves; heavy attack commits to an overhead chop.
            if(heavyAttack){
                int handY=pose==0?7:pose==1?15:24;
                int tipX=pose==0?36:pose==1?39:31;
                int tipY=pose==0?-3:pose==1?5:17;
                stroke(c,21,18,pose==0?27:pose==1?30:25,handY,0xff9c744b);
                stroke(c,pose==0?27:pose==1?30:25,handY,tipX,tipY,0xffd0d7dc);
                if(pose==1){stroke(c,29,8,40,15,0xffb8c6cc);stroke(c,31,11,40,20,0xffb8c6cc);}
            }else{
                int handX=pose==0?24:pose==1?31:27;
                int handY=pose==0?13:pose==1?19:24;
                stroke(c,21,18,handX,handY,0xff9c744b);
                stroke(c,handX,handY,pose==0?37:pose==1?39:36,pose==0?4:pose==1?13:27,0xffd0d7dc);
                if(pose==1)stroke(c,28,4,41,10,0xffb8c6cc);
            }
        }else if(weaponStyle==KatanaLoadout.Weapon.MOONLIT_EDGE.ordinal()){
            // Moonlit Edge: compact, precise thrusts with almost no wasted body movement.
            int tipX=pose==0?32:pose==1?43:36;
            int tipY=heavyAttack?(pose==0?16:pose==1?18:19):(pose==0?13:pose==1?15:17);
            int handX=pose==0?24:pose==1?29:26;
            int handY=pose==0?19:pose==1?18:20;
            stroke(c,20,19,handX,handY,0xff9c744b);
            stroke(c,handX,handY,tipX,tipY,0xffd0d7dc);
            if(pose==1){stroke(c,tipX-7,tipY-4,tipX+2,tipY-4,0xffb8c6cc);stroke(c,tipX-7,tipY+4,tipX+2,tipY+4,0xffb8c6cc);}
            if(heavyAttack&&pose==1){baseTorso(c,16,40,4);stroke(c,20,19,29,18,0xff9c744b);stroke(c,29,18,46,18,0xffd0d7dc);}
        }else{
            // Worn Katana: balanced diagonal draw-cut and return to guard.
            stroke(c,22,17,pose==0?25:pose==1?31:27,pose==0?8:pose==1?12:19,0xff9c744b);
            stroke(c,pose==0?25:pose==1?31:27,pose==0?8:pose==1?12:19,pose==0?32:pose==1?36:35,pose==0?2:pose==1?5:14,0xffd0d7dc);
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
