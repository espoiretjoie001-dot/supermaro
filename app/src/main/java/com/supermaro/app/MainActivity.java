package com.supermaro.app;
import android.app.Activity;
import android.content.Context;
import android.graphics.*;
import android.media.*;
import android.os.Bundle;
import android.view.*;

public class MainActivity extends Activity {
    protected void onCreate(Bundle b){super.onCreate(b);setContentView(new GameView(this));}

    class GameView extends View{
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG); Canvas canvas;
        int state=0,tick=0,lives=3,score=0,world=0,collected=0,poured=0,msgUntil=0,invuln=0;
        float px=80,py=396,vx=0,vy=0,cam=0,displayFill=0,pourFrom=0,pourTarget=0;
        float viewScale=1,offX=0,offY=0;
        boolean left,right,jumpHeld,onGround,faceRight=true,inOasis=false,fullPour=false,wavePlayed=false;
        String msg="",endTitle=""; long heliStart=0,pourStart=0;
        ToneGenerator tone=new ToneGenerator(AudioManager.STREAM_MUSIC,70);
        float[][] platforms={{300,380,150},{560,320,140},{820,380,160},{1120,310,150},{1400,370,170},{1700,300,150},{1980,370,160},{2260,310,150},{2500,380,140}};
        float[][] drops={{180,420},{360,335},{620,275},{700,420},{890,335},{1030,420},{1180,265},{1470,325},{1600,420},{1760,255},{2050,325},{2560,335}};
        boolean[] dropTaken=new boolean[drops.length];
        float[][] enemies={{950,428,1,880,1080},{1850,428,1,1780,1960},{2380,428,1,2320,2480}};
        float[] cactus={760,1320,2140};
        DesertMusic music=new DesertMusic();

        GameView(Context c){super(c);music.start();}

        void sfx(String s){
            int f=s.equals("jump")?600:s.equals("drop")?1100:s.equals("hurt")?180:s.equals("win")?880:440;
            tone.startTone(ToneGenerator.TONE_PROP_BEEP,120);
            if(s.equals("win"))tone.startTone(ToneGenerator.TONE_PROP_ACK,300);
        }
        void playWave(){
            new Thread(()->{
                int sr=22050; AudioTrack at=new AudioTrack(AudioManager.STREAM_MUSIC,sr,
                    AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT,8192,AudioTrack.MODE_STREAM);
                at.play(); short[] buf=new short[1024]; java.util.Random r=new java.util.Random();
                float lp=0;
                for(int n=0;n<sr*3;n+=buf.length){
                    for(int i=0;i<buf.length;i++){
                        float t=(n+i)/(float)sr;
                        lp+=0.08f*((r.nextFloat()*2-1)-lp);
                        float env=(float)Math.sin(Math.PI*Math.min(1,t/3));
                        buf[i]=(short)(lp*env*24000);
                    }
                    at.write(buf,0,buf.length);
                }
                at.stop();at.release();
            }).start();
        }
        void showMsg(String s){msg=s;msgUntil=tick+240;}

        void startGame(){
            px=80;py=396;vx=0;vy=0;lives=3;score=0;collected=0;poured=0;displayFill=0;
            inOasis=false;fullPour=false;
            for(int i=0;i<dropTaken.length;i++)dropTaken[i]=false;
            cam=2240;state=4;
        }
        boolean gust(){int g=tick%900;return g>700&&g<830;}

