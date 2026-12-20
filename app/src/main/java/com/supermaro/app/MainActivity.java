package com.supermaro.app;
import android.app.Activity;import android.content.Context;
import android.graphics.*;import android.os.Bundle;
import android.view.*;import java.util.ArrayList;
public class MainActivity extends Activity{
protected void onCreate(Bundle b){super.onCreate(b);setContentView(new G(this));}
static class G extends View{
Paint p=new Paint(1);Canvas g;float vs,ox,oy,px=80,py=396,vy,cam,pour,camP;
int state,hp=3,col,inv,msgT;long tk;boolean gr=true,faceR=true,L,R,J,jq;
String msg="";boolean[]got=new boolean[12];
float[][]pl={{420,370,150},{700,310,140},{980,360,160},{1300,300,150},{1580,360,140},{1860,310,160},{2160,360,150},{2440,300,140},{2720,360,160}};
float[][]dr={{480,320},{760,260},{1040,310},{1360,250},{1640,310},{1920,260},{2220,310},{2500,250},{2780,310},{1150,410},{2050,410},{2950,410}};
float[][]sc={{600,1,540,900},{1200,-1,1080,1500},{1750,1,1650,2050},{2350,-1,2250,2650},{2900,1,2820,3050}};
ArrayList<float[]>pt=new ArrayList<>();
G(Context c){super(c);postDelayed(new Runnable(){public void run(){upd();invalidate();postDelayed(this,16);}},16);}
void reset(){px=80;py=396;vy=0;cam=0;hp=3;col=0;inv=0;pour=0;camP=0;msg="";for(int i=0;i<12;i++)got[i]=false;pt.clear();}
void upd(){tk++;if(msgT>0)msgT--;if(inv>0)inv--;
for(int i=pt.size()-1;i>=0;i--){float[]a=pt.get(i);a[0]+=a[2];a[1]+=a[3];a[3]+=.25f;if(--a[4]<=0)pt.remove(i);}
if(state==2){pour+=.008f;float t=Math.min(1,Math.max(0,(pour-.35f)/.5f));camP=t*t*(3-2*t);
if(pour>.15f&&pour<.8f)pt.add(new float[]{px+46,py+34,2.5f,-1,26});return;}
if(state!=1)return;
if(L){px-=4.2f;faceR=false;}if(R){px+=4.2f;faceR=true;}
if((L||R)&&gr&&tk%6==0)pt.add(new float[]{px+15,py+62,faceR?-1:1,-.6f,18});
px=Math.max(20,Math.min(3120,px));
if((J||jq)&&gr){vy=-16;gr=false;jq=false;}
vy+=.7f;py+=vy;gr=false;
if(py>=396){py=396;vy=0;gr=true;}
for(float[]a:pl)if(vy>=0&&px+26>a[0]&&px+4<a[0]+a[2]&&py+64>=a[1]&&py+64<=a[1]+26){py=a[1]-64;vy=0;gr=true;}
cam=Math.max(0,Math.min(2640,px-300));
for(int i=0;i<12;i++)if(!got[i]&&Math.abs(px+15-dr[i][0])<42&&Math.abs(py+30-dr[i][1])<52){
got[i]=true;col++;msg="Drop! "+col+" of 12";msgT=90;
for(int k=0;k<12;k++)pt.add(new float[]{dr[i][0],dr[i][1],(float)(Math.random()*6-3),(float)(Math.random()*-4),30});}
for(float[]e:sc){e[0]+=e[1]*1.6f;if(e[0]<e[2]||e[0]>e[3])e[1]=-e[1];
if(inv==0&&Math.abs(px+15-(e[0]+30))<44&&py+64>428){hp--;inv=90;vy=-9;px+=(px<e[0]?-46:46);
msg="A scorpion stung you!";msgT=100;if(hp<=0)state=3;}}
if(px>3060){if(col>=6){state=2;px=3060;faceR=true;}
else{px=3060;msg="Collect at least 6 drops";msgT=60;}}}
protected void onDraw(Canvas cv){g=cv;
vs=Math.min(getWidth()/960f,getHeight()/540f);
ox=(getWidth()-960*vs)/2;oy=(getHeight()-540*vs)/2;
p.setStyle(Paint.Style.FILL);p.setColor(Color.rgb(20,16,34));
g.drawRect(0,0,getWidth(),getHeight(),p);
g.save();g.translate(ox,oy);g.scale(vs,vs);
bg();g.save();g.translate(-cam,0);world();g.restore();hud();g.restore();}
void bg(){p.setShader(new LinearGradient(0,0,0,470,new int[]{Color.rgb(58,48,110),Color.rgb(196,96,84),Color.rgb(250,178,96)},null,Shader.TileMode.CLAMP));
g.drawRect(0,0,960,470,p);p.setShader(null);
p.setColor(Color.argb(70,255,220,150));g.drawCircle(760,150,86,p);
p.setColor(Color.rgb(255,226,160));g.drawCircle(760,150,48,p);
dune(cam*.15f,392,Color.rgb(214,140,92));dune(cam*.35f+300,428,Color.rgb(196,118,72));}
void dune(float o,float y,int c){p.setColor(c);Path a=new Path();a.moveTo(0,540);
for(int x=0;x<=960;x+=60)a.lineTo(x,y+(float)Math.sin((x+o)*.008f)*34);
a.lineTo(960,540);a.close();g.drawPath(a,p);}
void shadow(float x,float y,float w){p.setColor(Color.argb(70,0,0,0));g.drawOval(x-w,y,x+w,y+12,p);}
void world(){p.setColor(Color.rgb(232,178,108));g.drawRect(0,460,3600,540,p);
p.setColor(Color.rgb(244,200,132));g.drawRect(0,460,3600,12,p);
p.setColor(Color.rgb(206,150,88));
for(int x=30;x<3600;x+=90){g.drawOval(x,492+(x%3)*12,x+34,500+(x%3)*12,p);g.drawCircle(x+55,516,4,p);}
for(float[]a:pl){shadow(a[0]+a[2]/2,462,a[2]/2);
p.setColor(Color.rgb(150,96,58));g.drawRoundRect(a[0],a[1],a[0]+a[2],a[1]+20,9,9,p);
p.setColor(Color.rgb(196,140,84));g.drawRoundRect(a[0],a[1],a[0]+a[2],a[1]+9,9,9,p);}
oasis();
for(int i=0;i<12;i++)if(!got[i]){float bob=(float)Math.sin(tk*.08f+i)*7;
p.setColor(Color.argb(66,120,210,255));g.drawCircle(dr[i][0],dr[i][1]+bob,20+(float)Math.sin(tk*.15f+i)*6,p);
p.setColor(Color.rgb(90,190,255));Path d=new Path();d.moveTo(dr[i][0],dr[i][1]+bob-20);
d.quadTo(dr[i][0]+15,dr[i][1]+bob+6,dr[i][0],dr[i][1]+bob+16);
d.quadTo(dr[i][0]-15,dr[i][1]+bob+6,dr[i][0],dr[i][1]+bob-20);g.drawPath(d,p);
p.setColor(Color.argb(210,255,255,255));g.drawCircle(dr[i][0]-5,dr[i][1]+bob+3,4,p);}
for(float[]e:sc){shadow(e[0]+30,460,42);scorpion(e);}
shadow(px+15,460,30);if(inv%10<6)hero();
for(float[]a:pt){p.setColor(Color.argb(200,150,220,255));g.drawCircle(a[0],a[1],4,p);}
if(state==2){float o=(1-camP)*520;camel(3310+o,392,camP>=1);camel(3450+o,398,camP>=1);}}
void oasis(){palm(3140);palm(3520);
p.setColor(Color.rgb(190,132,76));g.drawOval(3160,452,3560,528,p);
float f=state==2?Math.min(1,pour/.7f):0,w=(120+300*f)*col/12f;
if(w>4){p.setColor(Color.rgb(46,160,220));g.drawOval(3360-w/2,466,3360+w/2,516,p);
p.setColor(Color.argb(150,200,240,255));
for(int i=0;i<4;i++)g.drawOval(3360-w/3+i*36,478+(i%2)*14,3360-w/3+i*36+52,486+(i%2)*14,p);}}
void palm(float x){p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
p.setColor(Color.rgb(120,80,45));p.setStrokeWidth(13);
Path t=new Path();t.moveTo(x,466);t.quadTo(x+8,400,x+26,348);g.drawPath(t,p);
p.setColor(Color.rgb(46,140,80));p.setStrokeWidth(8);
for(int i=0;i<6;i++){float a=-2.7f+i*.55f;Path f=new Path();f.moveTo(x+26,348);
f.quadTo(x+26+(float)Math.cos(a)*55,348+(float)Math.sin(a)*42-16,x+26+(float)Math.cos(a)*92,348+(float)Math.sin(a)*42+26);g.drawPath(f,p);}
p.setStyle(Paint.Style.FILL);}
void hero(){float sw=(L||R)&&gr?(float)Math.sin(tk*.45f)*13:0,dir=faceR?1:-1;
g.save();g.translate(px+15,py);
p.setColor(Color.rgb(170,40,50));Path c=new Path();c.moveTo(-dir*4,16);
c.quadTo(-dir*30,34+sw*.4f,-dir*24,58);c.lineTo(-dir*2,54);c.close();g.drawPath(c,p);
p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
p.setColor(Color.rgb(70,50,90));p.setStrokeWidth(10);
if(gr){g.drawLine(-4,42,-6+sw,62,p);g.drawLine(6,42,8-sw,62,p);}
else{g.drawLine(-4,42,-12,56,p);g.drawLine(6,42,16,52,p);}
p.setColor(Color.rgb(240,200,150));p.setStrokeWidth(9);
g.drawLine(dir*8,24,dir*24,34-sw*.5f,p);
p.setStyle(Paint.Style.FILL);p.setColor(Color.rgb(245,240,225));
g.drawRoundRect(-13,14,15,46,8,8,p);
p.setColor(Color.rgb(200,60,50));g.drawRect(-13,36,15,44,p);
p.setColor(Color.rgb(240,200,150));g.drawCircle(dir*3,4,13,p);
p.setColor(Color.WHITE);g.drawArc(-12,-12,16,8,180,180,true,p);
g.drawRect(-12,-4,28,5,p);
p.setColor(Color.BLACK);g.drawCircle(dir*9,4,2.5f,p);
p.setColor(Color.rgb(150,90,40));g.drawRoundRect(-dir*24-8,22,-dir*24+8,44,6,6,p);
g.restore();}
void scorpion(float[]e){g.save();g.translate(e[0]+30,446);g.scale(e[1],1);
p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
p.setColor(Color.rgb(90,40,30));p.setStrokeWidth(6);
for(int i=0;i<3;i++){float s=(float)Math.sin(tk*.5f+i)*5;
g.drawLine(-14+i*14,6,-22+i*14+s,16,p);g.drawLine(-14+i*14,6,-6+i*14-s,16,p);}
p.setStrokeWidth(9);Path t=new Path();t.moveTo(-30,-4);
t.quadTo(-52,-26,-34,-40);g.drawPath(t,p);
p.setStyle(Paint.Style.FILL);p.setColor(Color.rgb(160,60,40));
g.drawOval(-36,-16,34,12,p);g.drawCircle(-34,-42,9,p);
p.setColor(Color.rgb(120,40,30));g.drawOval(24,-10,52,8,p);
g.drawOval(30,2,54,16,p);
p.setColor(Color.BLACK);g.drawCircle(28,-6,3,p);g.restore();}
void camel(float x,float y,boolean drink){
float sw=drink?0:(float)Math.sin(tk*.35f)*10;
float bob=drink?0:Math.abs((float)Math.sin(tk*.35f))*4;
g.save();g.translate(x,y-bob);shadow(0,58+bob,58);
p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
p.setColor(Color.rgb(150,105,60));p.setStrokeWidth(10);
g.drawLine(-36,16,-38+sw,58,p);g.drawLine(-20,18,-18-sw,58,p);
g.drawLine(30,16,32-sw,58,p);g.drawLine(44,14,42+sw,58,p);
p.setStrokeWidth(7);g.drawLine(56,-8,66,24,p);
p.setStyle(Paint.Style.FILL);p.setColor(Color.rgb(196,144,84));
g.drawOval(-58,-24,58,24,p);g.drawOval(-24,-46,24,-12,p);
p.setColor(Color.rgb(170,40,50));g.drawRect(-22,-34,22,-14,p);
p.setColor(Color.rgb(240,200,90));g.drawRect(-22,-20,22,-14,p);
p.setStyle(Paint.Style.STROKE);p.setColor(Color.rgb(196,144,84));p.setStrokeWidth(17);
float hy=drink?34:-38;Path n=new Path();n.moveTo(-46,-12);
n.quadTo(-72,-6,-78,hy);g.drawPath(n,p);
p.setStyle(Paint.Style.FILL);g.drawOval(-96,hy-9,-66,hy+9,p);
p.setColor(Color.rgb(120,80,45));g.drawCircle(-80,hy-12,6,p);
p.setColor(Color.BLACK);g.drawCircle(-84,hy-2,3,p);g.restore();}
void txt(String s,float x,float y,float sz,int c){p.setColor(c);p.setTextSize(sz);
p.setTextAlign(Paint.Align.CENTER);p.setFakeBoldText(true);g.drawText(s,x,y,p);}
void hud(){if(state==0){txt("THE OASIS KEEPER",480,190,54,Color.WHITE);
txt("Collect the drops and fill the oasis",480,240,27,Color.rgb(255,236,200));
txt("Tap to Start",480,330,34,Color.WHITE);return;}
txt("Drops "+col+"/12",120,44,28,Color.WHITE);
for(int i=0;i<hp;i++){p.setColor(Color.rgb(230,60,70));
g.drawCircle(852+i*36,36,13,p);g.drawCircle(842+i*36,28,9,p);g.drawCircle(862+i*36,28,9,p);}
if(msgT>0)txt(msg,480,92,30,Color.WHITE);
if(state==1){btn(70,470,"<");btn(180,470,">");btn(880,462,"JUMP");}
if(state==2&&pour>1.1f){txt("Life returned to the oasis!",480,150,42,Color.WHITE);
txt("The camels can drink again",480,196,27,Color.rgb(255,236,200));
txt("Tap to Play Again",480,262,30,Color.WHITE);}
if(state==3){txt("The journey ended",480,220,46,Color.WHITE);
txt("Tap to Play Again",480,290,30,Color.WHITE);}}
void btn(float x,float y,String s){p.setColor(Color.argb(90,20,20,40));
g.drawCircle(x,y,s.length()>1?52:46,p);
p.setStyle(Paint.Style.STROKE);p.setColor(Color.argb(180,255,255,255));p.setStrokeWidth(3);
g.drawCircle(x,y,s.length()>1?52:46,p);p.setStyle(Paint.Style.FILL);
txt(s,x,y+10,s.length()>1?22:36,Color.WHITE);}
public boolean onTouchEvent(MotionEvent e){int a=e.getActionMasked();
if(a==MotionEvent.ACTION_DOWN){
if(state==0){reset();state=1;return true;}
if(state==3||(state==2&&pour>1.1f)){reset();state=1;return true;}}
if(a==MotionEvent.ACTION_DOWN||a==MotionEvent.ACTION_POINTER_DOWN){
int i=e.getActionIndex();float x=(e.getX(i)-ox)/vs,y=(e.getY(i)-oy)/vs;
if(y>400&&x>800)jq=true;}
L=R=J=false;
if(a!=MotionEvent.ACTION_UP&&a!=MotionEvent.ACTION_CANCEL)
for(int i=0;i<e.getPointerCount();i++){
float x=(e.getX(i)-ox)/vs,y=(e.getY(i)-oy)/vs;
if(y>400){if(x<125)L=true;else if(x<235)R=true;else if(x>800)J=true;}}
return true;}
}}
