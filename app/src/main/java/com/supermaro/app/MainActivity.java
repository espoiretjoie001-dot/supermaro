package com.supermaro.app;
import android.app.Activity;
import android.content.Context;
import android.graphics.*;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.*;

public class MainActivity extends Activity {
    protected void onCreate(Bundle b){super.onCreate(b);setContentView(new GameView(this));}

    class GameView extends View {
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG); Canvas g;
        int st=0,tk=0,lv=3,sc=0,col=0,inv=0,msgT=0;
        float px=80,py=396,vy=0,cam=1700,fill=0,camP=0,vs=1,ox,oy;
        boolean L,R,J,gr,fr=true,wv;
        String msg="",end=""; long hs,ps;
        MediaPlayer mp;
        float[][] pf={{300,380,150},{560,320,140},{820,380,160},{1120,310,150},
            {1400,370,170},{1700,300,150},{1980,370,160},{2260,310,150},{2500,380,140}};
        float[][] dr={{180,420},{360,335},{620,275},{700,420},{890,335},{1030,420},
            {1180,265},{1470,325},{1600,420},{1760,255},{2050,325},{2560,335}};
        boolean[] tkd=new boolean[dr.length];
        float[][] en={{950,1,880,1080},{1850,1,1780,1960},{2380,1,2320,2480}};
        float[] qx=new float[240],qy=new float[240],qvx=new float[240],qvy=new float[240];
        int[] ql=new int[240]; int qn=0;

        GameView(Context c){super(c);
         mp=MediaPlayer.create(c,com.supermaro.app.R.raw.desert);
            if(mp!=null){mp.setLooping(true);mp.setVolume(.6f,.6f);mp.start();}
        }
        void start(){px=80;py=396;vy=0;lv=3;sc=0;col=0;fill=0;camP=0;wv=false;
            cam=1700;st=4;for(int i=0;i<tkd.length;i++)tkd[i]=false;
            en[0][0]=950;en[1][0]=1850;en[2][0]=2380;}
        void splash(float x,float y){for(int i=0;i<22;i++){int k=qn;qn=(qn+1)%240;
            qx[k]=x;qy[k]=y;qvx[k]=(float)(Math.random()*7-3.5);
            qvy[k]=(float)(-Math.random()*6-1);ql[k]=34;}}
        void say(String s){msg=s;msgT=tk+220;}