        void update(){
            tick++;
            music.oasisMix=(cam>1900||state==5)?1:0;
            music.heliMix=state==3?1:0;
            music.gustMix=gust()?1:0;
            if(state==4){
                cam-=16;
                if(cam<=0){cam=0;state=1;showMsg("اجمع قطرات الماء كلها وأعد الحياة إلى الواحة");}
                return;
            }
            if(state==3){
                float t=(System.currentTimeMillis()-heliStart)/1000f;
                if(t>2.2f&&t<3.9f)py-=3;
                if(t>=3.9f)py=-300;
                if(t>=6.2f)state=2;
                return;
            }
            if(state==5){
                float t=(System.currentTimeMillis()-pourStart)/1000f;
                displayFill=pourFrom+(pourTarget-pourFrom)*Math.min(1,t/2);
                if(fullPour&&t>2&&!wavePlayed){wavePlayed=true;playWave();}
                if(t>(fullPour?4.8f:2.6f)){
                    poured=collected;
                    if(fullPour){
                        state=3;heliStart=System.currentTimeMillis();
                        endTitle="أعدت الحياة إلى الواحة";score+=lives*300;sfx("win");
                        getContext().getSharedPreferences("save",0).edit()
                            .putInt("unlocked",Math.max(world+1,
                            getContext().getSharedPreferences("save",0).getInt("unlocked",0))).apply();
                    }else{
                        state=1;showMsg("ما زال جزء من الواحة فارغًا، ارجع وابحث عن بقية القطرات");
                    }
                }
                return;
            }
            if(state!=1)return;
            if(invuln>0)invuln--;
            vx=left?-5:right?5:0;
            if(left)faceRight=false; if(right)faceRight=true;
            if(jumpHeld&&onGround){vy=-15;onGround=false;sfx("jump");}
            vy+=0.7f; if(vy>16)vy=16;
            float oldBottom=py+64;
            px+=vx; py+=vy;
            if(px<10)px=10; if(px>3120)px=3120;
            onGround=false;
            if(py>=396){py=396;vy=0;onGround=true;}
            for(float[] pl:platforms){
                if(px+40>pl[0]&&px+8<pl[0]+pl[2]&&oldBottom<=pl[1]+8&&py+64>=pl[1]&&vy>=0){
                    py=pl[1]-64;vy=0;onGround=true;
                }
            }
            cam=Math.max(0,Math.min(2240,px-420));
            for(int i=0;i<drops.length;i++){
                if(!dropTaken[i]&&Math.abs(px+24-drops[i][0])<42&&Math.abs(py+32-drops[i][1])<52){
                    dropTaken[i]=true;collected++;score+=100;sfx("drop");
                    showMsg("قطرات الماء: "+collected+" / "+drops.length);
                }
            }
            for(float[] e:enemies){
                e[0]+=e[2]*1.4f;
                if(e[0]<e[3]||e[0]>e[4])e[2]=-e[2];
                if(invuln==0&&Math.abs(px+24-(e[0]+22))<42&&py+64>e[1]&&py<e[1]+32){
                    if(vy>2&&py+64-e[1]<26){vy=-10;score+=200;e[0]=e[3];}
                    else hurt();
                }
            }
            for(float cx:cactus)
                if(invuln==0&&Math.abs(px+24-cx)<30&&py+64>420)hurt();
            if(px>2720){
                if(collected>poured){
                    state=5;pourStart=System.currentTimeMillis();
                    pourFrom=displayFill;pourTarget=collected/(float)drops.length;
                    fullPour=collected==drops.length;wavePlayed=false;vx=0;
                }else if(!inOasis){
                    inOasis=true;
                    if(collected<drops.length)
                        showMsg("الواحة لم تمتلئ بعد، بقيت "+(drops.length-collected)+" قطرات");
                }
            }else inOasis=false;
        }
        void hurt(){
            lives--;invuln=120;sfx("hurt");
            if(lives<=0){state=2;endTitle="انتهت الرحلة في الصحراء";}
            else{px=Math.max(80,px-180);py=396;vy=0;showMsg("انتبه! بقيت "+lives+" قلوب");}
        }

