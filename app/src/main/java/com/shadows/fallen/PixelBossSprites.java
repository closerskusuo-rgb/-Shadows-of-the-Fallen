package com.shadows.fallen;

import android.graphics.Canvas;
import android.graphics.Paint;

/**
 * Hand-authored, low-resolution boss animation cells rendered as crisp pixel blocks.
 * Each boss has a dedicated 10-pose strip: idle A/B, walk A/B, wind-up,
 * strike A/B, recovery, hit/stagger, and defeat. No filtered vector silhouettes.
 */
final class PixelBossSprites {
    private static final int PX=3;
    private static final Paint PIXEL=new Paint();
    private PixelBossSprites(){}

    static void draw(Canvas canvas,float x,float baseline,float scale,int kind,float time,
                     float wind,float windDuration,float active,float recover,float flash,
                     boolean phaseTwo,int attackCount){
        int frame;
        if(flash>0) frame=8;
        else if(active>0) frame=(attackCount%2==0?5:6);
        else if(wind>0) frame=4;
        else if(recover>0) frame=7;
        else if(Math.abs((float)Math.sin(time*7.2f))>0.72f) frame=((int)(time*7.2f)&1)==0?2:3;
        else frame=((int)(time*2.2f)&1);
        if(kind==5 && wind>0) frame=4;
        if(kind==6 && active>0) frame=6;
        float unit=PX*scale;
        canvas.save();
        canvas.translate(x-16*unit,baseline-40*unit);
        canvas.scale(scale,scale);
        drawFrame(canvas,kind,frame,phaseTwo,time,attackCount);
        canvas.restore();
    }

    static void drawDeath(Canvas canvas,float x,float baseline,float scale,int kind,float elapsed){
        float t=Math.min(1f,elapsed/1.65f);
        float unit=PX*scale;
        canvas.save();
        canvas.translate(x-16*unit,baseline-(40-5*t)*unit);
        canvas.scale(scale,scale);
        drawFrame(canvas,kind,9,false,elapsed,0);
        canvas.restore();
    }

    private static void px(Canvas c,int x,int y,int w,int h,int color){
        PIXEL.setColor(color); PIXEL.setStyle(Paint.Style.FILL);
        c.drawRect(x*PX,y*PX,(x+w)*PX,(y+h)*PX,PIXEL);
    }
    private static void line(Canvas c,int x1,int y1,int x2,int y2,int color){
        int dx=Math.abs(x2-x1),dy=Math.abs(y2-y1),sx=x1<x2?1:-1,sy=y1<y2?1:-1,err=dx-dy;
        while(true){px(c,x1,y1,1,1,color);if(x1==x2&&y1==y2)break;int e=2*err;if(e>-dy){err-=dy;x1+=sx;}if(e<dx){err+=dx;y1+=sy;}}
    }
    private static void drawFrame(Canvas c,int kind,int f,boolean phase,float t,int attackCount){
        if(kind==4) guardian(c,f,phase,attackCount);
        else if(kind==5) abbot(c,f,phase,t,attackCount);
        else if(kind==6) general(c,f,phase,attackCount);
        else if(kind==20) rootboundWidow(c,f,phase,t,attackCount);
        else if(kind==21) drownedSerpent(c,f,phase,t,attackCount);
        else if(kind==22) bellEater(c,f,phase,t,attackCount);
        else if(kind==23) lastOnna(c,f,phase,t,attackCount);
        else if(kind==24) firstAsh(c,f,phase,t,attackCount);
        else general(c,f,phase,attackCount);
    }

