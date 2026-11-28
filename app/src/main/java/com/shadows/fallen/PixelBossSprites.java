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
                     boolean phaseTwo){
        int frame;
        if(flash>0) frame=8;
        else if(active>0) frame=(active>0.17f?5:6);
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
        drawFrame(canvas,kind,frame,phaseTwo,time);
        canvas.restore();
    }

    static void drawDeath(Canvas canvas,float x,float baseline,float scale,int kind,float elapsed){
        float t=Math.min(1f,elapsed/1.65f);
        float unit=PX*scale;
        canvas.save();
        canvas.translate(x-16*unit,baseline-(40-5*t)*unit);
        canvas.scale(scale,scale);
        drawFrame(canvas,kind,9,false,elapsed);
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
    private static void drawFrame(Canvas c,int kind,int f,boolean phase,float t){
        if(kind==4) guardian(c,f,phase);
        else if(kind==5) abbot(c,f,phase,t);
        else general(c,f,phase);
    }
    private static void guardian(Canvas c,int f,boolean phase){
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
    private static void abbot(Canvas c,int f,boolean phase,float t){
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
    private static void general(Canvas c,int f,boolean phase){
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