        void text(String s,float x,float y,float size,int color){
            p.setStyle(Paint.Style.FILL);p.setColor(color);p.setTextSize(size);
            p.setTextAlign(Paint.Align.CENTER);canvas.drawText(s,x,y,p);
        }
        void drawPalm(float x,float y,float s){
            p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(120,80,40));p.setStrokeWidth(9*s);
            canvas.drawLine(x,y,x+14*s,y-95*s,p);
            p.setColor(Color.rgb(35,140,60));p.setStrokeWidth(6*s);
            for(int i=-2;i<=2;i++)
                canvas.drawLine(x+14*s,y-95*s,x+(14+i*34)*s,y-(125-Math.abs(i)*14)*s,p);
            p.setStyle(Paint.Style.FILL);
        }
        void drawCamel(float x,float y,float s,boolean drink){
            p.setColor(Color.rgb(190,145,85));p.setStyle(Paint.Style.FILL);
            canvas.drawOval(x,y,x+95*s,y+48*s,p);
            canvas.drawOval(x+28*s,y-24*s,x+68*s,y+12*s,p);
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(11*s);p.setColor(Color.rgb(190,145,85));
            float hx=x-28*s,hy=drink?y+52*s:y-38*s;
            canvas.drawLine(x+8*s,y+8*s,hx,hy,p);
            p.setStrokeWidth(8*s);
            canvas.drawLine(x+18*s,y+42*s,x+14*s,y+88*s,p);
            canvas.drawLine(x+78*s,y+42*s,x+84*s,y+88*s,p);
            p.setStyle(Paint.Style.FILL);
            canvas.drawOval(hx-20*s,hy-10*s,hx+14*s,hy+10*s,p);
            p.setColor(Color.BLACK);canvas.drawCircle(hx-8*s,hy-3*s,3*s,p);
        }
        void drawOasis(){
            float x=2760,y=460;
            p.setColor(Color.rgb(214,178,110));
            canvas.drawOval(x-30,y-28,x+360,y+58,p);
            p.setColor(Color.rgb(196,158,92));
            canvas.drawOval(x,y-18,x+330,y+46,p);
            if(displayFill>0){
                canvas.save();
                canvas.clipRect(x,y-30,x+330*displayFill,y+60);
                p.setColor(Color.rgb(40,160,220));
                canvas.drawOval(x,y-18,x+330,y+46,p);
                p.setColor(Color.argb(120,255,255,255));
                for(int i=0;i<4;i++){
                    float wy=y+2+i*9,off=(tick*2+i*37)%60;
                    canvas.drawOval(x+20+off+i*55,wy,x+75+off+i*55,wy+5,p);
                }
                canvas.restore();
            }
            if(displayFill<1){
                p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(120,88,50));p.setStrokeWidth(3);
                float sx=x+330*displayFill;
                for(int i=0;i<7;i++){
                    float cx=sx+25+i*42;
                    if(cx>x+320)break;
                    canvas.drawLine(cx,y+2,cx+16,y+14,p);
                    canvas.drawLine(cx+16,y+14,cx+4,y+28,p);
                    canvas.drawLine(cx+16,y+14,cx+34,y+24,p);
                }
                p.setStyle(Paint.Style.FILL);
            }
            drawPalm(x-15,y-5,1.1f);drawPalm(x+330,y-2,0.95f);drawPalm(x+285,y+8,0.7f);
            float cp=0;
            if(fullPour&&state==5)cp=Math.min(1,Math.max(0,
                ((System.currentTimeMillis()-pourStart)/1000f-2)/2.4f));
            if(state==3||state==2)cp=1;
            if(cp>0){
                drawCamel(3160-cp*230,372,0.85f,cp>=1);
                drawCamel(3220-cp*300,398,0.65f,cp>=1);
                drawCamel(2620+cp*90,392,0.7f,cp>=1);
            }
        }
        void drawHero(){
            float x=px,y=py;
            int bob=onGround&&(left||right)?(tick/6)%2*3:0;
            p.setStyle(Paint.Style.FILL);
            p.setColor(Color.rgb(40,90,180));
            canvas.drawRect(x+12,y+34+bob,x+38,y+58,p);
            p.setColor(Color.rgb(240,200,160));
            canvas.drawCircle(x+25,y+20+bob,17,p);
            p.setColor(Color.WHITE);
            canvas.drawRect(x+7,y+2+bob,x+43,y+16+bob,p);
            canvas.drawRect(x+7,y+2+bob,x+15,y+34+bob,p);
            p.setColor(Color.BLACK);p.setStrokeWidth(3);
            canvas.drawLine(x+7,y+9+bob,x+43,y+9+bob,p);
            p.setColor(Color.rgb(240,200,160));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(8);
            float handX=x+(faceRight?52:-4),handY=y+42+bob;
            if(state==5){handX=x+58;handY=y+26;}
            canvas.drawLine(x+25,y+40+bob,handX,handY,p);
            p.setStyle(Paint.Style.FILL);p.setColor(Color.rgb(120,80,40));
            canvas.drawOval(handX-8,handY-4,handX+12,handY+16,p);
            p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(60,50,90));p.setStrokeWidth(9);
            int leg=onGround&&(left||right)?((tick/6)%2==0?12:-12):4;
            canvas.drawLine(x+20,y+56,x+20+leg,y+78,p);
            canvas.drawLine(x+32,y+56,x+32-leg,y+78,p);
            p.setStyle(Paint.Style.FILL);
        }
        void drawHeli(){
            float t=(System.currentTimeMillis()-heliStart)/1000f;
            float tx=px-cam+24;
            float hx=t<2?1080+(tx-1080)*(t/2):t<4?tx:tx-(t-4)*380;
            float hy=95+(float)Math.sin(t*6)*4;
            p.setStyle(Paint.Style.STROKE);
            if(t>1.4f&&t<3.9f){
                p.setColor(Color.rgb(50,50,50));p.setStrokeWidth(3);
                canvas.drawLine(hx,hy+24,tx,py+8,p);
            }
            p.setColor(Color.rgb(46,125,50));p.setStrokeWidth(10);
            canvas.drawLine(hx+35,hy-5,hx+85,hy-18,p);
            p.setStyle(Paint.Style.FILL);
            canvas.drawOval(hx-42,hy-22,hx+42,hy+24,p);
            p.setColor(Color.rgb(179,229,252));
            canvas.drawOval(hx-38,hy-16,hx-5,hy+12,p);
            p.setStyle(Paint.Style.STROKE);
            p.setColor(Color.rgb(34,34,34));p.setStrokeWidth(4);
            float r=(System.currentTimeMillis()/40)%2==0?58:30;
            canvas.drawLine(hx-r,hy-30,hx+r,hy-30,p);
            canvas.drawLine(hx,hy-30,hx,hy-20,p);
            canvas.drawLine(hx-30,hy+34,hx+30,hy+34,p);
            p.setStyle(Paint.Style.FILL);
        }
        void drawWorld(){
            p.setStyle(Paint.Style.FILL);
            p.setColor(Color.rgb(135,205,240));canvas.drawRect(0,0,960,540,p);
            p.setColor(Color.rgb(255,220,90));canvas.drawCircle(850,80,42,p);
            p.setColor(Color.rgb(238,205,140));
            for(int i=0;i<6;i++){
                float dx=i*220-(cam*0.3f%220);
                canvas.drawOval(dx-120,330,dx+220,520,p);
            }
            canvas.save();canvas.translate(-cam,0);
            p.setColor(Color.rgb(232,190,115));canvas.drawRect(0,460,3200,540,p);
            p.setColor(Color.rgb(210,165,95));canvas.drawRect(0,460,3200,474,p);
            for(float[] pl:platforms){
                p.setColor(Color.rgb(170,120,70));
                canvas.drawRoundRect(new RectF(pl[0],pl[1],pl[0]+pl[2],pl[1]+24),10,10,p);
                p.setColor(Color.rgb(90,170,80));
                canvas.drawRoundRect(new RectF(pl[0],pl[1],pl[0]+pl[2],pl[1]+9),8,8,p);
            }
            drawPalm(140,462,0.9f);drawPalm(1250,462,0.8f);drawPalm(2180,462,0.9f);
            for(float cx:cactus){
                p.setColor(Color.rgb(45,140,70));
                canvas.drawRoundRect(new RectF(cx-10,398,cx+10,462),10,10,p);
                canvas.drawRoundRect(new RectF(cx-30,418,cx-10,434),8,8,p);
                canvas.drawRoundRect(new RectF(cx+10,410,cx+30,426),8,8,p);
            }
            for(int i=0;i<drops.length;i++){
                if(dropTaken[i])continue;
                float bob=(float)Math.sin(tick/12f+i)*5;
                p.setColor(Color.rgb(40,160,235));
                canvas.drawCircle(drops[i][0],drops[i][1]+bob,13,p);
                canvas.drawPath(dropPath(drops[i][0],drops[i][1]+bob),p);
                p.setColor(Color.WHITE);
                canvas.drawCircle(drops[i][0]-4,drops[i][1]-4+bob,4,p);
            }
            for(float[] e:enemies){
                p.setColor(Color.rgb(90,55,35));
                canvas.drawOval(e[0],e[1]+8,e[0]+46,e[1]+30,p);
                p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(6);p.setColor(Color.rgb(90,55,35));
                canvas.drawLine(e[0]+40,e[1]+12,e[0]+58,e[1]-14,p);
                p.setStyle(Paint.Style.FILL);p.setColor(Color.RED);
                canvas.drawCircle(e[0]+58,e[1]-16,6,p);
                canvas.drawCircle(e[0]+12,e[1]+15,4,p);
            }
            drawOasis();
            if(!(invuln>0&&(tick/4)%2==0))drawHero();
            if(state==5){
                float t=(System.currentTimeMillis()-pourStart)/1000f;
                if(t<1.6f){
                    p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(40,160,235));p.setStrokeWidth(7);
                    canvas.drawLine(px+58,py+30,px+105,452,p);
                    p.setStyle(Paint.Style.FILL);
                }
            }
            canvas.restore();
            if(gust()){
                p.setStyle(Paint.Style.STROKE);p.setColor(Color.argb(150,220,180,110));p.setStrokeWidth(3);
                for(int i=0;i<70;i++){
                    float sx=((i*137-tick*18)%1000+1000)%1000-20;
                    float sy=(i*53)%540;
                    canvas.drawLine(sx,sy,sx+46,sy-4,p);
                }
                p.setStyle(Paint.Style.FILL);
            }
        }
        Path dropPath(float x,float y){
            Path path=new Path();
            path.moveTo(x,y-26);path.lineTo(x-11,y-4);path.lineTo(x+11,y-4);path.close();
            return path;
        }
        void drawHud(){
            text("♥ "+lives,70,42,30,Color.RED);
            text("💧 "+collected+" / "+drops.length,480,42,30,Color.rgb(20,90,160));
            text("★ "+score,870,42,30,Color.rgb(150,100,0));
            if(tick<msgUntil&&!msg.isEmpty())
                text(msg,480,92,25,Color.rgb(160,30,30));
        }
        void drawButtons(){
            p.setColor(Color.argb(150,0,0,0));
            canvas.drawCircle(80,460,48,p);canvas.drawCircle(200,460,48,p);
            canvas.drawCircle(880,460,52,p);
            text("◀",80,474,42,Color.WHITE);
            text("▶",200,474,42,Color.WHITE);
            text("▲",880,474,42,Color.WHITE);
        }
        protected void onDraw(Canvas c){
            super.onDraw(c);canvas=c;update();
            viewScale=Math.min(getWidth()/960f,getHeight()/540f);
            offX=(getWidth()-960*viewScale)/2;offY=(getHeight()-540*viewScale)/2;
            c.translate(offX,offY);c.scale(viewScale,viewScale);
            if(state==0){
                cam=2240;drawWorld();
                p.setColor(Color.argb(120,0,0,0));c.drawRect(0,0,960,540,p);
                text("واحة الصحراء",480,190,64,Color.WHITE);
                text("اجمع قطرات الماء كلها وأعد الحياة إلى الواحة",480,260,30,Color.WHITE);
                text("المس الشاشة للبدء",480,350,34,Color.YELLOW);
            }else{
                drawWorld();
                if(state==3)drawHeli();
                if(state==1||state==5||state==4)drawHud();
                if(state==1)drawButtons();
                if(state==2){
                    p.setColor(Color.argb(140,0,0,0));c.drawRect(0,0,960,540,p);
                    text(endTitle,480,220,48,Color.WHITE);
                    text("النقاط: "+score,480,290,34,Color.YELLOW);
                    text("المس الشاشة للعب من جديد",480,370,30,Color.WHITE);
                }
            }
            invalidate();
        }
        public boolean onTouchEvent(MotionEvent e){
            if(e.getActionMasked()==MotionEvent.ACTION_DOWN){
                if(state==0||state==2){startGame();return true;}
                if(state==4){cam=0;state=1;showMsg("اجمع قطرات الماء كلها وأعد الحياة إلى الواحة");return true;}
            }
            left=right=jumpHeld=false;
            if(e.getActionMasked()!=MotionEvent.ACTION_UP
            &&e.getActionMasked()!=MotionEvent.ACTION_CANCEL){
                for(int i=0;i<e.getPointerCount();i++){
                    float x=(e.getX(i)-offX)/viewScale,y=(e.getY(i)-offY)/viewScale;
                    if(Math.hypot(x-80,y-460)<58)left=true;
                    if(Math.hypot(x-200,y-460)<58)right=true;
                    if(Math.hypot(x-880,y-460)<62)jumpHeld=true;
                }
            }
            return true;
        }

        class DesertMusic{
            volatile float oasisMix=0,heliMix=0,gustMix=0;
            float[] scale={293.66f,311.13f,369.99f,392f,440f,466.16f,554.37f,587.33f};
            int[] melody={5,0,0,4,3,0,2,0,1,0,0,2,3,0,0,0,5,0,0,6,5,4,3,0,2,3,2,0,1,0,0,0};
            float[] vFreq=new float[16],vAmp=new float[16]; int[] vAge=new int[16];
            int vNext=0; float neyFreq=587.33f,neyTarget=587.33f,wind=0;
            java.util.Random rnd=new java.util.Random();
            void pluck(float f,float a){vFreq[vNext]=f;vAmp[vNext]=a;vAge[vNext]=0;vNext=(vNext+1)%16;}
            void start(){
                new Thread(()->{
                    int sr=22050,stepLen=(int)(sr*0.62f);
                    AudioTrack at=new AudioTrack(AudioManager.STREAM_MUSIC,sr,
                        AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT,8192,AudioTrack.MODE_STREAM);
                    at.play();short[] buf=new short[1024];long sample=0;int lastStep=-1;
                    float[] echo=new float[sr*3/4];int echoPos=0;
                    while(true){
                        for(int i=0;i<buf.length;i++,sample++){
                            int step=(int)((sample/stepLen)%32);
                            if(step!=lastStep){
                                lastStep=step;int n=melody[step];
                                if(n>0)pluck(scale[n-1],0.20f);
                                if(step%8==0)pluck(scale[0]/2,0.20f);
                                if(step%8==4)pluck(scale[4]/2,0.14f);
                                neyTarget=scale[(step/8)%2==0?7:4];
                            }
                            float t=sample/(float)sr,s=0;
                            for(int v=0;v<16;v++){
                                if(vAmp[v]<=0)continue;
                                float age=vAge[v]/(float)sr,decay=(float)Math.exp(-age*5);
                                s+=vAmp[v]*decay*(float)(Math.sin(2*Math.PI*vFreq[v]*age)
                                    +0.45*Math.sin(4*Math.PI*vFreq[v]*age)
                                    +0.18*Math.sin(6*Math.PI*vFreq[v]*age));
                                if(++vAge[v]>sr)vAmp[v]=0;
                            }
                            neyFreq+=(neyTarget-neyFreq)*0.0004f;
                            float vib=1+0.006f*(float)Math.sin(2*Math.PI*5*t);
                            s+=0.10f*(float)Math.sin(2*Math.PI*neyFreq*vib*t);
                            float[] chord={146.83f,116.54f,110f,146.83f};
                            float root=chord[(step/8)%4];
                            float swell=0.5f+0.5f*(float)Math.sin(
                                2*Math.PI*(sample%(stepLen*8))/(stepLen*8f)-Math.PI/2);
                            s+=0.045f*swell*(float)(Math.sin(2*Math.PI*root*t)
                                +Math.sin(2*Math.PI*root*1.5*t)
                                +Math.sin(2*Math.PI*root*2*t));
                            int inStep=(int)(sample%stepLen);
                            if(step%8==0&&inStep<2600)
                                s+=0.26f*(float)Math.exp(-inStep/700f)
                                  *(float)Math.sin(2*Math.PI*65*inStep/sr);
                            if(step%8==6&&inStep<900)
                                s+=0.07f*(float)Math.exp(-inStep/220f)*(rnd.nextFloat()*2-1);
                            wind+=0.002f*((rnd.nextFloat()*2-1)-wind);
                            s+=wind*(0.07f+gustMix*0.30f);
                            if(oasisMix>0)s+=oasisMix*0.035f*(rnd.nextFloat()*2-1)
                                *(0.6f+0.4f*(float)Math.sin(2*Math.PI*0.4*t));
                            if(heliMix>0)s+=heliMix*0.16f*(rnd.nextFloat()*2-1)
                                *((sample/(sr/13))%2==0?1:0.25f);
                            s*=1-heliMix*0.45f;
                            float e=echo[echoPos];
                            echo[echoPos]=s+e*0.35f;s+=e*0.40f;
                            echoPos=(echoPos+1)%echo.length;
                            if(s>1)s=1;if(s<-1)s=-1;
                            buf[i]=(short)(s*32767);
                        }
                        at.write(buf,0,buf.length);
                    }
                }).start();
            }
        }
    }
}
