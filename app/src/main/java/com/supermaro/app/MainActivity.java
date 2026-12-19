package com.supermaro.app;
import android.app.*;
import android.content.pm.ActivityInfo;
import android.graphics.*;
import android.os.*;
import android.view.*;
import java.util.*;

public class MainActivity extends Activity {
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(new Game(this));
    }

    class Game extends View {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        ArrayList<float[]> plats = new ArrayList<>();
        ArrayList<float[]> coins = new ArrayList<>();
        ArrayList<float[]> foes = new ArrayList<>();
        boolean[] used;
        float px, py, vx, vy, cam;
        boolean ground, left, right, jumpHeld;
        int hearts, score, got, state, invuln;
        HashMap<Integer,Integer> touches = new HashMap<>();

        Game(android.content.Context c) { super(c); reset(); }

        void plat(float x,float y,float w,float h,float t){
            plats.add(new float[]{x,y,w,h,t});
        }
        void coinRow(float x,float y,int n){
            for(int i=0;i<n;i++) coins.add(new float[]{x+i*44,y,0});
        }
        void foe(float x,float min,float max){
            foes.add(new float[]{x,428,-1,min,max,1});
        }

        void reset(){
            plats.clear(); coins.clear(); foes.clear();
            px=80; py=400; vx=0; vy=0; cam=0;
            hearts=3; score=0; got=0; state=0; invuln=0;
            plat(0,460,900,90,0);
            plat(980,460,700,90,0);
            plat(1760,460,760,90,0);
            plat(2600,460,1100,90,0);
            plat(300,340,48,48,2); plat(348,340,48,48,1);
            plat(396,340,48,48,2); plat(444,340,48,48,1);
            plat(372,220,48,48,2);
            plat(620,380,70,80,3);
            plat(1050,350,150,28,1); plat(1280,270,150,28,1);
            plat(1500,350,48,48,2);
            plat(1900,370,70,90,3); plat(2150,330,180,28,1);
            plat(2450,250,150,28,1);
            plat(2850,340,48,48,2); plat(2898,340,48,48,1);
            plat(2946,340,48,48,2);
            for(int i=0;i<6;i++) plat(3150+i*48,460-(i+1)*48,48,(i+1)*48,4);
            coinRow(300,290,4); coinRow(1050,300,3);
            coinRow(1280,220,3); coinRow(2150,280,4);
            coinRow(2450,200,3); coinRow(2850,290,3);
            foe(700,520,850); foe(1200,1000,1600);
            foe(2050,1780,2480); foe(3000,2650,3100);
            used = new boolean[plats.size()];
        }
              boolean hit(float[] r){
            return px < r[0]+r[2] && px+36 > r[0] &&
                   py < r[1]+r[3] && py+44 > r[1];
        }

        void update(){
            if(state != 0) return;
            vx = left ? -4.6f : right ? 4.6f : 0;
            if(jumpHeld && ground){ vy = -15.5f; ground = false; }
            vy = Math.min(vy + 0.75f, 16);
            px = Math.max(0, px + vx);
            for(float[] r : plats) if(hit(r)){
                if(vx > 0) px = r[0] - 36;
                else if(vx < 0) px = r[0] + r[2];
            }
            py += vy; ground = false;
            for(int i=0;i<plats.size();i++){
                float[] r = plats.get(i);
                if(hit(r)){
                    if(vy > 0){ py = r[1] - 44; vy = 0; ground = true; }
                    else if(vy < 0){
                        py = r[1] + r[3]; vy = 0;
                        if(r[4]==2 && !used[i]){
                            used[i]=true; got++; score += 100;
                        }
                    }
                }
            }
            for(float[] c : coins){
                if(c[2]==0 && Math.abs(px+18-c[0])<34 &&
                   Math.abs(py+22-c[1])<40){
                    c[2]=1; got++; score += 100;
                }
            }
            if(invuln > 0) invuln--;
            for(float[] f : foes){
                if(f[5]==0) continue;
                f[0] += f[2] * 1.2f;
                if(f[0] < f[3] || f[0] > f[4]) f[2] = -f[2];
                if(px < f[0]+36 && px+36 > f[0] &&
                   py < f[1]+32 && py+44 > f[1]){
                    if(vy > 2 && py+44-f[1] < 26){
                        f[5]=0; vy=-10; score += 200;
                    } else if(invuln==0){
                        hearts--; invuln=90; px -= 50;
                        if(hearts <= 0) state = 2;
                    }
                }
            }
            if(py > 620){
                hearts--;
                if(hearts <= 0) state = 2;
                else {
                    px = px<900 ? 80 : px<1680 ? 1000 :
                         px<2520 ? 1780 : 2620;
                    py = 300; vy = 0;
                }
            }
            if(px > 3480){ state = 1; score += hearts * 500; }
            float s = getHeight() / 540f;
            float viewW = getWidth() / s;
            cam = Math.max(0, Math.min(px - viewW*0.38f, 3700-viewW));
        }

        public boolean onTouchEvent(MotionEvent e){
            int a = e.getActionMasked();
            if(state != 0){
                if(a == MotionEvent.ACTION_UP) reset();
                return true;
            }
            int skip = (a==MotionEvent.ACTION_UP ||
                        a==MotionEvent.ACTION_POINTER_UP)
                       ? e.getPointerId(e.getActionIndex()) : -1;
            left = right = jumpHeld = false;
            if(a != MotionEvent.ACTION_CANCEL){
                for(int i=0;i<e.getPointerCount();i++){
                    if(e.getPointerId(i) == skip) continue;
                    float x=e.getX(i), y=e.getY(i);
                    if(y > getHeight()*0.5f){
                        if(x < getWidth()*0.15f) left = true;
                        else if(x < getWidth()*0.30f) right = true;
                        else if(x > getWidth()*0.80f) jumpHeld = true;
                    }
                }
            }
            return true;
        }
              protected void onDraw(Canvas cv){
            update();
            float s = getHeight() / 540f;
            p.setColor(Color.rgb(92,148,252));
            cv.drawRect(0,0,getWidth(),getHeight(),p);
            cv.save(); cv.scale(s,s); cv.translate(-cam,0);
            p.setColor(Color.WHITE);
            for(int i=0;i<8;i++){
                float x=i*520+120;
                cv.drawCircle(x,90,34,p); cv.drawCircle(x+42,90,26,p);
                cv.drawCircle(x-42,96,24,p);
            }
            p.setColor(Color.rgb(46,160,67));
            for(int i=0;i<6;i++)
                cv.drawCircle(i*700+200,500,190,p);
            for(int i=0;i<plats.size();i++){
                float[] r=plats.get(i); int t=(int)r[4];
                if(t==0){
                    p.setColor(Color.rgb(160,96,48));
                    cv.drawRect(r[0],r[1],r[0]+r[2],r[1]+r[3],p);
                    p.setColor(Color.rgb(46,160,67));
                    cv.drawRect(r[0],r[1],r[0]+r[2],r[1]+18,p);
                } else if(t==3){
                    p.setColor(Color.rgb(34,150,60));
                    cv.drawRect(r[0]+6,r[1]+18,r[0]+r[2]-6,r[1]+r[3],p);
                    cv.drawRect(r[0],r[1],r[0]+r[2],r[1]+24,p);
                } else {
                    p.setColor(t==2 && !used[i] ? Color.rgb(245,160,30)
                               : t==1 ? Color.rgb(190,80,40)
                               : Color.rgb(210,170,110));
                    cv.drawRect(r[0],r[1],r[0]+r[2],r[1]+r[3],p);
                    p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(3);
                    p.setColor(Color.rgb(90,50,25));
                    cv.drawRect(r[0],r[1],r[0]+r[2],r[1]+r[3],p);
                    p.setStyle(Paint.Style.FILL);
                    if(t==2 && !used[i]){
                        p.setColor(Color.WHITE); p.setTextSize(34);
                        p.setTextAlign(Paint.Align.CENTER);
                        cv.drawText("?",r[0]+24,r[1]+36,p);
                    }
                }
            }
            for(float[] c:coins) if(c[2]==0){
                p.setColor(Color.rgb(255,205,0));
                cv.drawCircle(c[0],c[1],14,p);
                p.setColor(Color.rgb(255,235,120));
                cv.drawCircle(c[0],c[1],8,p);
            }
            for(float[] f:foes) if(f[5]==1){
                p.setColor(Color.rgb(150,85,40));
                cv.drawCircle(f[0]+18,f[1]+16,18,p);
                p.setColor(Color.rgb(90,50,25));
                cv.drawRect(f[0],f[1]+26,f[0]+36,f[1]+32,p);
                p.setColor(Color.WHITE);
                cv.drawCircle(f[0]+11,f[1]+13,5,p);
                cv.drawCircle(f[0]+25,f[1]+13,5,p);
                p.setColor(Color.BLACK);
                cv.drawCircle(f[0]+11,f[1]+14,2,p);
                cv.drawCircle(f[0]+25,f[1]+14,2,p);
            }
            p.setColor(Color.rgb(70,70,70));
            cv.drawRect(3518,180,3524,460,p);
            p.setColor(Color.rgb(46,160,67));
            Path flag=new Path();
            flag.moveTo(3518,185); flag.lineTo(3468,205);
            flag.lineTo(3518,225); flag.close();
            cv.drawPath(flag,p);
            if(invuln%10 < 6){
                p.setColor(Color.rgb(220,40,40));
                cv.drawRect(px+4,py,px+32,py+12,p);
                cv.drawRect(px+22,py+10,px+38,py+15,p);
                p.setColor(Color.rgb(255,205,160));
                cv.drawRect(px+7,py+12,px+30,py+26,p);
                p.setColor(Color.rgb(40,80,220));
                cv.drawRect(px+6,py+26,px+31,py+40,p);
                p.setColor(Color.rgb(220,40,40));
                cv.drawRect(px+2,py+26,px+9,py+36,p);
                cv.drawRect(px+28,py+26,px+35,py+36,p);
                p.setColor(Color.rgb(100,55,25));
                cv.drawRect(px+3,py+40,px+16,py+44,p);
                cv.drawRect(px+21,py+40,px+34,py+44,p);
            }
            cv.restore();
            p.setColor(Color.WHITE); p.setTextSize(26*s);
            p.setTextAlign(Paint.Align.LEFT);
            cv.drawText("♥ x"+hearts+"   ● x"+got+
                        "   Score "+score,24*s,42*s,p);
            p.setColor(Color.argb(90,0,0,0));
            float by=getHeight()-85*s;
            cv.drawCircle(85*s,by,62*s,p);
            cv.drawCircle(235*s,by,62*s,p);
            cv.drawCircle(getWidth()-95*s,by,70*s,p);
            p.setColor(Color.WHITE); p.setTextSize(44*s);
            p.setTextAlign(Paint.Align.CENTER);
            cv.drawText("◀",85*s,by+16*s,p);
            cv.drawText("▶",235*s,by+16*s,p);
            cv.drawText("▲",getWidth()-95*s,by+16*s,p);
            if(state!=0){
                p.setColor(Color.argb(160,0,0,0));
                cv.drawRect(0,0,getWidth(),getHeight(),p);
                p.setColor(Color.WHITE); p.setTextSize(54*s);
                cv.drawText(state==1?"فزت!":"انتهت اللعبة",
                            getWidth()/2f,getHeight()/2f,p);
                p.setTextSize(28*s);
                cv.drawText("Score "+score+"  -  اضغط للعب مجددًا",
                            getWidth()/2f,getHeight()/2f+55*s,p);
            }
            postInvalidateDelayed(16);
        }
    }
}
