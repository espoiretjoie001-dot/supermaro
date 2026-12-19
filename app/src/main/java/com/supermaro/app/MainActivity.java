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
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG); Canvas g;
        int st=0,tick=0,lives=3,score=0,got=0,poured=0,msgUntil=0,invuln=0;
        float px=80,py=396,vy=0,cam=1700,fill=0,pourFrom=0,pourTo=0,camelP=0,sc=1,ox,oy;
        boolean left,right,onGround,faceR=true,wavePlayed;
        String msg="",endTitle=""; long heliAt,pourAt;
        MediaPlayer player;
        float[][] plat={{300,380,150},{560,320,140},{820,380,160},{1120,310,150},{1400,370,170},{1700,300,150},{1980,370,160},{2260,310,150},{2500,380,140}};
        float[][] drops={{180,420},{360,335},{620,275},{700,420},{890,335},{1030,420},{1180,265},{1470,325},{1600,420},{1760,255},{2050,325},{2560,335}};
        boolean[] taken=new boolean[drops.length];
        float[][] foe={{950,428,1,880,1080},{1850,428,1,1780,1960},{2380,428,1,2320,2480}};
        float[] qx=new float[240],qy=new float[240],qvx=new float[240],qvy=new float[240];
        int[] ql=new int[240]; int qn=0;

        GameView(Context c){super(c);
            player=MediaPlayer.create(c,R.raw.desert);
            if(player!=null){player.setLooping(true);player.setVolume(.6f,.6f);player.start();}}
        void show(String s){msg=s;msgUntil=tick+260;}
        void start(){px=80;py=396;vy=0;lives=3;score=0;got=0;poured=0;fill=0;camelP=0;
            wavePlayed=false;cam=1700;st=4;
            for(int i=0;i<taken.length;i++)taken[i]=false;
            foe[0][0]=950;foe[1][0]=1850;foe[2][0]=2380;}
        void splash(float x,float y){for(int i=0;i<22;i++){int k=qn;qn=(qn+1)%240;
            qx[k]=x;qy[k]=y;qvx[k]=(float)(Math.random()*7-3.5);
            qvy[k]=(float)(-Math.random()*6-1);ql[k]=34;}}
        void wave(){new Thread(()->{int sr=22050;
            AudioTrack at=new AudioTrack(AudioManager.STREAM_MUSIC,sr,AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,8192,AudioTrack.MODE_STREAM);at.play();
            short[] buf=new short[1024];java.util.Random r=new java.util.Random();float lp=0;
            for(int n=0;n<sr*3;n+=1024){for(int i=0;i<1024;i++){float t=(n+i)/(float)sr;
                lp+=.08f*((r.nextFloat()*2-1)-lp);
                buf[i]=(short)(lp*Math.sin(Math.PI*Math.min(1,t/3))*24000);}
                at.write(buf,0,1024);}at.stop();at.release();}).start();}

        void update(){tick++;
            for(int i=0;i<240;i++)if(ql[i]>0){qx[i]+=qvx[i];qy[i]+=qvy[i];qvy[i]+=.35f;ql[i]--;}
            if(player!=null&&tick%30==0){float v=st==3?.25f:(cam>1900||st==5)?.4f:.6f;
                player.setVolume(v,v);}
            if(invuln>0)invuln--;
            if(st==4){cam-=7;if(cam<=0){cam=0;st=1;show("اجمع القطرات وأعد الماء إلى الواحة");}}
            else if(st==1){
                if(left){px-=5.5f;faceR=false;} if(right){px+=5.5f;faceR=true;}
                px=Math.max(20,Math.min(2860,px)); vy+=.55f; py+=vy; onGround=false;
                if(py>=396){py=396;vy=0;onGround=true;}
                for(float[] f:plat)if(vy>=0&&px+30>f[0]&&px<f[0]+f[2]&&py+64>=f[1]&&py+64<=f[1]+22){
                    py=f[1]-64;vy=0;onGround=true;}
                for(int i=0;i<drops.length;i++)if(!taken[i]){
                    float dx=px+18-drops[i][0],dy=py+30-drops[i][1];
                    if(dx*dx+dy*dy<1600){taken[i]=true;got++;score+=100;
                        splash(drops[i][0],drops[i][1]);show("قطرة ماء! "+got+" من "+drops.length);}}
                for(float[] e:foe){e[0]+=e[2]*1.6f;
                    if(e[0]<e[3]||e[0]>e[4])e[2]=-e[2];
                    if(invuln==0&&Math.abs(px+18-(e[0]+30))<42&&Math.abs(py+50-(e[1]+18))<42){
                        lives--;invuln=120;splash(px+18,py+30);
                        if(lives<=0){st=5;endTitle="سقط البطل في الرمال";}
                        else show("لسعة عقرب! بقي "+lives);}}
                float target=Math.max(0,Math.min(2240,px-320)); cam+=(target-cam)*.14f;
                if(px>2810){st=2;pourAt=System.currentTimeMillis();px=2820;py=396;
                    pourFrom=fill;pourTo=Math.min(1,fill+got/(float)drops.length);
                    poured=got;show("يصب البطل الماء في الواحة...");}}
            else if(st==2){float k=Math.min(1,(System.currentTimeMillis()-pourAt)/5000f);
                fill=pourFrom+(pourTo-pourFrom)*k; camelP=Math.min(1,k*1.4f);
                if(tick%4==0)splash(2920,438);
                if(k>=1){st=3;heliAt=System.currentTimeMillis();
                    if(!wavePlayed){wavePlayed=true;wave();}
                    show("الماء عاد... والجمال تشرب");}}
            else if(st==3){camelP=1;
                if(System.currentTimeMillis()-heliAt>6500){st=5;
                    endTitle=poured>=drops.length?"الواحة امتلأت من جديد!":
                    poured>=8?"عاد الماء إلى الواحة":"وصل بعض الماء إلى الواحة";}}
        }

        void txt(String s,float x,float y,float size,int col){p.setStyle(Paint.Style.FILL);
            p.setColor(col);p.setTextSize(size);p.setTextAlign(Paint.Align.CENTER);
            g.drawText(s,x,y,p);}
        void palm(float x,float y,float s){g.save();g.translate(x,y);g.scale(s,s);
            p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(120,85,45));p.setStrokeWidth(11);
            Path t=new Path();t.moveTo(0,0);t.quadTo(14,-70,30,-128);g.drawPath(t,p);
            p.setColor(Color.rgb(45,140,70));p.setStrokeWidth(6);
            for(int i=0;i<7;i++){float a=(float)(-Math.PI*.95+i*Math.PI/6.5);
                g.drawLine(30,-128,30+(float)Math.cos(a)*78,-128+(float)Math.sin(a)*52+26,p);}
            p.setStyle(Paint.Style.FILL);p.setColor(Color.rgb(200,130,40));
            g.drawCircle(22,-118,7,p);g.drawCircle(38,-114,7,p);g.restore();}
        void hero(float x,float y){g.save();g.translate(x,y);if(!faceR)g.scale(-1,1);
            float step=onGround&&(left||right)?(float)Math.sin(tick*.45f)*7:0;
            p.setStyle(Paint.Style.FILL);p.setColor(Color.rgb(90,60,35));
            g.drawRect(6+step,52,16+step,64,p);g.drawRect(22-step,52,32-step,64,p);
            Path robe=new Path();robe.moveTo(4,58);robe.lineTo(12,18);robe.lineTo(28,18);
            robe.lineTo(36,58);robe.close();p.setColor(Color.WHITE);g.drawPath(robe,p);
            p.setColor(Color.rgb(170,40,40));g.drawRect(10,34,22,7,p);
            p.setColor(Color.rgb(150,105,70));g.drawCircle(20,10,11,p);
            p.setColor(Color.WHITE);g.drawOval(7,-4,33,9,p);
            p.setColor(Color.rgb(170,40,40));g.drawRect(8,4,24,4,p);
            p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(150,105,70));p.setStrokeWidth(6);
            g.drawLine(30,24,42,36+step*.4f,p);
            p.setStyle(Paint.Style.FILL);p.setColor(Color.rgb(140,90,50));
            g.drawOval(38,34+step*.4f,54,54+step*.4f,p);
            p.setColor(Color.rgb(70,170,230));g.drawOval(42,36+step*.4f,50,44+step*.4f,p);
            g.restore();}
        void scorpion(float x,float y,float dir){float w=(float)Math.sin(tick*.5f+x)*3;
            p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(90,50,20));p.setStrokeWidth(4);
            for(int i=0;i<3;i++){float lx=x+14+i*14;
                g.drawLine(lx,y+22,lx-8,y+34+(i%2)*w,p);
                g.drawLine(lx,y+22,lx+10,y+34-(i%2)*w,p);}
            p.setStyle(Paint.Style.FILL);
            for(int i=0;i<4;i++){p.setColor(Color.rgb(140-i*12,85-i*8,35));
                g.drawOval(x+i*13,y+8+i,x+30+i*13,y+30,p);}
            float tx=x+(dir>0?62:-14);
            p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(120,70,30));p.setStrokeWidth(7);
            Path tail=new Path();tail.moveTo(x+(dir>0?55:8),y+14);
            tail.quadTo(tx+dir*18,y-18,tx+dir*4,y-30+w);g.drawPath(tail,p);
            p.setStyle(Paint.Style.FILL);p.setColor(Color.rgb(60,30,10));
            g.drawCircle(tx+dir*4,y-32+w,7,p);
            float cx=x+(dir>0?-6:58);p.setColor(Color.rgb(150,95,40));
            g.drawOval(cx-12,y+14,cx+12,y+30,p);
            g.drawOval(cx+dir*8-9,y+4,cx+dir*8+9,y+20,p);
            p.setColor(Color.BLACK);g.drawCircle(x+(dir>0?10:52),y+15,3,p);}
        void camel(float x,float y,float s,boolean drink){
            g.save();g.translate(x,y);g.scale(s,s);
            p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(150,105,60));p.setStrokeWidth(9);
            g.drawLine(-38,18,-40,58,p);g.drawLine(-24,20,-22,58,p);
            g.drawLine(30,18,34,58,p);g.drawLine(44,16,42,58,p);
            p.setStrokeWidth(6);g.drawLine(-58,-6,-66,26,p);
            p.setStyle(Paint.Style.FILL);p.setColor(Color.rgb(185,135,80));
            g.drawOval(-58,-24,58,24,p);g.drawOval(-26,-46,24,-14,p);
            p.setColor(Color.rgb(165,45,45));g.drawRect(-30,-38,34,20,p);
            p.setColor(Color.rgb(230,180,60));g.drawRect(-30,-24,34,5,p);
            float hx=-92,hy=drink?34:-38;
            p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(175,125,75));p.setStrokeWidth(15);
            Path neck=new Path();neck.moveTo(-48,-12);
            neck.quadTo(-78,drink?6:-34,hx,hy);g.drawPath(neck,p);
            p.setStyle(Paint.Style.FILL);p.setColor(Color.rgb(185,135,80));
            g.drawOval(hx-20,hy-9,hx+14,hy+9,p);
            p.setColor(Color.BLACK);g.drawCircle(hx-4,hy-3,3,p);
            g.restore();}
        void oasis(){float cx=2920,cy=448;
            p.setStyle(Paint.Style.FILL);p.setColor(Color.rgb(196,164,110));
            g.drawOval(cx-190,cy-34,cx+190,cy+34,p);
            if(fill>0){g.save();g.clipRect(cx-180,cy+26-52*fill,cx+180,cy+30);
                p.setColor(Color.rgb(45,150,215));g.drawOval(cx-180,cy-26,cx+180,cy+30,p);
                p.setColor(Color.argb(120,255,255,255));
                float sh=(tick*2)%360;g.drawOval(cx-180+sh,cy-8,cx-110+sh,cy+2,p);g.restore();}
            if(fill<.5f){p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(120,90,55));
                p.setStrokeWidth(2);
                for(int i=0;i<8;i++){float x=cx-150+i*42;
                    g.drawLine(x,cy-12,x+18,cy+8,p);g.drawLine(x+18,cy+8,x+6,cy+20,p);}}
            p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(150,115,70));p.setStrokeWidth(5);
            g.drawOval(cx-190,cy-34,cx+190,cy+34,p);
            palm(cx-205,462,1.05f);palm(cx+215,462,.9f);palm(cx+150,466,.65f);}
        void heli(float x,float y){p.setStyle(Paint.Style.FILL);
            p.setColor(Color.rgb(70,90,80));g.drawOval(x-70,y-32,x+70,y+30,p);
            g.drawRect(x+55,y-12,x+150,y+2,p);g.drawRect(x+142,y-34,x+156,y+8,p);
            p.setColor(Color.rgb(170,220,240));g.drawOval(x-62,y-24,x-8,y+14,p);
            p.setColor(Color.rgb(150,105,70));g.drawCircle(x-38,y-6,9,p);
            p.setColor(Color.WHITE);g.drawOval(x-49,y-17,x-27,y-7,p);
            p.setStyle(Paint.Style.STROKE);p.setColor(Color.DKGRAY);p.setStrokeWidth(5);
            float r=(tick%2==0)?105:60;g.drawLine(x-r,y-42,x+r,y-42,p);
            g.drawLine(x,y-42,x,y-30,p);g.drawLine(x-45,y+42,x+45,y+42,p);
            g.drawLine(x-30,y+28,x-38,y+42,p);g.drawLine(x+30,y+28,x+38,y+42,p);}

        protected void onDraw(Canvas c){g=c;update();
            sc=Math.min(getWidth()/960f,getHeight()/540f);
            ox=(getWidth()-960*sc)/2;oy=(getHeight()-540*sc)/2;
            p.setStyle(Paint.Style.FILL);p.setColor(Color.rgb(25,20,35));
            g.drawRect(0,0,getWidth(),getHeight(),p);
            g.save();g.translate(ox,oy);g.scale(sc,sc);g.clipRect(0,0,960,540);
            p.setColor(Color.rgb(135,200,235));g.drawRect(0,0,960,540,p);
            p.setColor(Color.rgb(255,214,110));g.drawCircle(850,78,42,p);
            p.setColor(Color.argb(90,255,240,190));g.drawCircle(850,78,64,p);
            p.setColor(Color.rgb(232,196,130));
            for(int i=0;i<5;i++){float x=i*280-(cam*.3f%280);
                g.drawOval(x-160,330,x+240,540,p);}
            g.save();g.translate(-cam,0);
            p.setColor(Color.rgb(240,205,140));g.drawRect(cam,460,960,80,p);
            p.setColor(Color.rgb(215,175,105));
            for(int i=0;i<24;i++)g.drawOval(cam+i*44+(i%3)*9,478+(i%4)*13,cam+i*44+26,486+(i%4)*13,p);
            for(float[] f:plat){p.setColor(Color.rgb(165,120,70));
                g.drawRoundRect(f[0],f[1],f[0]+f[2],f[1]+18,8,8,p);
                p.setColor(Color.rgb(120,85,45));g.drawRect(f[0]+8,f[1]+14,f[0]+f[2]-8,f[1]+18,p);}
            for(int i=0;i<drops.length;i++)if(!taken[i]){
                float bob=(float)Math.sin(tick*.08f+i)*5,x=drops[i][0],y=drops[i][1]+bob;
                p.setColor(Color.argb(70,80,190,255));g.drawCircle(x,y,22,p);
                Path d=new Path();d.moveTo(x,y-18);d.quadTo(x+13,y+2,x,y+14);
                d.quadTo(x-13,y+2,x,y-18);p.setColor(Color.rgb(45,160,235));g.drawPath(d,p);
                p.setColor(Color.WHITE);g.drawCircle(x-4,y+2,3.5f,p);}
            oasis();
            float cxm=3350-330*camelP;
            camel(cxm,402,1,st>=2&&camelP>.6f);
            camel(cxm+150,410,.82f,st>=2&&camelP>.6f);
            for(float[] e:foe)scorpion(e[0],e[1],e[2]);
            if(st==2){p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(70,180,240));
                p.setStrokeWidth(7);Path s=new Path();s.moveTo(px+48,py+42);
                s.quadTo(2890,420,2920,440);g.drawPath(s,p);}
            if(st!=3&&!(invuln>0&&tick%8<4))hero(px,py);
            if(st==3){float k=Math.min(1,(System.currentTimeMillis()-heliAt)/2500f);
                heli(2920,300-190*k);}
            for(int i=0;i<240;i++)if(ql[i]>0){p.setStyle(Paint.Style.FILL);
                p.setColor(Color.argb(Math.min(255,ql[i]*8),90,190,255));
                g.drawCircle(qx[i],qy[i],4,p);}
            g.restore();
            if((tick%900)>700&&(tick%900)<820){p.setStyle(Paint.Style.STROKE);
                p.setColor(Color.argb(110,240,210,150));p.setStrokeWidth(3);
                for(int i=0;i<60;i++){float x=((i*137-tick*18)%1000+1000)%1000;
                    float y=(i*53)%540;g.drawLine(x,y,x+46,y+4,p);}}
            for(int i=0;i<3;i++){p.setStyle(Paint.Style.FILL);
                p.setColor(i<lives?Color.rgb(220,50,60):Color.argb(70,0,0,0));
                g.drawCircle(34+i*36,34,13,p);}
            txt("القطرات: "+got+" / "+drops.length,480,40,26,Color.WHITE);
            txt("النقاط: "+score,850,40,24,Color.WHITE);
            if(tick<msgUntil)txt(msg,480,86,28,Color.rgb(60,40,20));
            if(st==1){p.setStyle(Paint.Style.FILL);p.setColor(Color.argb(90,0,0,0));
                g.drawCircle(70,462,44,p);g.drawCircle(180,462,44,p);g.drawCircle(888,462,48,p);
                txt("◀",70,476,36,Color.WHITE);txt("▶",180,476,36,Color.WHITE);
                txt("اقفز",888,474,24,Color.WHITE);}
            if(st==0||st==5){p.setStyle(Paint.Style.FILL);p.setColor(Color.argb(150,30,20,10));
                g.drawRect(0,0,960,540,p);
                txt(st==0?"بطل الواحة":endTitle,480,190,58,Color.rgb(255,220,140));
                txt(st==0?"اجمع قطرات الماء وأعد الحياة إلى الواحة":
                    "جمعت "+poured+" قطرة  •  النقاط "+score,480,248,27,Color.WHITE);
                p.setColor(Color.rgb(45,150,90));
                g.drawRoundRect(360,300,600,372,20,20,p);
                txt(st==0?"ابدأ اللعب":"العب من جديد",480,348,34,Color.WHITE);}
            g.restore();postInvalidateDelayed(16);}

        public boolean onTouchEvent(MotionEvent e){
            float x=(e.getX()-ox)/sc,y=(e.getY()-oy)/sc;
            if(e.getAction()==MotionEvent.ACTION_DOWN){
                if((st==0||st==5)&&x>340&&x<620&&y>285&&y<390){start();return true;}
                if(st==1&&x>820&&y>390&&onGround){vy=-15;onGround=false;}}
            if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL){
                left=right=false;}
            else if(st==1){left=x<125&&y>390;right=x>=125&&x<250&&y>390;}
            return true;}
    }
}
