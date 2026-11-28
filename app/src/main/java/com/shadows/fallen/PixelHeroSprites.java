package com.shadows.fallen;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import java.io.InputStream;

/** Bitmap-backed Nameless Ronin atlas. 48x64 cells, 5 columns, 3 rows. */
final class PixelHeroSprites {
    private static final int CELL_W=48, CELL_H=64, COLS=5;
    private static Bitmap atlas;
    private static final Paint pixelPaint=new Paint();
    private static final Rect source=new Rect();
    private static final RectF target=new RectF();
    static {
        pixelPaint.setFilterBitmap(false);
        pixelPaint.setAntiAlias(false);
        pixelPaint.setDither(false);
    }
    private PixelHeroSprites(){}
    static void load(Context context){
        if(atlas!=null&&!atlas.isRecycled())return;
        try(InputStream in=context.getAssets().open("nameless_ronin_atlas.png")){
            BitmapFactory.Options options=new BitmapFactory.Options();
            options.inScaled=false;
            atlas=BitmapFactory.decodeStream(in,null,options);
        }catch(Exception ignored){atlas=null;}
    }
    static void draw(Canvas c,float x,float baseline,float time,boolean running,boolean facingLeft,
                     boolean resting,float attack,float attackDuration,float dodge,int loadTier,
                     float jumpHeight,float jumpVelocity,float landing,boolean jumpAttack,float criticalStab,
                     int weaponStyle,boolean heavyAttack){
        if(atlas==null){drawFallback(c,x,baseline);return;}
        int frame;
        if(resting) frame=10;
        else if(dodge>0) frame=8;
        else if(criticalStab>0) frame=3;
        else if(jumpHeight>0&&jumpAttack&&attack>0) frame=7;
        else if(jumpHeight>0&&jumpVelocity>250f) frame=6;
        else if(jumpHeight>0) frame=7;
        else if(landing>0) frame=9;
        else if(attack>0){
            if(heavyAttack)frame=5;
            else frame=(attackDuration>0&&1f-attack/attackDuration>.72f)?4:3;
        }else if(running) frame=(((int)(time*8f)&1)==0)?1:2;
        else frame=0;
        int col=frame%COLS,row=frame/COLS;
        source.set(col*CELL_W,row*CELL_H,(col+1)*CELL_W,(row+1)*CELL_H);
        float dw=72f,dh=96f;
        target.set(x-dw*.5f,baseline-jumpHeight-dh,x+dw*.5f,baseline-jumpHeight);
        c.save();
        if(facingLeft)c.scale(-1f,1f,x,baseline-jumpHeight-dh*.5f);
        c.drawBitmap(atlas,source,target,pixelPaint);
        c.restore();
    }
    private static void drawFallback(Canvas c,float x,float baseline){
        Paint p=new Paint();p.setColor(0xff30394a);
        c.drawRect(x-12,baseline-70,x+12,baseline-18,p);
        p.setColor(0xff87343a);c.drawRect(x-18,baseline-62,x-11,baseline-35,p);
        p.setColor(0xffb18c53);c.drawRect(x-5,baseline-88,x+8,baseline-82,p);
        p.setColor(0xff202936);c.drawRect(x-11,baseline-18,x-3,baseline,p);c.drawRect(x+4,baseline-18,x+12,baseline,p);
    }
}