        void upd(){tk++;
            for(int i=0;i<240;i++)if(ql[i]>0){ql[i]--;qx[i]+=qvx[i];qy[i]+=qvy[i];qvy[i]+=.35f;}
            if(mp!=null&&tk%30==0){float v=st==3?.25f:(cam>1900||st==5)?.4f:.6f;
                mp.setVolume(v,v);}
            if(inv>0)inv--;
            if(st==4){cam-=9;if(cam<=0){cam=0;st=1;say("اجمع القطرات واملأ الواحة");}}
            if(st==1){
                if(L){px-=7;fr=false;} if(R){px+=7;fr=true;}
                px=Math.max(20,Math.min(2860,px));
                if(J&&gr){vy=-16;gr=false;}
                vy+=.7f;py+=vy;gr=false;
                if(py>=396){py=396;vy=0;gr=true;}
                for(float[] a:pf)if(px+30>a[0]&&px<a[0]+a[2]&&vy>=0
                    &&py+64>=a[1]&&py+64<=a[1]+26){py=a[1]-64;vy=0;gr=true;}
                for(int i=0;i<dr.length;i++)if(!tkd[i]
                    &&Math.abs(px+15-dr[i][0])<42&&Math.abs(py+32-dr[i][1])<52){
                    tkd[i]=true;col++;sc+=100;splash(dr[i][0],dr[i][1]);
                    say("قطرة! "+col+" / "+dr.length);}
                for(float[] e:en){e[0]+=e[1]*2.2f;
                    if(e[0]<e[2]||e[0]>e[3])e[1]=-e[1];
                    if(inv==0&&Math.abs(px-e[0])<48&&py>350){
                        lv--;inv=110;vy=-10;splash(px+15,py+30);
                        if(lv<=0){st=5;end="انتهت الرحلة";}else say("لسعك عقرب!");}}
                float tg=Math.max(0,Math.min(2240,px-320));cam+=(tg-cam)*.14f;
                if(px>2820){if(col>=6){st=2;ps=System.currentTimeMillis();px=2820;fr=true;}
                    else{px=2820;say("اجمع 6 قطرات على الأقل");}}
            }
            if(st==2){float t=(System.currentTimeMillis()-ps)/5000f;
                fill=Math.min(1,t)*(0.35f+0.65f*col/dr.length);
                camP=Math.min(1,t);cam+=(2240-cam)*.08f;
                if(tk%5==0)splash(2920,448);
                if(t>=1){st=3;hs=System.currentTimeMillis();}}
            if(st==3){camP=1;float t=(System.currentTimeMillis()-hs)/6000f;
                if(t>=1){st=5;end=col>=dr.length?"عادت الحياة إلى الواحة!":"وصل الماء إلى الجمال";}}
                  }
                void txt(String s,float x,float y,float z,int c){p.setColor(c);p.setTextSize(z);
            p.setTextAlign(Paint.Align.CENTER);p.setFakeBoldText(true);g.drawText(s,x,y,p);}
        void dune(float base,float amp,float par,int c){Path d=new Path();d.moveTo(0,540);
            for(int x=0;x<=960;x+=40)d.lineTo(x,base+(float)Math.sin((x+cam*par)*.008f)*amp
                +(float)Math.sin((x+cam*par)*.021f)*amp*.4f);
            d.lineTo(960,540);d.close();p.setColor(c);g.drawPath(d,p);}
        void bg(){p.setShader(new LinearGradient(0,0,0,540,
                new int[]{Color.rgb(70,130,200),Color.rgb(250,200,130),Color.rgb(255,160,90)},
                null,Shader.TileMode.CLAMP));
            g.drawRect(0,0,960,540,p);p.setShader(null);
            float sx=780-cam*.05f;
            for(int i=5;i>0;i--){p.setColor(Color.argb(28,255,220,150));
                g.drawCircle(sx,105,34+i*22,p);}
            p.setColor(Color.rgb(255,236,180));g.drawCircle(sx,105,34,p);
            p.setColor(Color.argb(200,255,255,255));
            for(int i=0;i<4;i++){float cx=((i*340+tk*.3f-cam*.12f)%1100+1100)%1100-70,cy=55+i*34;
                g.drawOval(cx,cy,cx+130,cy+30,p);g.drawOval(cx+30,cy-16,cx+100,cy+22,p);}
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);p.setColor(Color.rgb(60,50,60));
            for(int i=0;i<5;i++){float bx=((i*210-tk*1.2f)%1050+1050)%1050,
                by=80+i*22+(float)Math.sin(tk*.1f+i)*5,f=(float)Math.sin(tk*.35f+i*2)*7;
                g.drawLine(bx-13,by+f,bx,by,p);g.drawLine(bx,by,bx+13,by+f,p);}
            p.setStyle(Paint.Style.FILL);
            dune(360,34,.15f,Color.rgb(232,184,120));
            dune(410,28,.35f,Color.rgb(222,164,96));
            dune(462,20,.6f,Color.rgb(210,146,76));}
        void dust(){boolean gust=(tk%900)>650&&(tk%900)<850;
            p.setStyle(Paint.Style.STROKE);int n=gust?90:26;
            for(int i=0;i<n;i++){float sp=gust?17:5,
                x=((i*137-tk*sp)%1020+1020)%1020-30,
                y=60+(i*53)%430+(float)Math.sin(tk*.2f+i)*6;
                p.setColor(Color.argb(gust?150:70,240,210,160));
                p.setStrokeWidth(gust?3:2);g.drawLine(x,y,x+(gust?52:24),y-4,p);}
            p.setStyle(Paint.Style.FILL);
            if(gust){p.setColor(Color.argb(46,235,195,135));g.drawRect(0,0,960,540,p);}}
        void hero(){if(inv>0&&tk%6<3)return;float w=(L||R)&&gr?(float)Math.sin(tk*.55f)*5:0;
            g.save();g.translate(px+15,py);if(!fr)g.scale(-1,1);
            p.setColor(Color.rgb(120,80,45));g.drawOval(-13,58+w*.4f,1,66+w*.4f,p);
            g.drawOval(4,58-w*.4f,18,66-w*.4f,p);
            Path r=new Path();r.moveTo(-14,64);r.lineTo(-9,24);r.lineTo(11,24);r.lineTo(17,64);r.close();
            p.setColor(Color.rgb(245,240,225));g.drawPath(r,p);
            p.setColor(Color.rgb(180,40,40));g.drawRect(-10,40,14,47,p);
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(8);p.setColor(Color.rgb(205,150,105));
            g.drawLine(8,30,22,44+w,p);p.setStyle(Paint.Style.FILL);
            p.setColor(Color.rgb(160,95,50));g.drawOval(16,40+w,34,60+w,p);
            p.setColor(Color.rgb(205,150,105));g.drawCircle(2,14,12,p);
            p.setColor(Color.WHITE);g.drawOval(-12,-2,16,12,p);
            p.setColor(Color.rgb(40,40,40));g.drawOval(-12,4,16,9,p);
            p.setColor(Color.BLACK);g.drawCircle(8,14,2,p);g.restore();}
        void scorp(float x,float d){g.save();g.translate(x+30,446);g.scale(d,1);
            float w=(float)Math.sin(tk*.5f+x)*3;
            p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(90,50,20));p.setStrokeWidth(4);
            for(int i=0;i<3;i++){float lx=-14+i*14;
                g.drawLine(lx,8,lx-9,20+(i%2)*w,p);g.drawLine(lx,8,lx+10,20-(i%2)*w,p);}
            p.setStyle(Paint.Style.FILL);
            for(int i=0;i<4;i++){p.setColor(Color.rgb(150-i*14,92-i*9,38));
                g.drawOval(-34+i*13,-8+i,-4+i*13,13,p);}
            p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(120,70,30));p.setStrokeWidth(7);
            Path t=new Path();t.moveTo(-30,-4);t.quadTo(-52,-28,-38,-42+w);g.drawPath(t,p);
            p.setStyle(Paint.Style.FILL);p.setColor(Color.rgb(60,30,10));
            g.drawCircle(-38,-44+w,7,p);
            p.setColor(Color.rgb(160,100,42));
            g.drawOval(16,-2,42,14,p);g.drawOval(28,-14,46,2,p);
            p.setColor(Color.BLACK);g.drawCircle(20,-4,3,p);g.restore();}
        void camel(float x,float s,boolean drink){g.save();g.translate(x,398);g.scale(s,s);
            p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(150,105,60));p.setStrokeWidth(9);
            g.drawLine(-38,18,-40,62,p);g.drawLine(-22,20,-20,62,p);
            g.drawLine(30,18,34,62,p);g.drawLine(44,16,42,62,p);
            p.setStrokeWidth(6);g.drawLine(-58,-4,-66,28,p);
            p.setStyle(Paint.Style.FILL);p.setColor(Color.rgb(196,144,84));
            g.drawOval(-62,-26,58,26,p);g.drawOval(-24,-52,26,-14,p);
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(17);p.setColor(Color.rgb(196,144,84));
            float hy=drink?34:-38;g.drawLine(48,-14,78,hy,p);
            p.setStyle(Paint.Style.FILL);g.drawOval(70,hy-9,104,hy+9,p);
            p.setColor(Color.rgb(170,45,45));g.drawRect(-20,-48,22,-24,p);
            p.setColor(Color.rgb(240,200,90));g.drawRect(-20,-32,22,-27,p);
            p.setColor(Color.BLACK);g.drawCircle(88,hy-3,3,p);g.restore();}
        void palm(float x,float s){g.save();g.translate(x,462);g.scale(s,s);
            p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(130,90,55));p.setStrokeWidth(11);
            Path t=new Path();t.moveTo(0,0);t.quadTo(14,-70,34,-128);g.drawPath(t,p);
            p.setColor(Color.rgb(45,140,70));p.setStrokeWidth(7);
            for(int i=0;i<7;i++){float a=(float)(Math.PI*(.08+i*.14f));
                g.drawLine(34,-128,34+(float)Math.cos(a)*76,-128-(float)Math.sin(a)*44,p);}
            p.setStyle(Paint.Style.FILL);p.setColor(Color.rgb(230,150,40));
            g.drawCircle(26,-118,7,p);g.drawCircle(42,-114,7,p);g.restore();}
        void oasis(){p.setColor(Color.rgb(190,150,100));g.drawOval(2780,430,3060,492,p);
            p.setColor(Color.rgb(215,180,125));g.drawOval(2805,438,3035,484,p);
            if(fill<.5f){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);
                p.setColor(Color.rgb(140,105,70));
                g.drawLine(2860,458,2920,466,p);g.drawLine(2920,466,2985,456,p);
                g.drawLine(2895,474,2950,470,p);p.setStyle(Paint.Style.FILL);}
            if(fill>0){g.save();g.clipRect(2805,484-46*fill,3035,484);
                p.setColor(Color.rgb(40,150,220));g.drawOval(2805,438,3035,484,p);
                p.setColor(Color.argb(120,255,255,255));
                g.drawOval(2850+(tk%40),452,2960+(tk%40),462,p);g.restore();}
            palm(2760,1);palm(3075,.85f);}
        void heli(){float t=Math.min(1,(System.currentTimeMillis()-hs)/3500f);
            float x=3450-420*t,y=90+150*t+(float)Math.sin(tk*.2f)*4;
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(5);p.setColor(Color.rgb(50,50,55));
            float r=(tk%2==0)?95:55;g.drawLine(x-r,y-38,x+r,y-38,p);
            g.drawLine(x,y-38,x,y-20,p);g.drawLine(x-42,y+34,x+42,y+34,p);
            p.setStyle(Paint.Style.FILL);p.setColor(Color.rgb(70,110,90));
            g.drawOval(x-58,y-24,x+58,y+30,p);
            p.setColor(Color.rgb(60,95,80));g.drawRect(x+48,y-8,x+118,y+4,p);
            p.setColor(Color.rgb(170,220,240));g.drawOval(x-46,y-16,x-4,y+16,p);
            p.setColor(Color.rgb(205,150,105));g.drawCircle(x-25,y-2,9,p);
            p.setColor(Color.WHITE);g.drawOval(x-35,y-14,x-15,y-4,p);}
        protected void onDraw(Canvas c){g=c;upd();
            vs=Math.min(getWidth()/960f,getHeight()/540f);
            ox=(getWidth()-960*vs)/2;oy=(getHeight()-540*vs)/2;
            g.save();g.translate(ox,oy);g.scale(vs,vs);
            bg();g.save();g.translate(-cam,0);
            p.setColor(Color.rgb(205,150,80));g.drawRect(cam,460,960,80,p);
            for(float[] a:pf){p.setColor(Color.rgb(160,115,70));
                g.drawRoundRect(a[0],a[1],a[0]+a[2],a[1]+20,9,9,p);
                p.setColor(Color.rgb(190,145,90));g.drawRect(a[0],a[1],a[0]+a[2],a[1]+7,p);}
            for(int i=0;i<dr.length;i++)if(!tkd[i]){
                float bob=(float)Math.sin(tk*.12f+i)*5;
                p.setColor(Color.argb(70,120,200,255));g.drawCircle(dr[i][0],dr[i][1]+bob,22,p);
                p.setColor(Color.rgb(50,160,240));
                Path d=new Path();d.moveTo(dr[i][0],dr[i][1]-20+bob);
                d.quadTo(dr[i][0]+15,dr[i][1]+4+bob,dr[i][0],dr[i][1]+15+bob);
                d.quadTo(dr[i][0]-15,dr[i][1]+4+bob,dr[i][0],dr[i][1]-20+bob);g.drawPath(d,p);
                p.setColor(Color.WHITE);g.drawCircle(dr[i][0]-5,dr[i][1]+4+bob,4,p);}
            oasis();
            float cx=3380-330*camP;camel(cx,1,camP>.7f);camel(cx+105,.82f,camP>.7f);
            for(float[] e:en)scorp(e[0],e[1]);
            if(st==2){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(9);
                p.setColor(Color.rgb(70,180,250));
                g.drawLine(px+42,py+48,2920,450,p);p.setStyle(Paint.Style.FILL);}
            if(st!=3)hero();if(st==3)heli();
            p.setColor(Color.rgb(90,190,255));
            for(int i=0;i<240;i++)if(ql[i]>0)g.drawCircle(qx[i],qy[i],4,p);
            g.restore();dust();
            for(int i=0;i<lv;i++){p.setColor(Color.rgb(220,50,60));
                g.drawCircle(36+i*34,36,13,p);}
            txt("💧 "+col+" / "+dr.length,480,42,30,Color.WHITE);
            if(tk<msgT)txt(msg,480,86,28,Color.WHITE);
            if(st==1){p.setColor(Color.argb(90,0,0,0));
                g.drawCircle(75,465,52,p);g.drawCircle(215,465,52,p);g.drawCircle(885,465,56,p);
                txt("◀",75,482,44,Color.WHITE);txt("▶",215,482,44,Color.WHITE);
                txt("▲",885,482,44,Color.WHITE);}
            if(st==0){p.setColor(Color.argb(120,0,0,0));g.drawRect(0,0,960,540,p);
                txt("ماء الواحة",480,190,72,Color.WHITE);
                txt("اجمع القطرات، تجنب العقارب، وأعد الماء إلى الجمال",480,255,28,Color.WHITE);
                p.setColor(Color.rgb(40,150,90));g.drawRoundRect(360,310,600,385,24,24,p);
                txt("ابدأ",480,362,42,Color.WHITE);}
            if(st==5){p.setColor(Color.argb(120,0,0,0));g.drawRect(0,0,960,540,p);
                txt(end,480,210,52,Color.WHITE);
                txt("النقاط: "+sc,480,275,32,Color.WHITE);
                p.setColor(Color.rgb(40,150,90));g.drawRoundRect(350,320,610,395,24,24,p);
                txt("العب مجددًا",480,372,38,Color.WHITE);}
            g.restore();postInvalidateDelayed(16);}
        public boolean onTouchEvent(MotionEvent e){
            if(e.getActionMasked()==MotionEvent.ACTION_DOWN&&(st==0||st==5)){start();return true;}
            L=R=J=false;
            int a=e.getActionMasked();
            if(a!=MotionEvent.ACTION_UP&&a!=MotionEvent.ACTION_CANCEL)
                for(int i=0;i<e.getPointerCount();i++){
                    float x=(e.getX(i)-ox)/vs,y=(e.getY(i)-oy)/vs;
                    if(y>400&&x<145)L=true;
                    else if(y>400&&x<290)R=true;
                    else if(y>400&&x>800)J=true;}
            return true;}
    }
}