    // Secret-boss animation sheets. Each has a distinct silhouette and authored
    // idle / locomotion / telegraph / active / recovery / stagger / defeat poses.
    private static void rootboundWidow(Canvas c,int f,boolean phase,float t,int attackCount){
        int bark=0xff49392f,wood=0xff79583d, bone=0xffc0a887, moss=0xff71805a, ember=0xffc58a55;
        int sway=(f==0||f==1)?(int)(Math.sin(t*3)*1.2):0;
        px(c,12,7+sway,9,8,bone);px(c,10,5+sway,13,4,bark);px(c,13,10+sway,7,2,0xff211c1b);
        px(c,9,15,15,14,bark);px(c,7,17,4,11,wood);px(c,22,17,4,11,wood);
        px(c,11,26,12,7,bark);px(c,8,32,18,3,wood);
        // Four crooked root limbs; strike poses lash them forward.
        int reach=f==5?7:f==6?11:f==4?-4:f==7?-2:0;
        line(c,9,18,2-reach,24,moss);line(c,2-reach,24,1-reach,35,wood);
        line(c,23,18,30+reach,23,moss);line(c,30+reach,23,34+reach,33,wood);
        line(c,11,27,5-reach,34,wood);line(c,5-reach,34,2-reach,38,bone);
        line(c,21,27,27+reach,34,wood);line(c,27+reach,34,31+reach,38,bone);
        line(c,20,17,27+reach,10+(f==5?-5:f==6?7:0),bone);
        if(phase){line(c,7,14,2,7,ember);line(c,25,14,31,7,ember);}
        if(f==5||f==6){line(c,2-reach,24,12,18,0xffb6a06f);line(c,30+reach,23,22,18,0xffb6a06f);if((attackCount&1)==1)line(c,16,17,16+reach,5,ember);}
        if(f==7){px(c,5,28,22,8,bark);line(c,4,34,0,38,moss);}
        if(f==8){px(c,10,13,14,13,0xff8b7962);px(c,14,7,7,3,bone);}
        if(f==9){px(c,3,31,28,6,bark);line(c,2,30,0,38,moss);}
    }
    private static void drownedSerpent(Canvas c,int f,boolean phase,float t,int attackCount){
        int deep=0xff234c53,scale=0xff4d8580,light=0xffa5c0aa,pearl=0xffd5d1b8,water=0xff65bdb2;
        int coil=f==2?-2:f==3?2:0;
        // Long serpentine body coils behind a crowned drowned saint.
        line(c,8,26,2,31,deep);line(c,2,31,7+coil,37,scale);
        line(c,7+coil,37,17,35,deep);line(c,17,35,27,31,scale);
        line(c,27,31,32,35,deep);line(c,32,35,29,39,scale);
        px(c,12,13,12,14,deep);px(c,10,17,4,9,scale);px(c,22,17,4,9,scale);
        px(c,13,5,10,9,light);px(c,11,3,14,3,pearl);px(c,14,10,7,2,0xff172e35);
        for(int i=0;i<4;i++)line(c,13+i*3,14,10+i*4,20,light);
        int sweep=f==5?8:f==6?13:f==4?-4:f==7?-2:0;
        line(c,23,17,29+sweep,13,scale);line(c,29+sweep,13,34+sweep,17,pearl);
        line(c,29+sweep,13,31+sweep,7,light);
        if(phase){line(c,9,14,4,7,water);line(c,26,14,32,6,water);}
        if(f==5||f==6){line(c,28,18,36+sweep,25,water);line(c,36+sweep,25,31+sweep,31,light);if((attackCount&1)==1)line(c,30,11,38+sweep,6,pearl);}
        if(f==7){px(c,7,27,22,8,deep);line(c,3,35,0,38,scale);}
        if(f==8){px(c,11,6,13,10,pearl);px(c,14,9,8,3,water);}
        if(f==9){line(c,2,35,12,39,deep);line(c,12,39,29,34,scale);px(c,12,8,12,5,deep);}
        if((f==0||f==1)&&Math.sin(t*2)>0){px(c,15,8,2,1,water);}
    }
    private static void bellEater(Canvas c,int f,boolean phase,float t,int attackCount){
        int iron=0xff34363b,old=0xff716d62,brass=0xffb69a61,glow=0xffd6b66f;
        int swing=f==5?8:f==6?13:f==4?-4:f==7?-2:0;
        // Bell-shaped torso, hanging clapper, and a ring of broken chimes.
        px(c,10,12,14,18,iron);px(c,7,17,20,11,old);px(c,12,4,10,8,brass);
        px(c,14,7,6,4,0xff17191d);px(c,15,9,4,2,glow);
        px(c,9,29,6,8,iron);px(c,19,29,6,8,iron);
        line(c,16,22,16,31,brass);px(c,14,31,5,4,glow);
        for(int i=0;i<5;i++){
            int xx=3+i*6;int yy=(i%2==0?8:4)+(f==4?3:f==5?-2:0);
            line(c,16,13,xx,yy,old);px(c,xx-1,yy,3,5,brass);
        }
        line(c,22,18,30+swing,13,old);line(c,30+swing,13,35+swing,7,brass);
        if(phase){for(int i=0;i<4;i++)px(c,2+i*8,2+(i%2)*3,2,2,glow);}
        if(f==5||f==6){line(c,27,18,35+swing,25,glow);line(c,35+swing,25,31+swing,30,brass);}
        if(f==7){px(c,5,26,22,9,iron);px(c,2,34,9,4,old);}
        if(f==8){px(c,9,12,17,13,old);px(c,13,4,9,5,glow);}
        if(f==9){px(c,3,30,27,7,iron);line(c,16,25,16,38,brass);}
        if(f==5||f==6){line(c,5,7,27,7,glow);if((attackCount&1)==1){line(c,4,3,29,3,glow);line(c,16,1,16,13,brass);}}
        if(Math.sin(t*5)>0.8){px(c,15,32,3,2,glow);}
    }
    private static void lastOnna(Canvas c,int f,boolean phase,float t,int attackCount){
        int navy=0xff293b52,ivory=0xffd0c4ae,steel=0xffc9d2d8,red=0xff873b42,gold=0xffa98b5e;
        int step=f==2?-2:f==3?2:0;
        px(c,12,4,9,7,ivory);px(c,10,3,13,3,navy);px(c,13,9,7,2,0xff171d27);
        px(c,9,12,16,11,navy);px(c,7,14,4,8,ivory);px(c,22,14,4,8,ivory);
        px(c,12,19,10,3,red);px(c,11,23,6,8,navy);px(c,18,23,6,8,navy);
        px(c,10+step,30,7,7,navy);px(c,18-step,30,7,7,navy);
        px(c,9+step,36,8,2,gold);px(c,18-step,36,8,2,gold);
        // Formal war banner and precise katana line distinguish the duelist.
        line(c,6,13,2,23,red);line(c,2,23,7,29,red);
        int arm=f==5?8:f==6?13:f==4?-5:f==7?-2:0;
        line(c,22,17,27+arm,14,ivory);line(c,27+arm,14,35+arm,7,steel);
        line(c,20,17,24,14,gold);
        if(f==5){line(c,22,18,32,5,steel);line(c,31,5,36,1,steel);}
        if(f==6){line(c,22,16,34,23,steel);line(c,33,23,38,25,steel);}if((f==5||f==6)&&(attackCount&1)==1)line(c,27,13,36,13,red);
        if(phase){line(c,4,10,1,29,red);line(c,6,11,3,31,gold);}
        if(f==7){px(c,6,27,20,8,navy);px(c,2,33,9,4,ivory);}
        if(f==8){px(c,9,11,17,12,0xff7d8995);px(c,13,5,8,3,ivory);}
        if(f==9){px(c,3,31,27,6,navy);line(c,22,30,35,36,steel);}
        if(f==0||f==1){line(c,24,14,29,10+(int)(Math.sin(t*2)*2),gold);}
    }
    private static void firstAsh(Canvas c,int f,boolean phase,float t,int attackCount){
        int cinder=0xff342d2b,ash=0xff65504a,flame=0xffd17b42,hot=0xffffc06a,bone=0xffa99a82;
        int flare=f==5?8:f==6?13:f==4?-4:f==7?-2:0;
        // Primordial kiln spirit: hollow crown, ember ribs, and streaming ash mantle.
        px(c,11,5,11,7,cinder);px(c,13,2,7,4,ash);px(c,14,8,7,2,hot);
        px(c,9,13,17,15,cinder);px(c,12,15,11,2,flame);px(c,13,19,9,2,hot);
        px(c,11,28,6,8,ash);px(c,19,28,6,8,ash);
        px(c,7,15,4,13,bone);px(c,24,15,4,13,bone);
        for(int i=0;i<5;i++){
            int yy=10+i*5;
            line(c,8,yy,2-flare/2,yy-4,ash);line(c,25,yy,31+flare/2,yy-5,flame);
        }
        line(c,22,17,28+flare,10,flame);line(c,28+flare,10,35+flare,4,hot);
        if(phase){px(c,4,2,3,8,hot);px(c,27,0,4,10,flame);px(c,15,0,3,7,hot);}
        if(f==5||f==6){line(c,8,16,1-flare,8,hot);line(c,25,16,35+flare,7,hot);if((attackCount&1)==1){line(c,16,3,16,0,hot);line(c,16,0,8,6,flame);}}
        if(f==7){px(c,6,25,21,10,cinder);px(c,2,33,9,4,ash);}
        if(f==8){px(c,9,11,18,16,ash);px(c,14,5,8,4,hot);}
        if(f==9){px(c,3,31,27,6,cinder);line(c,16,26,16,39,flame);}
        if(Math.sin(t*7)>0.45){px(c,14,12,3,2,hot);}
    }
    private static void guardian(Canvas c,int f,boolean phase,int attackCount){
        int armor=0xff292b32,edge=0xff66615a,light=0xff9b8060,red=0xff81343a,steel=0xffc0b7a5;
        int leg=f==2?-1:f==3?1:0,lean=f==4||f==5?2:f==6?-2:0;
        // Gate captain: heavy helmet, broad pauldrons, ward shield and naginata.
        px(c,11,3,10,2,edge);px(c,10,5,12,6,armor);px(c,12,4,8,1,light);
        px(c,13,7,6,2,0xff171a20);px(c,14,8,4,1,0xffd2a66c);
        px(c,8,11,16,10,armor);px(c,6,12,5,7,edge);px(c,21,12,5,7,edge);
        px(c,10,12,12,2,edge);px(c,12,15,8,2,0xff171a20);
        px(c,13,18,6,3,red);px(c,14,21,4,3,0xff53252d);
        px(c,10,22,5,9,armor);px(c,17,22,5,9,armor);
        px(c,9+leg,30,6,7,0xff1a1c22);px(c,17-leg,30,6,7,0xff1a1c22);
        px(c,8+leg,36,8,2,edge);px(c,16-leg,36,8,2,edge);
        // Shield is the defining left-side silhouette.
        int shieldY=f==4?10:f==5?12:13;
        px(c,2,shieldY,5,15,0xff554b43);px(c,1,shieldY+2,2,11,light);
        px(c,3,shieldY+3,3,2,0xff9b896b);px(c,3,shieldY+9,3,2,0xff9b896b);
        if(phase){line(c,2,shieldY+3,6,shieldY+12,red);line(c,6,shieldY+3,2,shieldY+12,red);}
        int weaponY=f==4?13:f==5?7:f==6?18:11;
        line(c,23,weaponY,31,weaponY-7,light);line(c,31,weaponY-7,34,weaponY-10,steel);
        line(c,30,weaponY-9,35,weaponY-12,steel);
        if(f==5||f==6){line(c,21,17,31,8,0xffd8c8a4);line(c,30,8,35,5,steel);}
        if(f==7){px(c,8,26,15,4,0xff1c1d22);px(c,4,30,9,5,0xff51483f);}
        if(f==8){px(c,9,10,14,13,0xff77716a);px(c,13,6,7,3,light);}
        if(f==9){px(c,7,29,20,6,armor);px(c,1,31,8,5,edge);line(c,22,30,33,36,light);}
    }
    private static void abbot(Canvas c,int f,boolean phase,float t,int attackCount){
        int robe=0xff253e47,mid=0xff41666a,edge=0xff91b5a8,teal=0xff54c2bb,gold=0xff98784d;
        int floatY=(f==0||f==1)?((int)(Math.sin(t*3)*1.2)):0;
        px(c,13,4+floatY,7,7,0xff9ab7a9);px(c,11,5+floatY,11,5,0xff15262d);
        px(c,12,3+floatY,9,2,0xff15262d);px(c,13,9+floatY,7,2,0xffd1c8a9);
        px(c,10,12+floatY,13,13,robe);px(c,7,15+floatY,6,13,mid);px(c,21,15+floatY,6,13,mid);
        px(c,11,16+floatY,11,3,edge);px(c,13,21+floatY,7,3,0xff172b32);
        px(c,10,25+floatY,13,8,robe);px(c,8,32+floatY,17,4,0xff1b3038);
        px(c,7,35+floatY,19,2,edge);
        // Chain and censer animate through cast, sweep, and recovery frames.
        int cx=f==4?25:f==5?30:f==6?32:f==7?24:26;
        int cy=f==4?17:f==5?22:f==6?13:f==7?25:28;
        line(c,22,16,cx,cy,gold);line(c,cx,cy,cx+2,cy+3,gold);
        px(c,cx,cy+3,4,4,0xff725b42);px(c,cx+1,cy+2,2,2,teal);
        if(f==5||f==6){line(c,cx,cy,cx+5,cy-7,teal);line(c,cx+3,cy-6,cx+8,cy-8,edge);}
        if(phase){px(c,8,11,17,1,teal);px(c,6,12,2,17,0x9954c2bb);px(c,26,12,2,17,0x9954c2bb);}
        if(f==7){px(c,8,28,18,6,robe);px(c,4,31,10,3,mid);}
        if(f==8){px(c,10,13,13,13,0xff76958d);px(c,14,5,6,4,edge);}
        if(f==9){px(c,5,30,24,5,robe);px(c,1,34,8,3,mid);px(c,27,31,6,4,gold);}
    }
    private static void general(Canvas c,int f,boolean phase,int attackCount){
        int blue=0xff263e5b,edge=0xff7187a0,ivory=0xffc8c0ac,steel=0xffcbd4d9,gold=0xff9c805c;
        int step=f==2?-2:f==3?2:0;
        px(c,12,3,9,2,gold);px(c,11,5,11,6,0xff202936);px(c,13,7,7,2,0xff151d29);
        px(c,9,12,15,10,blue);px(c,7,13,5,7,edge);px(c,21,13,5,7,edge);
        px(c,12,13,10,2,ivory);px(c,14,17,7,2,gold);
        // Torn ivory mantle trails left and changes shape by pose.
        px(c,5,12,5,12,ivory);px(c,3,22,6,7,0xff8c8c89);
        px(c,7,27,4,6,ivory);px(c,11,22,4,8,0xff8c8c89);
        px(c,11,22,5,9,blue);px(c,18,22,5,9,blue);
        px(c,10+step,30,6,7,0xff171d27);px(c,18-step,30,6,7,0xff171d27);
        px(c,9+step,36,8,2,gold);px(c,17-step,36,8,2,gold);
        int sy=f==4?4:f==5?11:f==6?18:f==7?15:10;
        line(c,22,17,30,sy,steel);line(c,30,sy,35,sy-5,steel);
        line(c,20,17,24,14,gold);
        if(f==5){line(c,21,19,31,7,steel);line(c,30,7,35,3,steel);}
        if(f==6){line(c,22,14,33,21,steel);line(c,32,20,36,23,steel);}
        if(phase){line(c,6,12,3,27,0xff82a8d0);line(c,7,13,4,31,0xff82a8d0);}
        if(f==7){px(c,7,27,17,6,blue);px(c,3,32,10,4,ivory);}
        if(f==8){px(c,9,11,16,12,0xff697b8d);px(c,14,5,7,3,ivory);}
        if(f==9){px(c,5,29,23,6,blue);px(c,2,34,10,3,ivory);line(c,23,31,34,36,steel);}
    }
}
