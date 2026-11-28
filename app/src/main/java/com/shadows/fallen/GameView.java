package com.shadows.fallen;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.MotionEvent;
import android.view.View;
import java.util.ArrayList;
import java.util.List;

/** Original three-stage 2D samurai action prototype. */
public class GameView extends View {
    private static final int W=960,H=540;
    private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final SharedPreferences save;
    private final boolean combatTestMode;
    private final List<Foe> foes=new ArrayList<>();
    private final List<Chest> chests=new ArrayList<>();
    private long last=System.nanoTime();
    private float sx=1,sy=1,heroX=150,hp=100,st=100,cam=0,invuln=0,attack=0,dodge=0,dodgeVelocity=0,facing=1,parryWindow=0,attackCd=0,healCd=0,hitStop=0,worldTime=0,jumpHeight=0,jumpVelocity=0,landing=0,criticalStab=0;
    private int scene=0,souls=0,banked=0,flasks=0,healingCapacity=3,checkpoint=0,ownedWeapons=1;
    private int level=1,vigor=0,endurance=0,strength=0,dexterity=0,weaponUpgrade=0,serviceMenu=0,discoveredBonfires=1,armorSet=0,ownedArmors=1;
    private int ownedRings=15,ringPage=0;
    private boolean hasHomuraUtsuwa=false;
    private final int[] ringSlots={0,1,2,3};
    private float maxHp=100f,maxSt=100f;
    private boolean left=false,right=false,dead=false,won=false,started=false,heavy=false,bossAwake=false,attackHitConsumed=false,resting=false,jumpAttack=false;
    private int leftPointer=-1,rightPointer=-1,joystickPointer=-1;
    private float joystickX=0,joystickY=0;
    private String banner="THE ASHEN OUTSKIRTS"; private float bannerT=4;
    private Foe boss;
    private KatanaLoadout.Weapon weapon=KatanaLoadout.Weapon.WORN_KATANA;
    private KatanaLoadout.Profile weaponProfile(){return KatanaLoadout.profile(weapon);}
    private EquipmentLoadout.LoadTier currentLoadTier(){return EquipmentLoadout.tier(armorSet,weapon,endurance);}
    public GameView(Context c){this(c,false);}
    public GameView(Context c,boolean testMode){super(c);PixelHeroSprites.load(c);combatTestMode=testMode;setFocusable(true);save=c.getSharedPreferences("ashen_oath_save",Context.MODE_PRIVATE);banked=save.getInt("souls",0);checkpoint=save.getInt("checkpoint",0);scene=checkpoint;discoveredBonfires=FastTravelRegistry.discover(save.getInt("discovered_bonfires",1),Math.max(0,Math.min(2,scene)));ownedWeapons=save.getInt("weapons",1)|1;weapon=KatanaLoadout.Weapon.values()[Math.max(0,Math.min(2,save.getInt("equipped_weapon",0)))];if(combatTestMode){weapon=KatanaLoadout.Weapon.WORN_KATANA;ownedWeapons=1;}vigor=save.getInt("vigor",0);endurance=save.getInt("endurance",0);strength=save.getInt("strength",0);dexterity=save.getInt("dexterity",0);level=RpgProgression.level(vigor,endurance,strength,dexterity);weaponUpgrade=save.getInt("weapon_upgrade",0);armorSet=Math.max(0,Math.min(EquipmentLoadout.count()-1,save.getInt("armor_set",0)));ownedArmors=save.getInt("owned_armors",1)|1;ownedRings=save.getInt("owned_rings",15);hasHomuraUtsuwa=save.getBoolean("has_homura_utsuwa",false);healingCapacity=Math.max(3,Math.min(5,save.getInt("homura_capacity",3)));for(int i=0;i<4;i++)ringSlots[i]=Math.max(0,Math.min(RingLoadout.count()-1,save.getInt("ring_slot_"+i,i)));maxHp=RpgProgression.maxHealth(vigor)*RingLoadout.maxHealthMultiplier(ringSlots);maxSt=RpgProgression.maxStamina(endurance)*RingLoadout.maxStaminaMultiplier(ringSlots);if(combatTestMode){maxHp=100;maxSt=100;}spawnScene();}
    private void fill(Canvas c,int col){p.setColor(col);p.setStyle(Paint.Style.FILL);}
    private void rect(Canvas c,float a,float b,float d,float e,int col){fill(c,col);c.drawRect(a,b,d,e,p);}
    private void round(Canvas c,float a,float b,float d,float e,float r,int col){fill(c,col);c.drawRoundRect(a,b,d,e,r,r,p);}
    private void line(Canvas c,float a,float b,float d,float e,float sw,int col){fill(c,col);p.setStrokeWidth(sw);p.setStrokeCap(Paint.Cap.ROUND);c.drawLine(a,b,d,e,p);}
    private void txt(Canvas c,String s,float x,float y,float z,int col){fill(c,col);p.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));p.setTextSize(z);c.drawText(s,x,y,p);}
    private boolean isBoss(int k){return k==4||k==5||k==6;}
    private void spawnScene(){
        discoveredBonfires=FastTravelRegistry.discover(discoveredBonfires,Math.max(0,Math.min(2,scene)));save.edit().putInt("discovered_bonfires",discoveredBonfires).apply();
        foes.clear();chests.clear();heroX=150;hp=maxHp;st=maxSt;dead=false;won=false;flasks=hasHomuraUtsuwa?healingCapacity:0;serviceMenu=0;bossAwake=false;boss=null;jumpHeight=0;jumpVelocity=0;landing=0;jumpAttack=false;
        if(combatTestMode){heroX=180;cam=0;foes.add(new Foe(650,3000,0,"TRAINING DUMMY",12));setBanner("COMBAT TEST ARENA — WORN KATANA");return;}
        if(scene==0){foes.add(new Foe(470,48,11,"HOLLOW PEASANT",0));foes.add(new Foe(690,68,16,"ASHEN GUARD",1));foes.add(new Foe(900,42,13,"BELL HUSK",7));boss=new Foe(1160,300,22,"THE HOLLOW GUARDIAN",4);chests.add(new Chest(340,false));chests.add(new Chest(820,true));setBanner("ASHEN OUTSKIRTS — THE VILLAGE THAT WAITS");}
        else if(scene==1){foes.add(new Foe(450,72,15,"DROWNED ACOLYTE",8));foes.add(new Foe(680,60,13,"TIDE WRAITH",2));foes.add(new Foe(900,86,19,"SHRINE LEECH",9));boss=new Foe(1160,360,24,"THE DROWNED ABBOT",5);chests.add(new Chest(390,true));chests.add(new Chest(830,false));setBanner("SUNKEN TEMPLE — THE PRAYER BENEATH THE WATER");}
        else{foes.add(new Foe(450,58,17,"BELLBOUND ARCHER",10));foes.add(new Foe(680,100,22,"IRON PENITENT",3));foes.add(new Foe(900,76,18,"ASHEN DUELIST",1));boss=new Foe(1160,440,26,"THE ASHEN GENERAL",6);chests.add(new Chest(390,false));chests.add(new Chest(850,true));setBanner("BELL TOWER — THE LAST ORDER");}
        foes.add(boss);
    }
    private void setBanner(String s){banner=s;bannerT=3.2f;}
    @Override protected void onDraw(Canvas raw){super.onDraw(raw);sx=getWidth()/(float)W;sy=getHeight()/(float)H;Canvas c=raw;c.save();c.scale(sx,sy);long now=System.nanoTime();float dt=Math.min(.033f,(now-last)/1e9f);last=now;if(started&&!dead&&!won)update(dt);drawWorld(c);c.restore();postInvalidateDelayed(16);}
    private void update(float dt){
        worldTime+=dt;if(hitStop>0){hitStop-=dt;return;}invuln=Math.max(0,invuln-dt);attack=Math.max(0,attack-dt);dodge=Math.max(0,dodge-dt);parryWindow=Math.max(0,parryWindow-dt);criticalStab=Math.max(0,criticalStab-dt);attackCd=Math.max(0,attackCd-dt);healCd=Math.max(0,healCd-dt);bannerT=Math.max(0,bannerT-dt);landing=Math.max(0,landing-dt);st=Math.min(maxSt,st+18f*EquipmentLoadout.staminaRecoveryMultiplier(armorSet,currentLoadTier())*RingLoadout.staminaRecoveryMultiplier(ringSlots)*dt);
        if(jumpVelocity!=0||jumpHeight>0){jumpHeight+=jumpVelocity*dt;jumpVelocity-=1050f*dt;if(jumpHeight<=0){jumpHeight=0;jumpVelocity=0;landing=.18f;}}
        if(dodge>0){heroX+=dodgeVelocity*dt;resting=false;}else{dodgeVelocity=0;if(left){heroX-=210f*EquipmentLoadout.movementMultiplier(currentLoadTier())*RingLoadout.movementMultiplier(ringSlots)*dt;facing=-1;resting=false;}if(right){heroX+=210f*EquipmentLoadout.movementMultiplier(currentLoadTier())*RingLoadout.movementMultiplier(ringSlots)*dt;facing=1;resting=false;}}heroX=Math.max(45,Math.min(1250,heroX));cam=Math.max(0,Math.min(380,heroX-430));
        for(Foe f:foes){if(combatTestMode&&f.kind==12){f.flash=Math.max(0,f.flash-dt);continue;}if(f.deathTimer>0){f.deathTimer=Math.max(0,f.deathTimer-dt);f.deathElapsed+=dt;}if(f.hp<=0)continue;boolean b=isBoss(f.kind);if(b&&!bossAwake)continue;float ad=Math.abs(heroX-f.x);f.flash=Math.max(0,f.flash-dt);f.wind=Math.max(0,f.wind-dt);f.cool=Math.max(0,f.cool-dt);f.stun=Math.max(0,f.stun-dt);f.parryStagger=Math.max(0,f.parryStagger-dt);f.phaseFlash=Math.max(0,f.phaseFlash-dt);f.active=Math.max(0,f.active-dt);f.recover=Math.max(0,f.recover-dt);if(f.deathTimer>0){f.deathTimer=Math.max(0,f.deathTimer-dt);f.deathElapsed+=dt;continue;}if(f.hp<=0)continue;if(f.stun>0){f.wind=0;continue;}
            float reach=b?(f.kind==5?215:132):(f.kind==10?260:f.kind==3?92:f.kind==2?72:78);
            if(ad>reach+10)f.x+=Math.signum(heroX-f.x)*f.speed*dt;else if(f.cool<=0&&f.wind<=0){
                if(f.kind==4)f.wind=f.phaseTwo?.62f:.92f;
                else if(f.kind==5)f.wind=f.phaseTwo?1.18f:.82f;
                else if(f.kind==6)f.wind=(f.attackCount%3==2)?.82f:.48f;
                else f.wind=f.kind==10?.9f:f.kind==2?.42f:.58f;
                f.windDuration=f.wind;
            }
            // Resolve an enemy strike during its active frames, never on the wind-up transition.
            if(f.active>0&&!f.attackResolved){
                f.attackResolved=true;
                if(ad<reach+34&&dodge<=0&&invuln<=0){
                    if(parryWindow>0&&Math.signum(f.x-heroX)==facing){
                        parryWindow=0;f.stun=b?1.55f:1.25f;f.parryStagger=b?1.35f:1.10f;f.wind=0;f.active=0;f.recover=b?.85f:.55f;f.flash=.22f;souls+=b?8:4;hitStop=.12f;setBanner("PERFECT PARRY — STAGGER! PRESS ATTACK TO STAB");
                    }else{
                        hp-=f.damage*EquipmentLoadout.damageTakenMultiplier(armorSet)*RingLoadout.damageTakenMultiplier(ringSlots);invuln=.68f;if(hp<=0)fall();
                    }
                }
            }
            if(f.wind>0&&f.wind<.17f&&f.cool<=0){
                f.attackCount++;
                f.active=f.kind==5?.34f:f.kind==6?.16f:.22f;
                f.attackResolved=false;
                f.recover=f.kind==4?.62f:f.kind==5?.78f:f.kind==6?.42f:.25f;
                f.cool=f.kind==4?(f.phaseTwo?.92f:1.42f):f.kind==5?(f.phaseTwo?1.9f:1.55f):f.kind==6?(f.attackCount%3==0?1.15f:.48f):(f.kind==10?1.75f:1.25f);
            }
            float phaseGate=f.kind==5?.50f:f.kind==6?.60f:.55f;
            if(b&&f.hp<f.max*phaseGate&&!f.phaseTwo){f.phaseTwo=true;f.phaseFlash=.9f;f.speed*=1.35f;f.damage+=5;f.cool=.55f;setBanner(f.kind==4?"THE WARD SPLINTERS — PHASE II":f.kind==5?"THE CENSER BREAKS — PHASE II":"THE GENERAL REMEMBERS — PHASE II");}
        }
        if(!combatTestMode&&!bossAwake){boolean adds=false;for(Foe f:foes)if(!isBoss(f.kind)&&f.hp>0)adds=true;if(!adds){bossAwake=true;setBanner(boss.name+" — BOSS ENCOUNTER");}}
        if(attack>0&&!attackHitConsumed){boolean didHit=false;KatanaLoadout.Profile wp=weaponProfile();float attackReach=wp.reach+(jumpAttack?18f:0f);float attackDamage=(heavy?wp.heavyDamage:wp.lightDamage)*RpgProgression.damageMultiplier(strength,dexterity,weaponUpgrade)*RingLoadout.damageMultiplier(ringSlots);if(jumpAttack)attackDamage*=1.12f;for(Foe f:foes)if(f.hp>0&&(!isBoss(f.kind)||bossAwake)&&Math.abs(f.x-heroX)<attackReach&&((f.x-heroX)*facing>=-12)&&(f.flash<=0||(criticalStab>0&&f.parryStagger>0))){boolean execute=criticalStab>0&&f.parryStagger>0&&Math.abs(f.x-heroX)<105;float damage=execute?(isBoss(f.kind)?f.max*.24f:f.hp):attackDamage;f.hp=Math.max(0,f.hp-damage);f.flash=execute?.48f:.34f;f.stun=execute?0:(heavy?wp.stagger*.24f:.24f);if(execute){f.parryStagger=0;f.stun=0;f.flash=.62f;criticalStab=0;hitStop=.16f;setBanner("CRITICAL STAB!");}else hitStop=.045f;didHit=true;if(f.hp==0){if(isBoss(f.kind)){f.deathTimer=1.65f;f.deathElapsed=0;int ringReward=f.kind==4?4:f.kind==5?5:6;if((ownedRings&(1<<ringReward))==0){ownedRings|=1<<ringReward;save.edit().putInt("owned_rings",ownedRings).apply();setBanner("BOSS RELIC — "+RingLoadout.ring(ringReward).name.toUpperCase());}}else if(f.kind==11&&(ownedRings&(1<<8))==0){ownedRings|=1<<8;save.edit().putInt("owned_rings",ownedRings).apply();setBanner("MIMIC RELIC — "+RingLoadout.ring(8).name.toUpperCase());}souls+=(int)((isBoss(f.kind)?300:35+f.kind*10)*RingLoadout.soulsMultiplier(ringSlots));setBanner(isBoss(f.kind)?"BOSS DEFEATED":"FOE VANQUISHED");}}if(didHit)attackHitConsumed=true;}
        boolean clear=true;for(Foe f:foes)if(f.hp>0||f.deathTimer>0)clear=false;if(clear&&!combatTestMode){if(scene<2){scene++;checkpoint=scene;save.edit().putInt("checkpoint",checkpoint).apply();spawnScene();}else{won=true;banked+=souls;save.edit().putInt("souls",banked).apply();setBanner("THE BELL IS SILENT");}}
    }
    private void fall(){dead=true;banked=Math.max(0,banked+souls/2);souls=0;save.edit().putInt("souls",banked).apply();}
    private void drawWorld(Canvas c){if(combatTestMode){rect(c,0,0,W,H,0xff10151d);rect(c,0,205,W,425,0xff202a35);rect(c,0,425,W,540,0xff171b22);for(int i=0;i<16;i++){float x=i*90-(cam*.35f%90);rect(c,x,420,x+1,430,0xff39434a);}rect(c,0,424,W,426,0xff78634b);}else{rect(c,0,0,W,H,0xff101522);rect(c,0,235,W,425,0xff202838);fill(c,0xffbd8760);c.drawCircle(785,100,42,p);for(int i=0;i<9;i++){float x=i*150-((cam*.22f)%150);rect(c,x,230+(i%3)*-22,x+90,425,0xff171e2b);}}
        c.save();c.translate(-cam,0);if(combatTestMode){drawTrainingDummy(c,650);for(Foe f:foes)if(f.kind!=12)drawFoe(c,f);}else{drawGround(c);drawShrine(c);if(scene==0&&!hasHomuraUtsuwa)drawHomuraVessel(c,190);for(Chest chest:chests)drawChest(c,chest);if(scene==0)drawBlindMonk(c,270);drawServiceNpcs(c);if(scene==1)drawTempleSpirit(c,1040);if(scene==2)drawAkariEcho(c,1040);for(Foe f:foes)drawFoe(c,f);}drawHero(c);c.restore();drawHud(c);drawControls(c);if(serviceMenu>0)drawServiceMenu(c);
        if(!started)overlay(c,"SHADOWS OF THE FALLEN","A ronin walks where the bells have died.","TAP TO BEGIN");if(dead)overlay(c,"YOU HAVE FALLEN","Lost souls: half remain at the shrine.","TAP TO RISE");if(won)overlay(c,"THE BELL IS SILENT","The road beyond the tower remains unseen.","TAP TO RETURN");if(bannerT>0&&started&&!dead&&!won){round(c,300,105,660,151,7,0xbb090d14);txt(c,banner,318,135,banner.length()>34?15:22,0xffe9d7bb);}}
    private void openNearbyChest(){
        for(Chest chest:chests){
            if(!chest.opened && Math.abs(heroX-chest.x)<78){
                chest.opened=true;
                if(chest.mimic){
                    Foe mimic=new Foe(chest.x,115,19,"MIMIC",11);
                    foes.add(mimic);
                    setBanner("IT WAS NEVER TREASURE...");
                }else{
                    int reward=scene==2?180:scene==1?140:100;
                    souls+=reward;
                    if(hasHomuraUtsuwa&&flasks<healingCapacity)flasks++;
                    int chestRing=scene==0?7:scene==1?9:10;if((ownedRings&(1<<chestRing))==0){ownedRings|=1<<chestRing;save.edit().putInt("owned_rings",ownedRings).apply();setBanner("RELIC FOUND — "+RingLoadout.ring(chestRing).name.toUpperCase());}
                    if(scene==1)unlockWeapon(KatanaLoadout.Weapon.ASHEN_FANG);
                    if(scene==2)unlockWeapon(KatanaLoadout.Weapon.MOONLIT_EDGE);
                    setBanner("TREASURE FOUND  +"+reward+" SOULS");
                }
                return;
            }
        }
        setBanner("NO CHEST IN REACH");
    }
    private void drawHomuraVessel(Canvas c,float x){
        float pulse=(float)Math.sin(worldTime*3f)*2f;round(c,x-13,395,x+13,424,5,0xff4c3930);round(c,x-16,390+pulse,x+16,400+pulse,5,0xff8d6745);rect(c,x-5,383+pulse,x+5,391+pulse,0xff6e5140);fill(c,0xffffa84a);c.drawOval(x-5,393+pulse,x+5,408+pulse,p);fill(c,0x55ff9c43);c.drawCircle(x,402,17,p);
    }
    private void drawChest(Canvas c,Chest chest){
        float x=chest.x,y=425;
        if(chest.opened && !chest.mimic)return;
        int wood=chest.mimic?0xff493c35:0xff76502f;
        float mimicBreath=chest.mimic&&!chest.opened?(float)Math.sin(worldTime*3.4f)*1.8f:0f;
        float lidTwitch=chest.mimic&&!chest.opened?(float)Math.max(0,Math.sin(worldTime*1.9f))*2.5f:0f;
        rect(c,x-25,y-33+mimicBreath,x+25,y-5,wood);
        rect(c,x-27,y-39-lidTwitch,x+27,y-27+mimicBreath,chest.opened?0xff342a28:0xff9b7041);
        rect(c,x-4,y-37,x+4,y-8,0xffc2a15e);
        rect(c,x-28,y-7,x+28,y-3,0xff29252a);
        if(chest.mimic&&!chest.opened){
            fill(c,0xffd9a34e);c.drawCircle(x-10,y-31+mimicBreath,2.8f,p);c.drawCircle(x+10,y-31+mimicBreath,2.8f,p);
            line(c,x-14,y-23+mimicBreath,x+14,y-23+mimicBreath,2,0xffb98b69);
        }else if(!chest.opened){
            fill(c,0xffffd27a);c.drawCircle(x,y-32,3,p);
        }
    }
    private void drawGround(Canvas c){if(scene==0){rect(c,0,425,1500,540,0xff17130f);for(int i=0;i<8;i++){float x=170+i*165;rect(c,x,350,x+70,425,0xff29232a);rect(c,x+8,320,x+16,370,0xff40332e);}}else if(scene==1){rect(c,0,425,1500,540,0xff10252b);rect(c,0,410,1500,425,0xff28515a);for(int i=0;i<10;i++){float x=i*145;rect(c,x,330,x+95,425,0xff1a343c);fill(c,0x6658c5c0);c.drawCircle(x+50,375,7+(float)Math.sin(worldTime*3+i)*2,p);}}else{rect(c,0,425,1500,540,0xff211b18);for(int i=0;i<9;i++){float x=i*165;rect(c,x,230,x+110,425,0xff30272a);rect(c,x+15,205,x+28,255,0xff766047);}}}
    private void drawShrine(Canvas c){rect(c,65,365,110,425,0xff51413a);rect(c,56,355,120,367,0xffa56b36);float flame= (float)Math.sin(worldTime*9)*2;fill(c,0xffffa33d);c.drawOval(80-flame,330,96+flame,351,p);fill(c,0xffffe3a0);c.drawOval(83+flame*.4f,337,93-flame*.4f,351,p);fill(c,0x66ff9a38);c.drawCircle(88,344,18+(float)Math.sin(worldTime*5)*2,p);}
    private void drawHero(Canvas c){
        boolean running=left||right;
        if(landing>0){fill(c,0x557b8790);c.drawOval(heroX-23,421,heroX+23,428,p);}
        PixelHeroSprites.draw(c,heroX,425,worldTime,running,facing<0,resting,attack,
                heavy?weaponProfile().heavyDuration:weaponProfile().lightDuration,dodge,currentLoadTier().ordinal(),jumpHeight,jumpVelocity,landing,jumpAttack,criticalStab,weapon.ordinal(),heavy);
    }
    private void interactNearby(){
        if(Math.abs(heroX-88)<105){if(hasHomuraUtsuwa)flasks=healingCapacity;hp=maxHp;st=maxSt;serviceMenu=1;resting=false;left=false;right=false;setBanner("BONFIRE — THE EMBER IS RESTORED");return;}
        if(Math.abs(heroX-520)<90){serviceMenu=2;setBanner("TRADER — THE LAST MERCHANT");return;}
        if(Math.abs(heroX-760)<95){serviceMenu=3;setBanner("BLACKSMITH — TEMPER YOUR BLADE");return;}
        if(scene==0&&!hasHomuraUtsuwa&&Math.abs(heroX-190)<85){hasHomuraUtsuwa=true;flasks=healingCapacity;save.edit().putBoolean("has_homura_utsuwa",true).apply();setBanner("HOMURA NO UTSUWA — A COAL OF THE FIRST FLAME");return;}
        if(Math.abs(heroX-270)<90){setBanner(hasHomuraUtsuwa?"MONK: THE SHRINE REKINDLES ITS FIRST-FLAME COAL.":"MONK: SEEK THE VESSEL BESIDE THE SHRINE.");return;}
        openNearbyChest();
    }
    private void drawServiceNpcs(Canvas c){
        float bob=(float)Math.sin(worldTime*2.2f)*2f;
        drawServiceNpc(c,520,0xff6b5746,0xffc5a16b,"TRADER",bob);
        drawServiceNpc(c,760,0xff414c5b,0xff9b8060,"SMITH",bob);
    }
    private void drawServiceNpc(Canvas c,float x,int robe,int accent,String label,float bob){
        round(c,x-17,365+bob,x+17,424,6,robe);fill(c,0xffb18a73);c.drawCircle(x,350+bob,13,p);
        rect(c,x-15,342+bob,x+15,350+bob,0xff292a30);line(c,x+10,380+bob,x+28,407+bob,4,accent);
        round(c,x-39,325+bob,x+39,340+bob,5,0xaa171b22);txt(c,label,x-28,336+bob,11,0xffffd8a5);
    }
    private void drawServiceMenu(Canvas c){
        rect(c,0,0,W,H,0x9903070d);round(c,230,105,730,438,12,0xff202630);
        txt(c,serviceMenu==1?"BONFIRE — LEVEL UP":serviceMenu==2?"TRADER — SUPPLIES":serviceMenu==3?"BLACKSMITH — TEMPERING":serviceMenu==5?"BLACKSMITH — ARMOR":serviceMenu==6?"RELIC RINGS":"BONFIRE — FAST TRAVEL",265,143,22,0xffffd9a7);
        txt(c,"LEVEL "+level+"   SOULS "+souls,270,169,15,0xffd8c8b2);
        if(serviceMenu==1){
            round(c,575,148,695,176,5,0xff765039);txt(c,"TRAVEL",605,168,13,0xffffe4c2);
            String[] names={"VIGOR  +12 MAX HP","ENDURANCE  +8 MAX STAMINA","STRENGTH  +4% DAMAGE","DEXTERITY  +2% DAMAGE"};
            for(int i=0;i<4;i++){int cost=RpgProgression.nextLevelCost(level);round(c,265,184+i*49,695,226+i*49,6,0xff343e4b);txt(c,names[i],282,210+i*49,16,0xffeee0cb);txt(c,"UP  "+cost,600,210+i*49,14,0xffffc77b);}
        }else if(serviceMenu==4){
            for(int i=0;i<3;i++){int y=188+i*62;boolean found=FastTravelRegistry.isDiscovered(discoveredBonfires,i);boolean current=scene==i;round(c,265,y,695,y+50,6,current?0xff514332:found?0xff343e4b:0xff292d34);txt(c,FastTravelRegistry.name(i),282,y+30,17,found?0xffeee0cb:0xff777777);txt(c,current?"HERE":found?"TRAVEL":"UNKNOWN",590,y+30,13,current?0xffffd18a:found?0xffffc77b:0xff777777);}
        }else if(serviceMenu==6){
            for(int i=0;i<4;i++){int y=188+i*48;RingLoadout.Ring r=RingLoadout.ring(ringSlots[i]);round(c,265,y,695,y+40,6,0xff343e4b);txt(c,"SLOT "+(i+1)+"  "+r.name,282,y+17,15,0xffeee0cb);txt(c,r.effect,282,y+33,10,0xffbcae9a);txt(c,"CHANGE",610,y+25,11,0xffffc77b);}
            txt(c,"Tap a slot to cycle discovered rings.",282,395,12,0xffbcae9a);
        }else if(serviceMenu==5){
            round(c,575,148,695,176,5,0xff765039);txt(c,"RINGS",615,168,13,0xffffe4c2);
            for(int i=0;i<EquipmentLoadout.count();i++){EquipmentLoadout.Armor a=EquipmentLoadout.armor(i);int y=188+i*62;boolean owned=(ownedArmors&(1<<i))!=0;boolean equipped=armorSet==i;round(c,265,y,695,y+50,6,equipped?0xff514332:owned?0xff343e4b:0xff292d34);txt(c,a.name+"  WT "+(int)a.weight+"  DEF "+(int)(a.physicalDefense*100)+"%",282,y+20,15,owned?0xffeee0cb:0xff777777);txt(c,a.passive,282,y+39,10,0xffbcae9a);txt(c,equipped?"EQUIPPED":owned?"EQUIP":a.cost+" SOULS",590,y+30,11,equipped?0xffffd18a:0xffffc77b);}
        }else if(serviceMenu==2){
            round(c,265,190,695,248,6,0xff343e4b);txt(c,"HOMURA NO UTSUWA  +1 CHARGE (MAX 5)",282,216,16,0xffeee0cb);txt(c,"75 SOULS",600,216,14,0xffffc77b);
            round(c,265,260,695,318,6,0xff343e4b);txt(c,"RESTORE HEALTH + STAMINA",282,286,16,0xffeee0cb);txt(c,"45 SOULS",600,286,14,0xffffc77b);
        }else{
            round(c,575,148,695,176,5,0xff765039);txt(c,"ARMOR",615,168,13,0xffffe4c2);
            round(c,265,190,695,258,6,0xff343e4b);txt(c,"TEMPER KATANA  +8% DAMAGE",282,218,15,0xffeee0cb);txt(c,""+RpgProgression.weaponUpgradeCost(weaponUpgrade)+" SOULS",570,241,14,0xffffc77b);
            txt(c,"WEAPON REFINEMENT  "+weaponUpgrade+"/5",282,291,15,0xffd6c4ad);
        }
        round(c,390,378,570,420,7,0xff765039);txt(c,"CLOSE",450,405,17,0xffffe4c2);
    }
    private void handleServiceTouch(float x,float y){
        if(x>=380&&x<=580&&y>=370&&y<=430){serviceMenu=0;return;}
        if(serviceMenu==1&&x>=570&&x<=705&&y>=145&&y<=180){serviceMenu=4;return;}
        if(serviceMenu==3&&x>=570&&x<=705&&y>=145&&y<=180){serviceMenu=5;return;}
        if(serviceMenu==5&&x>=570&&x<=705&&y>=145&&y<=180){serviceMenu=6;return;}
        if(serviceMenu==6&&y>=180&&y<380){int slot=Math.min(3,Math.max(0,(int)((y-188)/48)));int next=RingLoadout.nextOwned(ownedRings,ringSlots[slot]);ringSlots[slot]=next;save.edit().putInt("ring_slot_"+slot,next).apply();maxHp=RpgProgression.maxHealth(vigor)*RingLoadout.maxHealthMultiplier(ringSlots);maxSt=RpgProgression.maxStamina(endurance)*RingLoadout.maxStaminaMultiplier(ringSlots);hp=Math.min(hp,maxHp);st=Math.min(st,maxSt);setBanner("RING SLOT "+(slot+1)+" — "+RingLoadout.ring(next).name.toUpperCase());return;}

        if(serviceMenu==5&&y>=180&&y<370){int choice=Math.min(EquipmentLoadout.count()-1,Math.max(0,(int)((y-188)/62)));int bit=1<<choice;EquipmentLoadout.Armor selected=EquipmentLoadout.armor(choice);if((ownedArmors&bit)==0){if(souls<selected.cost){setBanner("NOT ENOUGH SOULS");return;}souls-=selected.cost;ownedArmors|=bit;save.edit().putInt("owned_armors",ownedArmors).apply();}armorSet=choice;save.edit().putInt("armor_set",armorSet).apply();setBanner("EQUIPPED — "+selected.name.toUpperCase());return;}
        if(serviceMenu==4&&y>=180&&y<370){int destination=Math.min(2,Math.max(0,(int)((y-188)/62)));if(!FastTravelRegistry.isDiscovered(discoveredBonfires,destination)){setBanner("BONFIRE NOT YET DISCOVERED");return;}if(destination==scene){setBanner("YOU ARE ALREADY HERE");return;}scene=destination;checkpoint=destination;save.edit().putInt("checkpoint",checkpoint).apply();spawnScene();serviceMenu=0;setBanner("TRAVELLED TO "+FastTravelRegistry.name(destination).toUpperCase());return;}
        if(serviceMenu==1&&y>=180&&y<380){
            int stat=Math.min(3,Math.max(0,(int)((y-184)/49)));int cost=RpgProgression.nextLevelCost(level);
            if(souls<cost){setBanner("NOT ENOUGH SOULS");return;}
            souls-=cost;level++;
            if(stat==0){vigor++;maxHp=RpgProgression.maxHealth(vigor)*RingLoadout.maxHealthMultiplier(ringSlots);hp=Math.min(maxHp,hp+12);}
            else if(stat==1){endurance++;maxSt=RpgProgression.maxStamina(endurance)*RingLoadout.maxStaminaMultiplier(ringSlots);st=Math.min(maxSt,st+8);}
            else if(stat==2)strength++;else dexterity++;
            save.edit().putInt("vigor",vigor).putInt("endurance",endurance).putInt("strength",strength).putInt("dexterity",dexterity).apply();
            setBanner("LEVEL UP — "+new String[]{"VIGOR","ENDURANCE","STRENGTH","DEXTERITY"}[stat]);return;
        }
        if(serviceMenu==2){
            if(y>=185&&y<250){if(healingCapacity>=5||souls<75){setBanner(healingCapacity>=5?"CAPACITY FULL":"NOT ENOUGH SOULS");return;}souls-=75;healingCapacity++;flasks=healingCapacity;save.edit().putInt("homura_capacity",healingCapacity).apply();setBanner("HOMURA NO UTSUWA STRENGTHENED");}
            else if(y>=255&&y<325){if(souls<45){setBanner("NOT ENOUGH SOULS");return;}souls-=45;hp=maxHp;st=maxSt;setBanner("VITALITY RESTORED");}return;
        }
        if(serviceMenu==3&&y>=185&&y<270){int cost=RpgProgression.weaponUpgradeCost(weaponUpgrade);if(weaponUpgrade>=5){setBanner("WEAPON FULLY TEMPERED");return;}if(souls<cost){setBanner("NOT ENOUGH SOULS");return;}souls-=cost;weaponUpgrade++;save.edit().putInt("weapon_upgrade",weaponUpgrade).apply();setBanner("KATANA TEMPERED — +8% DAMAGE");}
    }
    private void drawBlindMonk(Canvas c,float x){
        float sway=(float)Math.sin(worldTime*1.35f)*2.2f;
        float breath=(float)Math.sin(worldTime*2.1f)*1.5f;
        float y=425+breath;
        // Blind Monk: bowed silhouette, ash-grey robe, prayer cord and covered eyes.
        line(c,x-8,y-34,x-13+sway,y-2,10,0xff292b30);
        line(c,x+8,y-34,x+12+sway,y-2,10,0xff292b30);
        rect(c,x-21,y-83,x+21,y-29,0xff55534e);
        line(c,x-19,y-73,x-31+sway,y-27,7,0xff777166);
        line(c,x+19,y-73,x+28+sway,y-27,7,0xff777166);
        fill(c,0xffb19c83);c.drawCircle(x,y-96,13,p);
        // Hood and blindfold are persistent character identifiers.
        fill(c,0xff37383a);Path hood=new Path();hood.moveTo(x-17,y-97);hood.quadTo(x-15,y-121,x,y-119);hood.quadTo(x+18,y-119,x+17,y-96);hood.close();c.drawPath(hood,p);
        line(c,x-10,y-94,x+10,y-94,3,0xffc9bda8);
        line(c,x+18,y-61,x+21+sway,y-5,3,0xff9a815c);
        fill(c,0xffc6aa70);c.drawCircle(x+21+sway,y-6,3,p);
        for(int i=0;i<3;i++)line(c,x-15+i*5,y-54,x-12+i*5,y-46,1,0xffc2ae8e);
    }
    private void drawAkariEcho(Canvas c,float x){
        float pulse=(float)Math.sin(worldTime*1.6f)*2.2f;
        float fade=.72f+(float)Math.sin(worldTime*1.1f)*.12f;
        int a=(int)(150*fade);
        float y=425-4+(float)Math.sin(worldTime*1.4f)*3f;
        fill(c,(a<<24)|0xffb8a6a0);c.drawOval(x-15,y-91+pulse,x+15,y-55+pulse,p);
        rect(c,x-19,y-56+pulse,x+19,y-7+pulse,(a<<24)|0xff56515a);
        line(c,x-16,y-48+pulse,x-31,y-12+pulse,5,(a<<24)|0xff82727a);
        line(c,x+16,y-48+pulse,x+29,y-10+pulse,5,(a<<24)|0xff82727a);
        fill(c,(a<<24)|0xffc9a879);c.drawCircle(x+3,y-95+pulse,4,p);
        for(int i=0;i<4;i++){float ox=(float)Math.sin(worldTime*1.8f+i)*9;fill(c,0x557cc9c2);c.drawCircle(x+ox,y-112-i*9,2,p);}
    }
    private void drawTempleSpirit(Canvas c,float x){
        float drift=(float)Math.sin(worldTime*1.7f)*5f;
        float alpha=0x55+(int)((Math.sin(worldTime*2.4f)+1)*22);
        fill(c,(((int)alpha)<<24)|0xff78c9c2);
        c.drawOval(x-13+drift,335,x+13+drift,370,p);
        c.drawOval(x-22+drift,362,x+22+drift,416,p);
        fill(c,0x998fe8df);c.drawCircle(x-5+drift,350,2,p);c.drawCircle(x+5+drift,350,2,p);
        line(c,x-9+drift,402,x-18+drift,423,2,0x6678c9c2);
        line(c,x+9+drift,402,x+18+drift,423,2,0x6678c9c2);
    }
    private void drawBossPhaseBurst(Canvas c,Foe f,float x,float y){
        float t=1f-f.phaseFlash/.9f;float radius=18f+86f*t;
        if(f.kind==4){
            fill(c,0x66e6a36c);c.drawCircle(x-29,y-65,radius*.42f,p);
            for(int i=0;i<5;i++){float a=-1.2f+i*.55f;float x1=x-28+(float)Math.cos(a)*radius*.3f;float y1=y-65+(float)Math.sin(a)*radius*.3f;float x2=x-28+(float)Math.cos(a)*radius*.72f;float y2=y-65+(float)Math.sin(a)*radius*.72f;line(c,x1,y1,x2,y2,3,0xffc68a57);}
        }else if(f.kind==5){
            fill(c,0x6676d8d1);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(4);c.drawCircle(x,y-55,radius,p);p.setStyle(Paint.Style.FILL);
            line(c,x-radius,y-8,x+radius,y-8,4,0x9976d8d1);line(c,x-radius*.82f,y-18,x+radius*.82f,y-18,2,0x8876d8d1);
        }else{
            fill(c,0x66e0b66e);c.drawArc(x-radius,y-130,x+radius,y+15,190,155,false,p);
            line(c,x-24,y-112,x+24,y-112,4,0xffd7c8b2);
        }
    }
    private void drawBossDeath(Canvas c,Foe f){
        float t=Math.min(1f,f.deathElapsed/1.65f);float x=f.x,y=425;float sink=38f*t;float fade=1f-t;
        int alpha=(int)(255*fade);int armor=(alpha<<24)|(f.kind==6?0x00344b65:f.kind==5?0x0029494c:0x004a4549);
        c.save();c.rotate((f.kind==6?1f:-1f)*t*24f,x,y-48);
        rect(c,x-25,y-88+sink,x+23,y-29+sink,armor);
        fill(c,(alpha<<24)|0x0025272b);c.drawCircle(x,y-104+sink,17,p);
        if(f.kind==4){round(c,x-48,y-86+sink,x-27,y-35+sink,4, (alpha<<24)|0x00766a58);line(c,x+16,y-65+sink,x+54,y-116+sink,6,(alpha<<24)|0x009a815e);}
        else if(f.kind==5){line(c,x+8,y-58+sink,x+52,y-86+sink,5,(alpha<<24)|0x00987b53);fill(c,(alpha<<24)|0x0068a9a4);c.drawCircle(x+58,y-80+sink,8,p);}
        else{line(c,x+12,y-65+sink,x+65,y-100+sink,7,(alpha<<24)|0x00b0b6b8);line(c,x-20,y-75+sink,x-48,y-15+sink,5,(alpha<<24)|0x00c4b8a4);}
        c.restore();if(t<.8f){fill(c,((int)(100*(1f-t/.8f))<<24)|0xffc7a77b);c.drawCircle(x,y-118-sink,5+12*t,p);}
    }
    private void drawBossSilhouette(Canvas c,Foe f,float x,float y,float z,int col,float stride){
        float wind=f.wind>0?Math.max(0,1f-f.wind/(f.kind==4?(f.windDuration>0?f.windDuration:(f.phaseTwo?.62f:.92f)):f.kind==5?(f.windDuration>0?f.windDuration:(f.phaseTwo?1.18f:.82f)):.82f)):0f;
        float recoil=f.flash>0?3f:0f;
        if(f.kind==4){
            // Hollow Guardian: broad gate-captain armor, ward shield, heavy planted stance.
            line(c,x-10*z,y-38*z,x-15*z-stride*.45f,y-2,11*z,0xff28272a);
            line(c,x+10*z,y-38*z,x+15*z+stride*.45f,y-2,11*z,0xff28272a);
            round(c,x-25*z,y-88*z,x+20*z,y-29*z,7*z,col);
            round(c,x-31*z,y-82*z,x-19*z,y-45*z,4*z,0xff786b5b);
            rect(c,x-21*z,y-78*z,x+18*z,y-69*z,0xff777064);
            rect(c,x-21*z,y-57*z,x+18*z,y-49*z,0xff292b30);
            fill(c,0xffc0a27b);c.drawCircle(x,y-103*z,19*z,p);
            rect(c,x-19*z,y-108*z,x+19*z,y-96*z,0xff35343a);
            line(c,x-13*z,y-109*z,x+13*z,y-109*z,3*z,0xffa88b5f);
            // Shield lifts as the wind-up commits.
            c.save();c.rotate(-wind*13f,x-27*z,y-64*z);
            round(c,x-43*z,y-88*z,x-25*z,y-37*z,5*z,0xff766a58);
            line(c,x-40*z,y-80*z,x-28*z,y-45*z,2*z,0xffc1a06b);c.restore();
            if(f.phaseTwo){line(c,x-24*z,y-74*z,x-5*z,y-54*z,3*z,0xffc47b48);line(c,x-5*z,y-74*z,x-24*z,y-54*z,3*z,0xffc47b48);}
        }else if(f.kind==5){
            // Drowned Abbot: floating ceremonial robe, hood, and pulsing censer.
            float floatY=(float)Math.sin(worldTime*3.1f)*5f;
            round(c,x-23*z,y-82*z+floatY,x+23*z,y-18*z+floatY,12*z,0xff29494c);
            line(c,x-17*z,y-64*z+floatY,x-30*z,y-8*z+floatY,8*z,0xff426d6b);
            line(c,x+17*z,y-64*z+floatY,x+31*z,y-8*z+floatY,8*z,0xff426d6b);
            fill(c,0xff8db9aa);c.drawCircle(x,y-103*z+floatY,17*z,p);
            fill(c,0xff263c43);Path hood=new Path();hood.moveTo(x-19*z,y-102*z+floatY);hood.quadTo(x-17*z,y-129*z+floatY,x,y-126*z+floatY);hood.quadTo(x+18*z,y-127*z+floatY,x+19*z,y-102*z+floatY);hood.close();c.drawPath(hood,p);
            line(c,x-9*z,y-100*z+floatY,x+9*z,y-100*z+floatY,3*z,0xffc5d0bd);
            fill(c,0xff6bb9b2);c.drawCircle(x+7*z,y-10*z+floatY,9*z+(float)Math.sin(worldTime*7)*2,p);
            if(f.phaseTwo){fill(c,0x5578d9d1);c.drawCircle(x,y-54*z+floatY,34*z+(float)Math.sin(worldTime*5)*5,p);}
        }else{
            // Ashen General: narrow duelist profile, royal-blue plate and moving cloak.
            line(c,x-9*z,y-38*z,x-13*z-stride,y-2,8*z,0xff25272b);
            line(c,x+9*z,y-38*z,x+14*z+stride,y-2,8*z,0xff25272b);
            rect(c,x-18*z,y-83*z,x+17*z,y-28*z,0xff344b65);
            line(c,x-14*z,y-73*z,x-32*z-stride,y-29*z,7*z,0xffc4b8a4);
            line(c,x+14*z,y-73*z,x+26*z+stride,y-34*z,6*z,0xff344b65);
            rect(c,x-16*z,y-58*z,x+16*z,y-51*z,0xffa18a6d);
            fill(c,0xffb7a18b);c.drawCircle(x,y-103*z,17*z,p);
            rect(c,x-17*z,y-109*z,x+17*z,y-100*z,0xff252c38);
            line(c,x-12*z,y-112*z,x+12*z,y-112*z,3*z,0xffc4b28e);
            if(f.phaseTwo){line(c,x-26*z,y-76*z,x-39*z,y-20*z,5*z,0xffc9bca9);line(c,x+23*z,y-75*z,x+36*z,y-19*z,4*z,0xffc9bca9);}
        }
        if(recoil>0){fill(c,0x88ffffff);c.drawCircle(x,y-75*z,recoil+12*z,p);}
    }
    private void drawGuardianPose(Canvas c,Foe f,float x,float y,float z){
        float wind=f.wind>0?Math.min(1f,(1f-f.wind)/(f.phaseTwo?.62f:.92f)):0f;
        float lift=f.wind>0?wind*30:0;
        float strike=f.active>0?(float)Math.sin((1f-f.active/.22f)*Math.PI)*24:0;
        float settle=f.recover>0?(f.recover/.62f)*13f:0f;
        line(c,x+12*z,y-65*z,x+35*z+lift+strike,y-104*z+strike*.25f+settle,7*z,0xff8d7658);
        line(c,x+35*z+lift,y-104*z+settle,x+66*z+lift,y-119*z+settle,4*z,0xffb29a70);
        round(c,x-29*z,y-74*z,x-5*z,y-42*z,5,0xff655b4d);
        if(f.phaseTwo){line(c,x-28*z,y-70*z,x-5*z,y-47*z,3,0xffc18b54);line(c,x-5*z,y-70*z,x-28*z,y-47*z,3,0xffc18b54);}
    }
    private void drawAbbotPose(Canvas c,Foe f,float x,float y,float z){
        float wind=f.wind>0?Math.min(1f,(1f-f.wind)/(f.phaseTwo?1.18f:.82f)):0f;
        float swing=f.wind>0?(float)Math.sin(wind*Math.PI)*22:0;
        float chainWhip=f.active>0?(float)Math.sin((1f-f.active/.34f)*Math.PI*2)*34:0;
        float settle=f.recover>0?(f.recover/.78f)*18f:0f;
        line(c,x+8*z,y-59*z,x+45*z+swing+chainWhip,y-89*z+settle,6*z,0xff987b53);
        line(c,x+45*z+swing,y-89*z+settle,x+62*z+swing,y-76*z+settle,3,0xff987b53);
        fill(c,0xff68a9a4);c.drawCircle(x+7*z,y-105*z,7*z,p);
        if(f.phaseTwo){fill(c,0x6676d8d1);c.drawCircle(x,y-10,30+(float)Math.sin(worldTime*5)*5,p);}
    }
    private void drawGeneralPose(Canvas c,Foe f,float x,float y,float z){
        float windDuration=f.windDuration>0?f.windDuration:.48f;
        float wind=f.wind>0?Math.max(0f,Math.min(1f,1f-f.wind/windDuration)):0f;
        float beat=f.wind>0?(float)Math.sin(wind*Math.PI*1.5f):0;
        float activeCut=f.active>0?(float)Math.sin((1f-f.active/.16f)*Math.PI)*.75f:0;
        float recoveryGuard=f.recover>0?(f.recover/.42f)*.22f:0f;
        float angle=(f.attackCount%3==0?-.9f:f.attackCount%3==1?.45f:-.35f)+activeCut+recoveryGuard;
        float reach=54+Math.abs(beat)*20;
        float ex=x+Math.round((float)Math.cos(angle)*reach),ey=y-70*z+Math.round((float)Math.sin(angle)*reach);
        line(c,x+12*z,y-66*z,ex,ey,7*z,0xffb0b6b8);
        line(c,x+10*z,y-68*z,x+20*z,y-73*z,9*z,0xffa98b72);
        if(f.phaseTwo){line(c,x-20*z,y-113*z,x+20*z,y-113*z,3,0xffd7c8b2);}
    }
    private void drawTrainingDummy(Canvas c,float x){float sway=(float)Math.sin(worldTime*1.8f)*1.5f;rect(c,x-5,425,x+5,427,0xff594a3b);line(c,x,423,x+sway,335,8,0xff725b43);line(c,x+sway,352,x-24,337,7,0xff8b765c);line(c,x+sway,352,x+24,337,7,0xff8b765c);round(c,x-17+sway,301,x+17+sway,344,5,0xff7b6046);round(c,x-14+sway,288,x+14+sway,310,5,0xffa1845e);line(c,x-17,306,x+17,306,3,0xffc6a66f);line(c,x-12,320,x+12,320,2,0xffc6a66f);line(c,x-3,335,x-12,420,6,0xff5b4939);line(c,x+3,335,x+12,420,6,0xff5b4939);line(c,x-9,340,x-31,382,4,0xff5b4939);line(c,x+9,340,x+31,382,4,0xff5b4939);if(foes.size()>0){Foe d=foes.get(0);round(c,x-42,270,x+42,276,2,0xff342a28);round(c,x-40,272,x-40+80*d.hp/d.max,274,1,0xffbd8c50);txt(c,"TRAINING DUMMY",x-55,260,11,0xffd7c5a7);}}
    private void drawFoe(Canvas c,Foe f){
        if(f.hp<=0){if(isBoss(f.kind)&&f.deathTimer>0){PixelBossSprites.drawDeath(c,f.x,425,1.35f,f.kind,f.deathElapsed); }return;}
        float x=f.x, phase=worldTime*(f.kind==2||f.kind==5?5.5f:7.5f);
        float stride=f.wind>0?0:(float)Math.sin(phase)*2.8f;
        float bob=(float)Math.sin(phase*0.5f)*1.8f;
        float y=425+bob-(f.kind==2||f.kind==5?(float)Math.sin(worldTime*3.1f)*5f:0);
        if(f.stun>0){x+=Math.sin(worldTime*45)*2f;}
        float z=f.kind==3||isBoss(f.kind)?1.35f:1;
        int col;
        switch(f.kind){case 1:col=0xff58616a;break;case 2:col=0xff4e8790;break;case 3:col=0xff78604a;break;case 4:col=0xff4a4549;break;case 5:col=0xff3b6970;break;case 6:col=0xff33465c;break;case 7:col=0xff806b5b;break;case 8:col=0xff4b6863;break;case 9:col=0xff403b32;break;case 10:col=0xff78613f;break;case 11:col=0xff60443b;break;default:col=0xff98534b;}
        float lean=f.wind>0?(float)Math.sin(Math.min(1f,f.wind)*Math.PI)*7f:0f;
        c.save();c.rotate(lean,x,y-60*z);
        if(isBoss(f.kind)){
            PixelBossSprites.draw(c,x,y,z,f.kind,worldTime,f.wind,f.windDuration,
                    f.active,f.recover,f.flash,f.phaseTwo,f.attackCount);
        }else{
            PixelEnemySprites.draw(c,x,y,z,f.kind,worldTime,stride,f.wind,f.active,f.flash);
        }
        if(!isBoss(f.kind)&&f.kind==10){line(c,x+10,y-65,x+48,y-102,3,0xffa88954);line(c,x+48,y-102,x+25,y-110,2,0xffc8a36b);if(f.wind>0)line(c,x+15,y-70,x+255,y-70,2,0x99e9c477);}
        else if(f.kind==11){line(c,x-16,y-82,x-30,y-103,5,0xffc8a58b);line(c,x+16,y-82,x+30,y-103,5,0xffc8a58b);fill(c,0xffe2b85c);c.drawCircle(x-7,y-99,3,p);c.drawCircle(x+7,y-99,3,p);}
        else if(f.kind==9){line(c,x-15,y-30,x-35,y-10,7,0xff211f1d);line(c,x+15,y-30,x+34,y-9,7,0xff211f1d);fill(c,0xff9b8060);for(int i=0;i<4;i++)line(c,x-12+i*8,y-46,x-18+i*9,y-29,2,0xffb7a17d);}
        else if(f.kind==8){line(c,x+12,y-66,x+52,y-78,4,0xff9b8060);line(c,x+52,y-78,x+58,y-75,2,0xffd2c1a2);}
        else if(f.kind==7){line(c,x-12,y-63,x-39,y-94,3,0xffc2b39a);line(c,x+12,y-63,x+34,y-86,3,0xffc2b39a);if(f.wind>0)c.rotate((float)Math.sin(worldTime*12)*.18f,x,y-65);}
        else if(f.kind==3){line(c,x+12,y-68,x+46,y-108,8,0xff8a765f);line(c,x+46,y-108,x+56,y-113,4,0xffb6a17c);}
        else if(f.kind==2){fill(c,0x6678d6d0);c.drawCircle(x,y-82,24+(float)Math.sin(worldTime*9)*4,p);line(c,x+8,y-62,x+40,y-83,3,0xff79c5bc);}
        else if(f.kind==1){line(c,x+12,y-66,x+48,y-93,4,0xffa6a19a);line(c,x+48,y-93,x+54,y-88,3,0xffb6a17c);}
        else{line(c,x-5,y-68,x-45,y-90,4,0xffc6c5c1);}
        c.restore();
        if(f.wind>0){if(f.kind==5){fill(c,0x5576d8d1);c.drawOval(x-55,y-14,x+55,y+3,p);for(int i=0;i<2;i++)line(c,x-48,y-7+i*9,x+48,y-7+i*9,3,0x9976d8d1);}else if(f.kind==6){fill(c,0x66e0b66e);c.drawCircle(x,y-72,26+(float)Math.sin(worldTime*22)*5,p);}else{fill(c,0x88e58a55);c.drawCircle(x,y-75,36+(float)Math.sin(worldTime*18)*6,p);}}
        if(f.active>0&&f.kind==4){fill(c,0x66e3a56c);c.drawArc(x-62,y-132,x+104,y+20,205,105,false,p);}
        if(f.active>0&&f.kind==5){fill(c,0x6676d8d1);c.drawOval(x-105,y-12,x+105,y+10,p);line(c,x-95,y-3,x+95,y-3,4,0x9976d8d1);}
        if(f.active>0&&f.kind==6){fill(c,0x66e0b66e);c.drawArc(x-75,y-140,x+100,y+15,195,125,false,p);}
        if(f.recover>0&&isBoss(f.kind)){float r=1f-Math.min(1f,f.recover/(f.kind==4?.62f:f.kind==5?.78f:.42f));fill(c,0x227f8b96);c.drawCircle(x,y-8,18+8*r,p);}
        if(f.phaseFlash>0&&isBoss(f.kind)){drawBossPhaseBurst(c,f,x,y);}
        if(f.flash>0){fill(c,0x99ffffff);c.drawCircle(x,y-70,25,p);}
        if(isBoss(f.kind)){txt(c,f.name,x-95,y-137,16,0xffffd7b0);round(c,x-68,y-125,x+68,y-117,3,0xff40272a);round(c,x-66,y-123,x-66+132*f.hp/f.max,y-119,2,0xffbd5149);if(f.phaseTwo)txt(c,"PHASE II",x-30,y-146,11,0xffffa76e);}
        else{round(c,x-20,y-120,x+20,y-116,2,0xff241e20);round(c,x-19,y-119,x-19+38*f.hp/f.max,y-117,1,0xffb44743);}
    }
    private void drawHud(Canvas c){if(combatTestMode){round(c,25,24,270,46,5,0xff3a2024);round(c,28,27,28+236*hp/maxHp,43,3,0xffb44743);round(c,25,52,270,64,4,0xff252a31);round(c,28,54,28+236*st/maxSt,62,3,0xffc49b4c);txt(c,"COMBAT LAB  •  NAMELESS RONIN",28,88,17,0xffe5d9c8);txt(c,"WORN KATANA  |  PIXEL SPRITE TEST",28,111,14,0xffd1b78f);txt(c,"HP "+(int)hp+"  ST "+(int)st+"  LIGHT / HEAVY / JUMP ATTACK",28,133,13,0xffd1b78f);return;}round(c,25,24,270,46,5,0xff3a2024);round(c,28,27,28+236*hp/maxHp,43,3,0xffb44743);round(c,25,52,270,64,4,0xff252a31);round(c,28,54,28+236*st/maxSt,62,3,0xffc49b4c);txt(c,"RONIN  •  "+(scene==0?"ASHEN OUTSKIRTS":scene==1?"SUNKEN TEMPLE":"BELL TOWER"),28,88,17,0xffe5d9c8);txt(c,"LV "+level+"  SOULS "+souls+"  BANKED "+banked,28,110,14,0xffd1b78f);txt(c,"HP "+(int)hp+"/"+(int)maxHp+"  ST "+(int)st+"/"+(int)maxSt+"  HOMURA "+flasks,28,132,13,0xffd1b78f);txt(c,"LOAD "+EquipmentLoadout.tierLabel(currentLoadTier())+"  "+(int)(EquipmentLoadout.ratio(armorSet,weapon,endurance)*100)+"%",28,153,13,0xffd1b78f);round(c,755,22,935,78,7,0xaa252b36);txt(c,"KATANA  "+weaponProfile().displayName.toUpperCase(),770,45,14,0xffffd7a0);txt(c,"TAP TO SWITCH",770,64,11,0xffc7b9a6);}
    private void unlockWeapon(KatanaLoadout.Weapon found){int bit=1<<found.ordinal();if((ownedWeapons&bit)==0){ownedWeapons|=bit;weapon=found;save.edit().putInt("weapons",ownedWeapons).putInt("equipped_weapon",weapon.ordinal()).apply();setBanner("NEW KATANA — "+KatanaLoadout.profile(found).displayName.toUpperCase());}}
    private void cycleWeapon(){KatanaLoadout.Weapon[] all=KatanaLoadout.Weapon.values();for(int i=1;i<=all.length;i++){KatanaLoadout.Weapon candidate=all[(weapon.ordinal()+i)%all.length];if((ownedWeapons&(1<<candidate.ordinal()))!=0){weapon=candidate;save.edit().putInt("equipped_weapon",weapon.ordinal()).apply();setBanner("EQUIPPED — "+weaponProfile().displayName.toUpperCase());return;}}}
    private void drawControls(Canvas c){
        // Floating analog stick on the left; action cluster on the right.
        fill(c,0x66303943);c.drawCircle(94,455,59,p);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);p.setColor(0x997f8b99);c.drawCircle(94,455,58,p);p.setStyle(Paint.Style.FILL);
        float kx=94+joystickX*42,ky=455+joystickY*42;
        fill(c,0xb9aeb8c4);c.drawCircle(kx,ky,24,p);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);p.setColor(0xffd5dbe1);c.drawCircle(kx,ky,23,p);p.setStyle(Paint.Style.FILL);
        circleButton(c,865,445,46,"ATK");
        circleButton(c,930,370,34,"HEAVY");
        circleButton(c,800,390,34,"PARRY");
        circleButton(c,930,495,34,"DODGE");
        circleButton(c,800,490,34,"JUMP");
        if(!combatTestMode){circleButton(c,865,350,27,hasHomuraUtsuwa?"HEAL":"EMPTY");if(hasStabWindow())circleButton(c,735,445,27,"STAB");button(c,350,365,455,430,"OPEN");}
    }
    private void button(Canvas c,float l,float t,float r,float b,String s){round(c,l,t,r,b,12,0xaa252b36);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);p.setColor(0xff82715d);c.drawRoundRect(new RectF(l,t,r,b),12,12,p);p.setStyle(Paint.Style.FILL);txt(c,s,l+14,t+45,19,0xfff0dfc7);}
    private void circleButton(Canvas c,float x,float y,float radius,String label){fill(c,0xb51b222d);c.drawCircle(x,y,radius,p);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.2f);p.setColor(label.equals("STAB")?0xffffc46b:0xff8d7b63);c.drawCircle(x,y,radius-1,p);p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.create("sans-serif-condensed",Typeface.BOLD));p.setTextSize(label.length()>4?10:12);p.setColor(label.equals("STAB")?0xffffdfa1:0xfff0dfc7);c.drawText(label,x,y+4,p);p.setTextAlign(Paint.Align.LEFT);}
    private boolean inCircle(float x,float y,float cx,float cy,float radius){float dx=x-cx,dy=y-cy;return dx*dx+dy*dy<=radius*radius;}
    private boolean hasStabWindow(){for(Foe f:foes)if(f.hp>0&&f.parryStagger>0&&Math.abs(f.x-heroX)<105)return true;return false;}
    private void overlay(Canvas c,String a,String b,String d){rect(c,0,0,W,H,0xdd080a10);txt(c,a,255,220,43,0xffe8d5bc);txt(c,b,245,270,21,0xffc5b6a2);round(c,350,320,610,380,10,0xff7b4a2e);txt(c,d,390,357,22,0xffffe3bf);}
    @Override public boolean onTouchEvent(MotionEvent e){
        int action=e.getActionMasked(),index=e.getActionIndex();
        if(action==MotionEvent.ACTION_CANCEL){left=false;right=false;leftPointer=-1;rightPointer=-1;joystickPointer=-1;joystickX=0;joystickY=0;return true;}
        if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_POINTER_UP){int id=e.getPointerId(index);if(id==joystickPointer){left=false;right=false;joystickPointer=-1;joystickX=0;joystickY=0;}if(id==leftPointer){left=false;leftPointer=-1;}if(id==rightPointer){right=false;rightPointer=-1;}return true;}
        if(action==MotionEvent.ACTION_MOVE){for(int i=0;i<e.getPointerCount();i++){int id=e.getPointerId(i);float px=e.getX(i)/sx,py=e.getY(i)/sy;if(id==joystickPointer){float dx=px-94,dy=py-455;float len=(float)Math.sqrt(dx*dx+dy*dy);if(len>58){dx*=58/len;dy*=58/len;}joystickX=dx/58f;joystickY=dy/58f;left=dx< -10;right=dx>10;}if(id==leftPointer)left=inCircle(px,py,82,478,39);if(id==rightPointer)right=inCircle(px,py,180,478,39);}return true;}
        if(action!=MotionEvent.ACTION_DOWN&&action!=MotionEvent.ACTION_POINTER_DOWN)return true;
        float x=e.getX(index)/sx,y=e.getY(index)/sy;int id=e.getPointerId(index);
        if(!started){started=true;return true;}if(serviceMenu>0){handleServiceTouch(x,y);return true;}if(dead){dead=false;scene=checkpoint;spawnScene();return true;}if(won){scene=0;checkpoint=0;souls=0;spawnScene();won=false;return true;}
        if(inCircle(x,y,94,455,66)){joystickPointer=id;float dx=x-94,dy=y-455;float len=(float)Math.sqrt(dx*dx+dy*dy);if(len>58){dx*=58/len;dy*=58/len;}joystickX=dx/58f;joystickY=dy/58f;left=dx< -10;right=dx>10;resting=false;return true;}
        if(inCircle(x,y,800,490,38)){resting=false;if(jumpHeight<=0&&landing<=0){jumpVelocity=455f;jumpAttack=false;}return true;}
        if(inCircle(x,y,800,390,38)){if(st>=20*RingLoadout.staminaCostMultiplier(ringSlots)&&parryWindow<=0){st-=20*RingLoadout.staminaCostMultiplier(ringSlots);parryWindow=.30f*RingLoadout.parryWindowMultiplier(ringSlots);}return true;}
        if(inCircle(x,y,930,495,38)){if(st>=25*RingLoadout.staminaCostMultiplier(ringSlots)&&dodge<=0){if(currentLoadTier()==EquipmentLoadout.LoadTier.OVERLOADED){setBanner("OVERLOADED — CHANGE YOUR GEAR");return true;}st-=25*RingLoadout.staminaCostMultiplier(ringSlots);float dir=Math.abs(joystickX)>.18f?Math.signum(joystickX):left?-1f:right?1f:facing;dodge=.30f*EquipmentLoadout.rollDurationMultiplier(currentLoadTier());dodgeVelocity=dir*430f*EquipmentLoadout.rollSpeedMultiplier(currentLoadTier())*RingLoadout.rollSpeedMultiplier(ringSlots);invuln=Math.max(invuln,.30f*RingLoadout.dodgeInvulnerabilityMultiplier(ringSlots));resting=false;}return true;}
        if(inCircle(x,y,930,370,38)){resting=false;startAttack(true);return true;}
        if(inCircle(x,y,865,445,50)){resting=false;startAttack(false);return true;}
        if(inCircle(x,y,865,350,31)&&hasHomuraUtsuwa&&flasks>0&&healCd<=0){flasks--;hp=Math.min(maxHp,hp+38f*RingLoadout.healingMultiplier(ringSlots));healCd=1;return true;}
        if(inCircle(x,y,735,445,31)&&hasStabWindow()){criticalStab=.45f;startAttack(false);return true;}
        if(!combatTestMode&&x>=750&&y>=18&&y<=86){cycleWeapon();return true;}
        if(y>350&&y<=445&&x>=350&&x<460){interactNearby();return true;}
        return true;
    }
    private void startAttack(boolean useHeavy){
        if(hasStabWindow()&&!useHeavy){criticalStab=.45f;attack=.42f;attackCd=.70f;attackHitConsumed=false;heavy=false;jumpAttack=false;setBanner("CRITICAL STAB");return;}
        float ringCost=RingLoadout.staminaCostMultiplier(ringSlots);if(st< (useHeavy?weaponProfile().heavyStamina:weaponProfile().lightStamina)*ringCost||attackCd>0)return;
        KatanaLoadout.Profile wp=weaponProfile();heavy=useHeavy;st-=(useHeavy?wp.heavyStamina:wp.lightStamina)*ringCost;
        jumpAttack=jumpHeight>0;attackCd=(useHeavy?wp.heavyDuration+wp.heavyRecovery:wp.lightDuration+wp.lightRecovery);
        attack=useHeavy?wp.heavyDuration:wp.lightDuration;attackHitConsumed=false;
    }
    private static class Chest{float x;boolean mimic,opened;Chest(float x,boolean mimic){this.x=x;this.mimic=mimic;}}
    private static class Foe{float x,hp,max,damage,speed,wind,windDuration,cool,flash,stun,parryStagger,phaseFlash,active,recover,deathTimer,deathElapsed;int kind,attackCount;String name;boolean phaseTwo=false,attackResolved=false;Foe(float x,float hp,float dmg,String n,int k){this.x=x;this.hp=this.max=hp;damage=dmg;name=n;kind=k;speed=k>=4?68:k==3?48:k==2?105:k==10?95:k==11?82:68;}}
}
