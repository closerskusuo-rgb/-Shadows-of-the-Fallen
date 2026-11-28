package com.shadows.fallen;

import android.graphics.Canvas;
import android.graphics.Paint;

/** Distinct low-resolution silhouettes for the regular enemy roster. */
final class PixelEnemySprites {
    private static final int U=3;
    private static final Paint P=new Paint();
    private PixelEnemySprites(){}

    private static void block(Canvas c,int x,int y,int w,int h,int color){
        P.setColor(color);P.setStyle(Paint.Style.FILL);
        c.drawRect(x*U,y*U,(x+w)*U,(y+h)*U,P);
    }
    private static void stroke(Canvas c,int x1,int y1,int x2,int y2,int color){
        P.setColor(color);P.setStrokeWidth(U);P.setStrokeCap(Paint.Cap.SQUARE);
        c.drawLine(x1*U,y1*U,x2*U,y2*U,P);
    }
    static void draw(Canvas c,float x,float baseline,float scale,int kind,float time,
                     float stride,float wind,float active,float flash){
        c.save();c.translate(x-16*U*scale,baseline-40*U*scale);c.scale(scale,scale);
        int dark=0xff20232a,skin=0xffb28a70,steel=0xffb9b5a8;
        int step=(int)Math.signum(stride);
        if(flash>0){block(c,9,9,14,22,0xffe4d9c8);block(c,12,4,8,6,0xffffffff);}
        else switch(kind){
            case 0: // Hollow Peasant: hunched, torn sleeves, farm sickle.
                block(c,12,5,8,7,skin);block(c,10,4,12,3,0xff55443b);
                block(c,9,13,14,12,0xff625047);block(c,7,16,4,9,0xff806858);
                block(c,21,16,5,8,0xff806858);block(c,10,25,5,10,dark);
                block(c,18,25,5,10,dark);stroke(c,23,19,29,11,0xffa9a08c);
                stroke(c,29,11,32,9,steel);block(c,8,35,8,2,0xff3c332f);block(c,18,35,8,2,0xff3c332f);break;
            case 1: // Ashen Guard: helmet, shoulder plates and short blade.
                block(c,11,3,10,3,0xff77736a);block(c,12,6,8,6,0xffa28b70);
                block(c,8,12,16,13,0xff46515b);block(c,6,13,5,8,0xff858174);
                block(c,21,13,5,8,0xff858174);block(c,12,16,9,3,0xff252a31);
                block(c,10,25,6,10,dark);block(c,18,25,6,10,dark);
                stroke(c,24,17,31,10,steel);stroke(c,30,9,33,7,steel);break;
            case 2: // Tide Wraith: floating robe and trailing water tendrils.
                block(c,13,4,7,7,0xff9cc8bd);block(c,11,12,12,10,0xff315c63);
                block(c,8,19,18,8,0xff477f83);block(c,5,25,7,8,0xff477f83);
                block(c,21,24,8,9,0xff477f83);block(c,10,32,5,4,0xff25464e);
                block(c,19,31,5,5,0xff25464e);stroke(c,7,17,2,27,0xff70b7b0);
                stroke(c,26,16,31,26,0xff70b7b0);break;
            case 3: // Iron Penitent: oversized bell-shaped helm and chained maul.
                block(c,9,3,14,8,0xff8c7558);block(c,11,6,10,5,0xff282a2e);
                block(c,7,13,18,15,0xff75604b);block(c,5,14,5,9,0xffa28a68);
                block(c,22,14,5,9,0xffa28a68);block(c,10,28,6,8,dark);
                block(c,19,28,6,8,dark);stroke(c,25,21,30,27,0xff9a805c);
                block(c,28,26,6,7,0xffb59b72);break;
            case 7: // Bell Husk: narrow skeletal frame with antler-like bell prongs.
                block(c,13,6,7,7,0xffb6a78e);block(c,11,14,11,13,0xff756455);
                block(c,9,27,5,8,dark);block(c,19,27,5,8,dark);
                stroke(c,13,13,6,4,0xffc9b99c);stroke(c,6,4,4,1,steel);
                stroke(c,19,13,26,4,0xffc9b99c);stroke(c,26,4,28,1,steel);
                block(c,14,18,5,3,0xff332e2a);break;
            case 8: // Drowned Acolyte: hood and ritual staff.
                block(c,10,4,13,9,0xff253b3e);block(c,13,7,7,5,0xff9db1a0);
                block(c,9,14,15,15,0xff42615b);block(c,12,28,5,8,dark);
                block(c,19,28,5,8,dark);stroke(c,24,14,30,4,0xff9d8966);
                block(c,28,2,4,4,0xffb5a17a);break;
            case 9: // Shrine Leech: low, many-legged crawler.
                block(c,9,17,18,11,0xff3c382f);block(c,13,11,11,8,0xff6b5942);
                block(c,16,13,3,3,0xffd3a45f);block(c,22,13,3,3,0xffd3a45f);
                for(int i=0;i<4;i++){stroke(c,11+i*4,25,5+i*2,34,0xff9b8060);stroke(c,12+i*4,25,17+i*4,34,0xff9b8060);}
                block(c,8,19,4,4,0xff9a5547);break;
            case 10: // Bellbound Archer: hood, bow and quiver.
                block(c,12,4,9,9,0xff80623d);block(c,10,13,13,15,0xff66513a);
                block(c,11,28,5,8,dark);block(c,19,28,5,8,dark);
                stroke(c,23,13,29,28,0xffc2a06b);stroke(c,29,28,23,34,0xffc2a06b);
                stroke(c,26,14,26,29,steel);block(c,7,13,3,12,0xff9b7650);
                block(c,14,16,5,2,0xffc5a06b);break;
            case 11: // Mimic: chest-bodied ambusher with hinged jaw and teeth.
                block(c,5,15,26,15,0xff68472f);block(c,7,10,22,7,0xff997044);
                block(c,9,13,5,4,0xffe4bd65);block(c,22,13,5,4,0xffe4bd65);
                block(c,12,23,3,4,0xffeee0c8);block(c,20,23,3,4,0xffeee0c8);
                stroke(c,8,29,4,36,0xff49362d);stroke(c,27,29,31,36,0xff49362d);
                block(c,14,17,5,3,0xff2a2020);break;
            default:
                block(c,12,5,9,8,skin);block(c,9,14,15,14,0xff76594a);
                block(c,11,28,6,8,dark);block(c,19,28,6,8,dark);
        }
        // Telegraph pose: silhouette leans into the attack; active frame flashes a clear accent.
        if(wind>0){block(c,8,2,16,2,0xffd18b54);stroke(c,25,15,31,9,0xffffc17b);}
        if(active>0){block(c,3,15,3,8,0xffffb46d);block(c,29,15,3,8,0xffffb46d);}
        c.restore();
    }
}
