package com.supermaro.app;
import android.app.Activity;import android.content.Context;import android.graphics.*;
import android.media.*;import android.os.Bundle;import android.view.*;
public class MainActivity extends Activity{
protected void onCreate(Bundle b){super.onCreate(b);setContentView(new G(this));}
class G extends View{
Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);Canvas c;int st=0,tk=0,lv=3,sc=0,col=0,por=0,mu=0,inv=0;
float px=80,py=396,vy=0,cam=2240,fill=0,pf=0,pt=0,cp=0,vs=1,ox,oy;
boolean L,R,J,og,fr=true,ino,full,wv;String ms="",et="";long hs,ps;
ToneGenerator tg=new ToneGenerator(AudioManager.STREAM_MUSIC,50);
float[][] pl={{300,380,150},{560,320,140},{820,380,160},{1120,310,150},{1400,370,170},{1700,300,150},{1980,370,160},{2260,310,150},{2500,380,140}};
float[][] dr={{180,420},{360,335},{620,275},{700,420},{890,335},{1030,420},{1180,265},{1470,325},{1600,420},{1760,255},{2050,325},{2560,335}};
boolean[] dt=new boolean[12];
float[][] en={{950,428,1,880,1080},{1850,428,1,1780,1960},{2380,428,1,2320,2480}};
float[] qx=new float[240],qy=new float[240],qvx=new float[240],qvy=new float[240];int[] ql=new int[240];int qn=0;
Mus mus=new Mus();
G(Context x){super(x);mus.start();}
void msg(String s){ms=s;mu=tk+240;}
void start(){px=80;py=396;vy=0;lv=3;sc=0;col=0;por=0;fill=0;cp=0;ino=false;full=false;wv=false;cam=2240;st=4;
for(int i=0;i<12;i++)dt[i]=false;en[0][0]=950;en[1][0]=1850;en[2][0]=2380;}
void splash(float x,float y){for(int i=0;i<22;i++){int k=qn;qn=(qn+1)%240;qx[k]=x;qy[k]=y;
qvx[k]=(float)(Math.random()*7-3.5);qvy[k]=(float)(-Math.random()*6-1);ql[k]=34;}}
void wave(){new Thread(()->{int sr=22050;AudioTrack a=new AudioTrack(AudioManager.STREAM_MUSIC,sr,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT,8192,AudioTrack.MODE_STREAM);
a.play();short[] b=new short[1024];java.util.Random r=new java.util.Random();float lp=0;
for(int n=0;n<sr*3;n+=1024){for(int i=0;i<1024;i++){float t=(n+i)/(float)sr;lp+=0.08f*((r.nextFloat()*2-1)-lp);
b[i]=(short)(lp*Math.sin(Math.PI*Math.min(1,t/3))*24000);}a.write(b,0,1024);}a.stop();a.release();}).start();}
void upd(){tk++;boolean gust=(tk%900)>700&&(tk%900)<820;
mus.oa=(cam>1900||st==5)?1:0;mus.he=st==3?1:0;mus.gu=gust?1:0;
for(int i=0;i<240;i++)if(ql[i]>0){ql[i]--;qx[i]+=qvx[i];qy[i]+=qvy[i];qvy[i]+=0.35f;}
if(inv>0)inv--;
if(st==4){cam-=7;if(cam<=0){cam=0;st=1;msg("اجمع 12 قطرة ماء");}return;}
if(st==2){float t=(System.currentTimeMillis()-ps)/4500f;if(t>1)t=1;
fill=pf+(pt-pf)*t;cp=Math.max(0,Math.min(1,(t-0.35f)/0.65f));
if(full&&!wv&&t>0.6f){wv=true;wave();}
if(t>=1){if(full){st=3;hs=System.currentTimeMillis();py=-300;}
else{st=1;msg("الواحة تحتاج ماء أكثر، اجمع الباقي");}}return;}
if(st==3){if(System.currentTimeMillis()-hs>6500){et="أحسنت! عادت الحياة إلى الواحة";st=5;}return;}
if(st!=1)return;
if(L){px-=5;fr=false;}if(R){px+=5;fr=true;}
if(px<20)px=20;if(px>2960)px=2960;
vy+=0.7f;py+=vy;og=false;
for(float[] a:pl)if(px+30>a[0]&&px<a[0]+a[2]&&py+64>=a[1]&&py+64-vy<=a[1]+14&&vy>=0){py=a[1]-64;vy=0;og=true;}
if(py>=396){py=396;vy=0;og=true;}
if(J&&og){vy=-15;og=false;}
cam=Math.max(0,Math.min(2240,px-320));
for(int i=0;i<12;i++)if(!dt[i]&&Math.abs(px+20-dr[i][0])<42&&Math.abs(py+32-dr[i][1])<52){
dt[i]=true;col++;sc+=100;splash(dr[i][0],dr[i][1]);tg.startTone(ToneGenerator.TONE_PROP_BEEP,100);
msg("قطرة "+col+" من 12");}
for(float[] e:en){e[0]+=e[2]*1.6f;if(e[0]<e[3]||e[0]>e[4])e[2]=-e[2];
if(inv==0&&Math.abs(px-e[0])<48&&Math.abs(py+20-e[1])<58){
if(vy>2&&py+64<e[1]+34){e[0]=-500;vy=-11;sc+=200;splash(e[0]+30,e[1]);}
else{lv--;inv=110;px-=70;tg.startTone(ToneGenerator.TONE_PROP_NACK,200);
if(lv<=0){et="انتهت المحاولة، حاول من جديد";st=5;}}}}
boolean near=px>2720;
if(near&&!ino){ino=true;
if(col>por){por=col;full=col>=12;pf=fill;pt=col/12f;ps=System.currentTimeMillis();st=2;
msg(full?"صب الماء كله في الواحة":"صب ما جمعته في الواحة");}}
if(!near)ino=false;
}
void txt(String s,float x,float y,float z,int colr){p.setStyle(Paint.Style.FILL);p.setColor(colr);
p.setTextSize(z);p.setTextAlign(Paint.Align.CENTER);c.drawText(s,x,y,p);}
void camel(float x,float y,float s,boolean dk){c.save();c.translate(x,y);c.scale(s,s);
p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(150,105,60));p.setStrokeWidth(9);
c.drawLine(-38,18,-40,58,p);c.drawLine(-22,20,-20,58,p);c.drawLine(30,18,34,58,p);c.drawLine(44,16,42,58,p);
p.setStrokeWidth(6);c.drawLine(-58,-6,-68,28,p);
p.setStyle(Paint.Style.FILL);p.setColor(Color.rgb(196,144,84));
c.drawOval(-62,-26,58,28,p);c.drawOval(-26,-52,24,-8,p);
p.setColor(Color.rgb(178,34,52));c.drawRect(-24,-46,18,-14,p);
p.setColor(Color.rgb(240,190,60));c.drawRect(-24,-20,18,-14,p);
p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(196,144,84));p.setStrokeWidth(17);
Path n=new Path();n.moveTo(44,-12);
if(dk)n.quadTo(78,2,88,34);else n.quadTo(74,-34,86,-52);
c.drawPath(n,p);p.setStyle(Paint.Style.FILL);
float hx=dk?92:90,hy=dk?38:-56;
c.drawOval(hx-16,hy-11,hx+20,hy+11,p);c.drawCircle(hx-8,hy-14,6,p);
p.setColor(Color.BLACK);c.drawCircle(hx+4,hy-3,3,p);c.restore();}
void scorp(float x,float y,float d){float w=(float)Math.sin(tk*0.5f+x)*3;
p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(90,50,20));p.setStrokeWidth(4);
for(int i=0;i<3;i++){float lx=x+12+i*14;
c.drawLine(lx,y+22,lx-8,y+36+(i%2)*w,p);c.drawLine(lx,y+22,lx+10,y+36-(i%2)*w,p);}
p.setStyle(Paint.Style.FILL);
for(int i=0;i<4;i++){p.setColor(Color.rgb(145-i*13,88-i*9,36));
c.drawOval(x+i*13,y+8+i,x+32+i*13,y+31,p);}
float tx=x+(d>0?64:-16);
p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(120,70,30));p.setStrokeWidth(7);
Path t=new Path();t.moveTo(x+(d>0?56:8),y+14);t.quadTo(tx+d*20,y-20,tx+d*4,y-32+w);c.drawPath(t,p);
p.setStyle(Paint.Style.FILL);p.setColor(Color.rgb(60,30,10));c.drawCircle(tx+d*4,y-34+w,7,p);
float cx=x+(d>0?-8:60);p.setColor(Color.rgb(155,98,42));
c.drawOval(cx-13,y+13,cx+13,y+31,p);c.drawOval(cx+d*9-10,y+3,cx+d*9+10,y+21,p);
p.setColor(Color.BLACK);c.drawCircle(x+(d>0?10:54),y+15,3,p);}
void palm(float x,float y){p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(120,80,40));p.setStrokeWidth(13);
Path t=new Path();t.moveTo(x,y);t.quadTo(x+18,y-90,x+42,y-160);c.drawPath(t,p);
p.setColor(Color.rgb(34,140,60));p.setStrokeWidth(7);
for(int i=0;i<7;i++){float a=(float)(-2.8+i*0.45);Path f=new Path();f.moveTo(x+42,y-160);
f.quadTo(x+42+(float)Math.cos(a)*70,y-160+(float)Math.sin(a)*55-25,
x+42+(float)Math.cos(a)*125,y-160+(float)Math.sin(a)*80+35);c.drawPath(f,p);}
p.setStyle(Paint.Style.FILL);p.setColor(Color.rgb(150,90,20));
c.drawCircle(x+34,y-150,8,p);c.drawCircle(x+52,y-148,8,p);}
protected void onDraw(Canvas cv){c=cv;upd();
vs=Math.min(getWidth()/960f,getHeight()/540f);ox=(getWidth()-960*vs)/2;oy=(getHeight()-540*vs)/2;
c.drawColor(Color.rgb(30,20,10));c.save();c.translate(ox,oy);c.scale(vs,vs);
for(int i=0;i<18;i++){p.setColor(Color.rgb(255,214-i*6,150-i*5));c.drawRect(0,i*22,960,22,p);}
p.setColor(Color.rgb(255,240,190));c.drawCircle(830,78,42,p);
c.save();c.translate(-cam*0.35f,0);p.setColor(Color.rgb(232,190,120));
for(int i=0;i<6;i++)c.drawOval(i*420-100,330, i*420+430,540,p);c.restore();
c.save();c.translate(-cam,0);
p.setColor(Color.rgb(240,205,140));c.drawRect(0,460,3200,80,p);
p.setColor(Color.rgb(214,170,100));c.drawRect(0,460,3200,10,p);
for(float[] a:pl){p.setColor(Color.rgb(170,120,70));c.drawRect(a[0],a[1],a[0]+a[2],a[1]+22,p);
p.setColor(Color.rgb(205,160,95));c.drawRect(a[0],a[1],a[0]+a[2],a[1]+7,p);}
float bx=2920,by=472;
p.setColor(Color.rgb(120,85,50));c.drawOval(bx-190,by-42,bx+190,by+42,p);
p.setColor(Color.rgb(165,125,78));c.drawOval(bx-172,by-36,bx+172,by+36,p);
p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(90,60,35));p.setStrokeWidth(3);
for(int i=0;i<9;i++){float sx=bx-140+i*35;Path k=new Path();k.moveTo(sx,by-18);
k.lineTo(sx+12,by-4);k.lineTo(sx+2,by+10);k.lineTo(sx+16,by+22);c.drawPath(k,p);}
p.setStyle(Paint.Style.FILL);
if(fill>0){c.save();Path clip=new Path();clip.addOval(new RectF(bx-172,by-36,bx+172,by+36),Path.Direction.CW);
c.clipPath(clip);float wy=by+36-72*fill;
p.setColor(Color.rgb(40,150,220));c.drawRect(bx-172,wy,bx+172,by+36,p);
p.setColor(Color.argb(150,180,230,255));
for(int i=0;i<5;i++)c.drawOval(bx-140+i*62+((tk+i*17)%20),wy+4,bx-90+i*62+((tk+i*17)%20),wy+11,p);
c.restore();}
palm(2745,468);palm(3105,468);
float cx1=3060+(2785-3060)*cp,cx2=3140+(2865-3140)*cp;
camel(cx1,398,0.95f,cp>0.75f);camel(cx2,410,0.8f,cp>0.85f);
for(int i=0;i<12;i++)if(!dt[i]){float bob=(float)Math.sin(tk*0.12f+i)*5;
p.setColor(Color.argb(90,80,190,255));c.drawCircle(dr[i][0],dr[i][1]+bob,22,p);
p.setColor(Color.rgb(40,160,240));Path d=new Path();d.moveTo(dr[i][0],dr[i][1]-20+bob);
d.quadTo(dr[i][0]+15,dr[i][1]+6+bob,dr[i][0],dr[i][1]+16+bob);
d.quadTo(dr[i][0]-15,dr[i][1]+6+bob,dr[i][0],dr[i][1]-20+bob);c.drawPath(d,p);
p.setColor(Color.WHITE);c.drawCircle(dr[i][0]-5,dr[i][1]+4+bob,4,p);}
for(float[] e:en)if(e[0]>-100)scorp(e[0],e[1],e[2]);
for(int i=0;i<240;i++)if(ql[i]>0){p.setColor(Color.argb(Math.min(255,ql[i]*7),90,200,255));
c.drawCircle(qx[i],qy[i],4,p);}
if(st==2){p.setColor(Color.rgb(60,170,240));
for(int i=0;i<26;i++){float fx=px+52+(bx-60-(px+52))*i/26f;
float fy=py+18+(by-20-(py+18))*i/26f+(float)Math.sin(i*0.7+tk*0.6)*4;
c.drawCircle(fx,fy,5,p);}}
if(st!=3&&!(inv>0&&tk%8<4)){float hx=px,hy=py;
p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(60,50,90));p.setStrokeWidth(10);
float sw=og?0:(float)Math.sin(tk*0.45f)*12;
c.drawLine(hx+20,hy+42,hx+12+sw,hy+64,p);c.drawLine(hx+20,hy+42,hx+30-sw,hy+64,p);
p.setStyle(Paint.Style.FILL);p.setColor(Color.rgb(200,60,50));c.drawRect(hx+6,hy+20,hx+36,hy+46,p);
p.setColor(Color.rgb(245,200,160));c.drawCircle(hx+21,hy+12,14,p);
p.setColor(Color.WHITE);c.drawArc(hx+5,hy-6,hx+37,hy+18,180,180,true,p);
c.drawRect(hx+5,hy+2,hx+37,hy+20,p);
p.setColor(Color.BLACK);c.drawCircle(hx+(fr?27:15),hy+12,3,p);
p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(245,200,160));p.setStrokeWidth(8);
c.drawLine(hx+32,hy+28,hx+50,hy+18,p);p.setStyle(Paint.Style.FILL);
p.setColor(Color.rgb(150,100,50));c.drawOval(hx+42,hy+8,hx+64,hy+34,p);
p.setColor(Color.rgb(60,170,240));c.drawRect(hx+46,hy+22,hx+60,hy+30,p);}
if(st==3){float t=(System.currentTimeMillis()-hs)/6500f;
float hx2=cam+1050-t*420,hy2=90+(float)Math.sin(tk*0.08f)*8;
p.setColor(Color.rgb(70,90,80));c.drawOval(hx2,hy2,hx2+150,hy2+58,p);
c.drawRect(hx2+140,hy2+18,hx2+235,hy2+32,p);
p.setColor(Color.rgb(170,220,240));c.drawOval(hx2+14,hy2+10,hx2+70,hy2+42,p);
p.setStyle(Paint.Style.STROKE);p.setColor(Color.DKGRAY);p.setStrokeWidth(6);
float rw=(tk%2==0)?150:60;c.drawLine(hx2+75-rw,hy2-12,hx2+75+rw,hy2-12,p);
c.drawLine(hx2+75,hy2-12,hx2+75,hy2+4,p);p.setStyle(Paint.Style.FILL);
p.setColor(Color.rgb(245,200,160));c.drawCircle(hx2+38,hy2+28,11,p);
p.setColor(Color.WHITE);c.drawArc(hx2+25,hy2+14,hx2+51,hy2+34,180,180,true,p);
txt("إلى اللقاء يا بطل الصحراء",hx2+80,hy2+92,24,Color.WHITE);}
c.restore();
if((tk%900)>700&&(tk%900)<820){p.setStyle(Paint.Style.STROKE);
p.setColor(Color.argb(120,240,210,150));p.setStrokeWidth(3);
for(int i=0;i<70;i++){float sx=((i*137-tk*18)%1000+1000)%1000,sy=(i*53)%520;
c.drawLine(sx,sy,sx+46,sy+4,p);}p.setStyle(Paint.Style.FILL);}
p.setColor(Color.argb(150,0,0,0));c.drawRect(14,12,330,58,p);
txt("القطرات "+col+"/12   النقاط "+sc,172,38,24,Color.WHITE);
txt("القلوب "+lv,172,64,22,Color.rgb(255,150,150));
if(tk<mu)txt(ms,480,105,30,Color.WHITE);
if(st==0){p.setColor(Color.argb(170,20,30,60));c.drawRect(0,0,960,540,p);
txt("بطل الصحراء",480,170,64,Color.rgb(255,220,120));
txt("اجمع قطرات الماء واصببها في الواحة الجافة",480,230,30,Color.WHITE);
p.setColor(Color.rgb(40,160,90));c.drawRoundRect(380,300,580,375,24,24,p);
txt("ابدأ اللعب",480,350,38,Color.WHITE);}
if(st==5){p.setColor(Color.argb(170,20,30,60));c.drawRect(0,0,960,540,p);
txt(et,480,200,42,Color.rgb(255,220,120));txt("النقاط: "+sc,480,265,32,Color.WHITE);
p.setColor(Color.rgb(40,160,90));c.drawRoundRect(380,320,580,395,24,24,p);
txt("العب من جديد",480,370,36,Color.WHITE);}
if(st==1){p.setColor(Color.argb(110,255,255,255));
c.drawCircle(80,455,48,p);c.drawCircle(195,455,48,p);c.drawCircle(880,455,52,p);
txt("◀",80,470,42,Color.DKGRAY);txt("▶",195,470,42,Color.DKGRAY);txt("⬆",880,472,42,Color.DKGRAY);}
c.restore();postInvalidateDelayed(16);}
public boolean onTouchEvent(MotionEvent e){float x=(e.getX()-ox)/vs,y=(e.getY()-oy)/vs;
int a=e.getActionMasked();
if(a==MotionEvent.ACTION_DOWN){
if((st==0||st==5)&&x>380&&x<580&&y>295&&y<400){start();return true;}}
L=R=J=false;
if(a!=MotionEvent.ACTION_UP&&a!=MotionEvent.ACTION_CANCEL){
for(int i=0;i<e.getPointerCount();i++){float px2=(e.getX(i)-ox)/vs,py2=(e.getY(i)-oy)/vs;
if(py2>390){if(px2<140)L=true;else if(px2<260)R=true;else if(px2>800)J=true;}}}
return true;}
class Mus{volatile float oa,he,gu;boolean run=true;
float[] sc2={293.66f,311.13f,369.99f,392f,440f,466.16f,554.37f,587.33f};
int[] mel={1,0,0,0,2,0,3,0,4,0,0,3,2,0,0,0,1,0,0,0,2,0,3,4,5,0,4,3,2,0,1,0};
float[] vf=new float[16],va=new float[16];int[] vg=new int[16];int vn=0;
float nf=587.33f,nt=587.33f,wind=0;java.util.Random rnd=new java.util.Random();
void pluck(float f,float a){vf[vn]=f;va[vn]=a;vg[vn]=0;vn=(vn+1)%16;}
void start(){new Thread(()->{int sr=22050,sl=(int)(sr*0.85f);
AudioTrack a=new AudioTrack(AudioManager.STREAM_MUSIC,sr,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT,8192,AudioTrack.MODE_STREAM);
a.play();short[] b=new short[1024];long sm=0;int ls=-1;
float[] echo=new float[sr*3/4];int ep=0;
while(run){for(int i=0;i<1024;i++,sm++){int step=(int)((sm/sl)%32);
if(step!=ls){ls=step;int n=mel[step];if(n>0)pluck(sc2[n-1],0.12f);
if(step%16==0)pluck(sc2[0]/2,0.14f);nt=sc2[(step/8)%2==0?7:4];}
float t=sm/(float)sr,s=0;
for(int v=0;v<16;v++)if(va[v]>0){float age=vg[v]/(float)sr;
s+=va[v]*(float)Math.exp(-age*4)*(float)(Math.sin(2*Math.PI*vf[v]*age)+0.4*Math.sin(4*Math.PI*vf[v]*age));
if(++vg[v]>sr)va[v]=0;}
nf+=(nt-nf)*0.0004f;
s+=0.045f*(float)Math.sin(2*Math.PI*nf*(1+0.005f*Math.sin(2*Math.PI*5*t))*t);
float[] ch={146.83f,116.54f,110f,146.83f};float rt=ch[(step/8)%4];
float sw=0.5f+0.5f*(float)Math.sin(2*Math.PI*(sm%(sl*8))/(sl*8f)-Math.PI/2);
s+=0.075f*sw*(float)(Math.sin(2*Math.PI*rt*t)+Math.sin(2*Math.PI*rt*1.5*t)+Math.sin(2*Math.PI*rt*2*t));
int is=(int)(sm%sl);
if(step%8==0&&is<2200)s+=0.16f*(float)Math.exp(-is/650f)*(float)Math.sin(2*Math.PI*68*is/sr);
wind+=0.002f*((rnd.nextFloat()*2-1)-wind);s+=wind*(0.04f+gu*0.14f);
if(oa>0)s+=oa*0.03f*(rnd.nextFloat()*2-1)*(0.6f+0.4f*(float)Math.sin(2*Math.PI*0.4*t));
if(he>0)s+=he*0.14f*(rnd.nextFloat()*2-1)*((sm/(sr/13))%2==0?1:0.25f);
float e=echo[ep];echo[ep]=s+e*0.25f;s+=e*0.22f;ep=(ep+1)%echo.length;
s*=1-he*0.45f;if(s>1)s=1;if(s<-1)s=-1;b[i]=(short)(s*20000);}
a.write(b,0,1024);}a.stop();a.release();}).start();}}
}}
