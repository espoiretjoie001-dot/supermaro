package com.supermaro.app;
import android.app.Activity;
import android.content.Context;
import android.graphics.*;
import android.media.*;
import android.os.*;
import android.view.*;
import java.util.*;

public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(new Game(this));
    }

    static class Game extends View {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Handler handler = new Handler(Looper.getMainLooper());
        ArrayList<float[]> plats = new ArrayList<>(), drops = new ArrayList<>();
        ArrayList<float[]> foes = new ArrayList<>(), spikes = new ArrayList<>();
        ArrayList<float[]> springs = new ArrayList<>(), parts = new ArrayList<>();
        ArrayList<Object[]> texts = new ArrayList<>();
        boolean left, right, jumpHeld, prevJump;
        long heliStart;
int world = 0;
        int state = 0, mode = 0, tick = 0, lives = 3, got = 0, score = 0;
        int inv = 0, shake = 0, timeLeft = 0, note = 0, jumps = 0, groundIdx = -1;
        float px = 80, py = 400, vx, vy, cam, face = 1, goalX = 3250;
        float scale = 1, ox, oy;
        String msg = "", endTitle = "";
        int[] melody = {523,587,659,784,659,587,523,587,440,523,587,659,587,523,440,392};
        int[] bass = {131,196,175,196,147,196,131,196};
        String[] modes = {"المغامرة", "سباق الوقت", "لا نهاية", "التحدي"};
        String[] descs = {"اعبر الواحة واجمع القطرات", "اصِل قبل انتهاء الوقت",
                "مسافة أطول وسرعة أكبر", "قلب واحد واجمع كل القطرات"};

        Game(Context c) { super(c); setFocusable(true); }

        void musicLoop() {
            handler.postDelayed(() -> {
                if (state != 2) {
                    tone(melody[note % 16], 180, .09f);
                    if (note % 2 == 0) tone(bass[(note / 2) % 8], 330, .07f);
                    note++;
                }
                musicLoop();
            }, 235);
        }

        void tone(int freq, int ms, float vol) {
            new Thread(() -> {
                try {
                    int rate = 44100, n = rate * ms / 1000;
                    short[] buf = new short[n];
                    for (int i = 0; i < n; i++) {
                        double env = 1.0 - (double) i / n;
                        buf[i] = (short) (Math.sin(2 * Math.PI * freq * i / rate)
                                * 32767 * vol * env);
                    }
                    AudioTrack at = new AudioTrack(AudioManager.STREAM_MUSIC, rate,
                            AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT,
                            n * 2, AudioTrack.MODE_STATIC);
                    at.write(buf, 0, n); at.play();
                    Thread.sleep(ms + 40); at.release();
                } catch (Exception ignored) {}
            }).start();
        }

        void sfx(String s) {
            if (s.equals("jump")) { tone(420,90,.16f); handler.postDelayed(() -> tone(760,110,.14f),55); }
            if (s.equals("drop")) { tone(980,80,.16f); handler.postDelayed(() -> tone(1470,130,.14f),60); }
            if (s.equals("stomp")) tone(170,170,.24f);
            if (s.equals("hurt")) tone(210,280,.22f);
            if (s.equals("spring")) { tone(300,80,.16f); handler.postDelayed(() -> tone(920,170,.16f),60); }
            if (s.equals("win")) {
                int[] f = {523,659,784,1047,1319};
                for (int i = 0; i < f.length; i++) {
                    int fr = f[i];
                    handler.postDelayed(() -> tone(fr,280,.18f), i * 140L);
                }
            }
        }

        void plat(float x,float y,float w,float h,int t){ plats.add(new float[]{x,y,w,h,t}); }
        void dropRow(float x,float y,int n){ for(int i=0;i<n;i++) drops.add(new float[]{x+i*44,y,0}); }
        void foe(float x,float a,float b){ foes.add(new float[]{x,436,1,a,b,1}); }

        void start(int m) {
            mode = m; state = 1; tick = 0; got = 0; score = 0; inv = 0;
            lives = m == 3 ? 1 : 3;
            timeLeft = m == 1 ? 90 * 60 : 0;
            px = 80; py = 400; vx = vy = cam = 0; face = 1; msg = "";
            plats.clear(); drops.clear(); foes.clear(); spikes.clear();
            springs.clear(); parts.clear(); texts.clear();

            if (m == 2) {
                goalX = 999999;
                for (int i = 0; i < 60; i++) {
                    float x = i * 820;
                    plat(x - 50, 470, 680, 80, 0);
                    plat(x + 250, 375, 150, 22, 1);
                    plat(x + 470, 295, 140, 22, 3);
                    dropRow(x + 270, 325, 3);
                    dropRow(x + 90, 420, 3);
                    if (i > 0) foe(x + 180, x + 60, x + 520);
                    if (i % 3 == 2) spikes.add(new float[]{x + 430, 442, 70});
                    springs.add(new float[]{x + 655, 448});
                }
            } else {
                goalX = 3250;
                plat(-100,470,920,80,0); plat(900,470,700,80,0);
                plat(1680,470,650,80,0); plat(2410,470,1050,80,0);
                plat(330,375,160,22,1); plat(560,295,150,22,2);
                plat(800,360,130,22,3); plat(1080,370,170,22,1);
                plat(1360,285,150,22,2); plat(1580,365,130,22,3);
                plat(1850,370,170,22,1); plat(2110,290,150,22,2);
                plat(2320,365,130,22,3); plat(2620,370,170,22,1);
                plat(2880,290,160,22,2);
                dropRow(350,325,3); dropRow(580,245,3); dropRow(1100,320,3);
                dropRow(1380,235,3); dropRow(1870,320,3); dropRow(2130,240,3);
                dropRow(2640,320,3); dropRow(2900,240,3); dropRow(120,420,4);
                foe(650,520,760); foe(1180,980,1480); foe(1950,1760,2220);
                foe(2700,2500,3050); foe(3050,2850,3180);
                spikes.add(new float[]{1240,442,80});
                spikes.add(new float[]{2020,442,80});
                spikes.add(new float[]{2780,442,80});
                springs.add(new float[]{770,448});
                springs.add(new float[]{1550,448});
                springs.add(new float[]{2280,448});
            }
        }

        float platX(float[] q) {
            return q[4] == 3 ? q[0] + (float)Math.sin(tick / 48.0 + q[0]) * 65 : q[0];
        }
        boolean hit(float x,float y,float w,float h,float[] q) {
            float qx = platX(q);
            return x < qx + q[2] && x + w > qx && y < q[1] + q[3] && y + h > q[1];
        }
        void burst(float x,float y,int color,int n) {
            for (int i = 0; i < n; i++)
                parts.add(new float[]{x,y,(float)(Math.random()*6-3),
                        (float)(Math.random()*-5-1),35,color});
        }
        void floatText(float x,float y,String s){ texts.add(new Object[]{x,y,s,55}); }

        void hurt(boolean fall) {
            if (inv > 0 && !fall) return;
            lives--; inv = 100; shake = 12; sfx("hurt");
            burst(px + 23, py + 25, Color.RED, 16);
            if (lives <= 0) { state = 2; endTitle = "انتهت المغامرة"; return; }
            if (fall) { px = Math.max(80, cam + 90); py = 280; vx = vy = 0; }
            else { vx = -face * 6; vy = -8; }
        }

        void update() {
            tick++;
            if (inv > 0) inv--;
            if (shake > 0) shake--;
            if (state == 3) {
    float t = (System.currentTimeMillis() - heliStart) / 1000f;
    if (t > 2.2f && t < 4.2f) py -= 3;
    if (t >= 5f) state = 2;
    return;
            }
            if (state != 1) return;

            if (mode == 1 && --timeLeft <= 0) {
                state = 2; endTitle = "انتهى الوقت"; return;
            }
            if (groundIdx >= 0 && groundIdx < plats.size()) {
                float[] q = plats.get(groundIdx);
                if (q[4] == 3)
                    px += (float)(Math.sin(tick/48.0+q[0]) - Math.sin((tick-1)/48.0+q[0])) * 65;
            }
            float speed = mode == 2 ? 5.6f + Math.min(2.5f, px / 9000f) : 5.4f;
            if (left) { vx = Math.max(vx - .7f, -speed); face = -1; }
            else if (right) { vx = Math.min(vx + .7f, speed); face = 1; }
            else vx *= .78f;
            if (mode == 2 && !left) vx = Math.max(vx, 3.2f);

            vy = Math.min(vy + .75f, 16);
            px += vx;
            for (float[] q : plats) if (hit(px,py,46,58,q)) {
                if (vx > 0) px = platX(q) - 46; else if (vx < 0) px = platX(q) + q[2];
                vx = 0;
            }
            py += vy; groundIdx = -1;
            for (int i = 0; i < plats.size(); i++) {
                float[] q = plats.get(i);
                if (hit(px,py,46,58,q)) {
                    if (vy > 0) { py = q[1] - 58; vy = 0; jumps = 0; groundIdx = i; }
                    else if (vy < 0) { py = q[1] + q[3]; vy = 1; }
                }
            }
            if (py > 620) hurt(true);

            for (float[] d : drops) if (d[2] == 0 &&
                    Math.abs(px + 23 - d[0]) < 38 && Math.abs(py + 29 - d[1]) < 48) {
                d[2] = 1; got++; score += 100; sfx("drop");
                burst(d[0], d[1], Color.CYAN, 12);
                floatText(d[0], d[1] - 20, "+100");
            }
            for (float[] s : springs)
                if (Math.abs(px + 23 - s[0]) < 38 && py + 58 > s[1] && py + 58 < s[1] + 35 && vy >= 0) {
                    vy = -19; jumps = 1; sfx("spring");
                    burst(s[0], s[1], Color.YELLOW, 10);
                }
            for (float[] s : spikes)
                if (px + 38 > s[0] && px + 8 < s[0] + s[2] && py + 58 > s[1] + 12) hurt(false);

            for (float[] f : foes) if (f[5] == 1) {
                f[0] += f[2] * (mode == 2 ? 1.7f : 1.25f);
                if (f[0] < f[3] || f[0] > f[4]) f[2] *= -1;
                if (px + 40 > f[0] && px + 6 < f[0] + 58 && py + 58 > f[1] && py < f[1] + 34) {
                    if (vy > 2 && py + 58 - f[1] < 30) {
                        f[5] = 0; vy = -11; score += 200; sfx("stomp");
                        burst(f[0] + 29, f[1] + 15, Color.rgb(160,80,30), 18);
                        floatText(f[0], f[1] - 15, "+200");
                    } else hurt(false);
                }
            }
            for (int i = parts.size() - 1; i >= 0; i--) {
                float[] a = parts.get(i);
                a[0] += a[2]; a[1] += a[3]; a[3] += .25f;
                if (--a[4] <= 0) parts.remove(i);
            }
            for (int i = texts.size() - 1; i >= 0; i--) {
                Object[] t = texts.get(i);
                t[1] = (Float)t[1] - 1; t[3] = (Integer)t[3] - 1;
                if ((Integer)t[3] <= 0) texts.remove(i);
            }
            float target = px - 350;
            cam += (target - cam) * .12f;
            if (cam < 0) cam = 0;
            if (mode != 2 && px > goalX) {
                if (mode == 3 && got < drops.size()) {
                    px = goalX - 10;
                    msg = "اجمع كل القطرات أولًا: " + got + "/" + drops.size();
                } else {
                    score += lives * 300; state = 3;
heliStart = System.currentTimeMillis();
endTitle = "أعدت الحياة إلى الواحة";
sfx("win");
getContext().getSharedPreferences("save", 0).edit()
    .putInt("unlocked", Math.max(world + 1,
        getContext().getSharedPreferences("save", 0).getInt("unlocked", 0)))
    .apply();
                }
            }
        }

        void doJump() {
            if (state != 1 || jumps >= 2) return;
            vy = jumps == 0 ? -15.5f : -13.5f;
            jumps++; sfx("jump");
            burst(px + 23, py + 58, Color.WHITE, jumps == 2 ? 14 : 6);
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            float x = (e.getX() - ox) / scale, y = (e.getY() - oy) / scale;
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
                if (state == 0) {
                    for (int i = 0; i < 4; i++)
                        if (x > 275 && x < 685 && y > 158 + i * 76 && y < 218 + i * 76) start(i);
                    return true;
                }
                if (state == 2) {
                    if (y > 330 && y < 390 && x > 300 && x < 660) start(mode);
                    if (y > 405 && y < 465 && x > 300 && x < 660) state = 0;
                    return true;
                }
            }
            left = right = jumpHeld = false;
            if (state == 1) {
                for (int i = 0; i < e.getPointerCount(); i++) {
                    if ((e.getActionMasked() == MotionEvent.ACTION_UP ||
                         e.getActionMasked() == MotionEvent.ACTION_POINTER_UP) &&
                         i == e.getActionIndex()) continue;
                    float tx = (e.getX(i) - ox) / scale, ty = (e.getY(i) - oy) / scale;
                    if (ty > 390 && tx < 130) left = true;
                    if (ty > 390 && tx >= 130 && tx < 270) right = true;
                    if (ty > 380 && tx > 790) jumpHeld = true;
                }
                if (jumpHeld && !prevJump) doJump();
                prevJump = jumpHeld;
            }
            return true;
        }

        void text(String s,float x,float y,float size,int color,Paint.Align a) {
            p.setColor(color); p.setTextSize(size); p.setTextAlign(a);
            p.setFakeBoldText(true); p.setStyle(Paint.Style.FILL);
            canvas.drawText(s,x,y,p);
        }
        Canvas canvas;

        void palm(float x,float y,float s,int color) {
            p.setColor(color); p.setStrokeWidth(9*s); p.setStyle(Paint.Style.STROKE);
            canvas.drawLine(x,y,x+18*s,y-105*s,p);
            p.setStrokeWidth(6*s);
            for (int i = -2; i <= 2; i++)
                canvas.drawLine(x+18*s,y-105*s,x+(18+i*42)*s,y-(128-Math.abs(i)*13)*s,p);
            p.setStyle(Paint.Style.FILL);
        }

        void drawBackground() {
            p.setShader(new LinearGradient(0,0,0,540,
                    Color.rgb(64,165,220), Color.rgb(255,214,150), Shader.TileMode.CLAMP));
            canvas.drawRect(0,0,960,540,p); p.setShader(null);
            p.setColor(Color.rgb(255,236,160));
            canvas.drawCircle(815 - cam*.03f % 200, 92, 46, p);
            p.setColor(Color.argb(90,255,255,255));
            for (int i = 0; i < 6; i++) {
                float x = (i*230 - cam*.12f) % 1150; if (x < -150) x += 1150;
                canvas.drawOval(x,55+(i%3)*34,x+130,92+(i%3)*34,p);
            }
            p.setColor(Color.rgb(222,184,120));
            Path dune = new Path(); dune.moveTo(0,470);
            for (int x = 0; x <= 960; x += 80)
                dune.lineTo(x, 390 + (float)Math.sin((x+cam*.35f)/130.0)*42);
            dune.lineTo(960,540); dune.lineTo(0,540); dune.close();
            canvas.drawPath(dune,p);
            for (int i = 0; i < 7; i++) {
                float x = (i*310 - cam*.55f) % 1250; if (x < -180) x += 1250;
                palm(x,478,.75f,Color.rgb(35,120,75));
            }
        }

        void drawWorld() {
            for (float[] q : plats) {
                float x = platX(q); if (x+q[2] < cam-80 || x > cam+1040) continue;
                int t = (int)q[4];
                p.setColor(t==0 ? Color.rgb(238,199,126) : t==2 ?
                        Color.rgb(130,125,135) : Color.rgb(150,95,50));
                canvas.drawRoundRect(x,q[1],x+q[2],q[1]+q[3],10,10,p);
                p.setColor(t==0 ? Color.rgb(255,226,155) : t==2 ?
                        Color.rgb(175,170,180) : Color.rgb(190,130,75));
                canvas.drawRoundRect(x,q[1],x+q[2],q[1]+14,8,8,p);
                p.setColor(Color.argb(70,90,55,25));
                for (float dx = 25; dx < q[2]; dx += 55)
                    canvas.drawCircle(x+dx,q[1]+32+((int)(dx+q[0])%23),4,p);
                if (t == 3) {
                    p.setStrokeWidth(3); p.setStyle(Paint.Style.STROKE);
                    canvas.drawLine(x+12,q[1],x+12,q[1]-55,p);
                    canvas.drawLine(x+q[2]-12,q[1],x+q[2]-12,q[1]-55,p);
                    p.setStyle(Paint.Style.FILL);
                }
            }
            for (float[] s : spikes) {
                p.setColor(Color.rgb(90,90,100));
                for (float x = s[0]; x < s[0]+s[2]; x += 18) {
                    Path tri = new Path();
                    tri.moveTo(x,s[1]+28); tri.lineTo(x+9,s[1]); tri.lineTo(x+18,s[1]+28);
                    tri.close(); canvas.drawPath(tri,p);
                }
            }
            for (float[] s : springs) {
                p.setColor(Color.RED);
                canvas.drawRoundRect(s[0]-28,s[1],s[0]+28,s[1]+16,8,8,p);
                p.setColor(Color.YELLOW);
                canvas.drawRoundRect(s[0]-20,s[1]+4,s[0]+20,s[1]+11,5,5,p);
            }
            for (float[] d : drops) if (d[2] == 0) {
                float bob = (float)Math.sin(tick/9.0 + d[0]) * 5;
                p.setColor(Color.rgb(35,170,255));
                Path drop = new Path();
                drop.moveTo(d[0],d[1]-20+bob);
                drop.quadTo(d[0]+17,d[1]+8+bob,d[0],d[1]+17+bob);
                drop.quadTo(d[0]-17,d[1]+8+bob,d[0],d[1]-20+bob);
                canvas.drawPath(drop,p);
                p.setColor(Color.WHITE);
                canvas.drawCircle(d[0]-5,d[1]+3+bob,4,p);
            }
            if (mode != 2) {
                palm(goalX+55,470,1.25f,Color.rgb(25,135,70));
                p.setColor(Color.rgb(35,170,255));
                canvas.drawOval(goalX-35,448,goalX+105,482,p);
                text("الواحة",goalX+35,300,30,Color.WHITE,Paint.Align.CENTER);
            }
            for (float[] f : foes) if (f[5] == 1) drawScorpion(f);
            for (float[] a : parts) {
                p.setColor((int)a[5]); canvas.drawCircle(a[0],a[1],5,p);
            }
            drawHero();
            for (Object[] t : texts)
                text((String)t[2],(Float)t[0],(Float)t[1],24,Color.WHITE,Paint.Align.CENTER);
        }

        void drawScorpion(float[] f) {
            float x = f[0], y = f[1], d = f[2];
            p.setColor(Color.rgb(125,62,28)); p.setStrokeWidth(5);
            p.setStyle(Paint.Style.STROKE);
            for (int i = 0; i < 3; i++) {
                float step = (float)Math.sin(tick/4.0+i*2)*7;
                canvas.drawLine(x+14+i*14,y+25,x+6+i*14+step,y+38,p);
                canvas.drawLine(x+14+i*14,y+25,x+24+i*14-step,y+38,p);
            }
            canvas.drawArc(x+(d>0?-24:34),y-28,x+(d>0?18:76),y+22,
                    d>0?90:-90,180,false,p);
            p.setStyle(Paint.Style.FILL);
            canvas.drawOval(x,y+8,x+58,y+34,p);
            canvas.drawCircle(x+(d>0?55:3),y+17,13,p);
            p.setColor(Color.BLACK);
            canvas.drawCircle(x+(d>0?59:1),y+13,3,p);
        }
        void drawHeli() {
            float t = (System.currentTimeMillis() - heliStart) / 1000f;
            float tx = px - cam + 24;
            float hx = t < 2 ? 1080 + (tx - 1080) * (t / 2) : tx;
            float hy = 95 + (float) Math.sin(t * 6) * 4;
            p.setStyle(Paint.Style.STROKE);
            if (t > 1.4f) {
                p.setColor(Color.rgb(50, 50, 50)); p.setStrokeWidth(3);
                canvas.drawLine(hx, hy + 24, tx, py + 8, p);
            }
            p.setColor(Color.rgb(46, 125, 50)); p.setStrokeWidth(10);
            canvas.drawLine(hx + 35, hy - 5, hx + 85, hy - 18, p);
            p.setStyle(Paint.Style.FILL);
            canvas.drawOval(hx - 42, hy - 22, hx + 42, hy + 24, p);
            p.setColor(Color.rgb(179, 229, 252));
            canvas.drawOval(hx - 38, hy - 16, hx - 5, hy + 12, p);
            p.setStyle(Paint.Style.STROKE);
            p.setColor(Color.rgb(34, 34, 34)); p.setStrokeWidth(4);
            float r = (System.currentTimeMillis() / 40) % 2 == 0 ? 58 : 30;
            canvas.drawLine(hx - r, hy - 30, hx + r, hy - 30, p);
            canvas.drawLine(hx, hy - 30, hx, hy - 20, p);
            canvas.drawLine(hx - 30, hy + 34, hx + 30, hy + 34, p);
            p.setStyle(Paint.Style.FILL);
        }

        void drawHero() {
            if (inv > 0 && tick % 8 < 4) return;
            float x = px, y = py;
            boolean moving = Math.abs(vx) > .6f && groundIdx >= 0;
            float swing = moving ? (float)Math.sin(tick/3.2) * 15 : 0;
            float air = groundIdx < 0 ? 10 : 0;
            p.setColor(Color.argb(70,0,0,0));
            canvas.drawOval(x+3,y+52,x+45,y+63,p);
            p.setStrokeWidth(11); p.setStrokeCap(Paint.Cap.ROUND);
            p.setStyle(Paint.Style.STROKE);
            p.setColor(Color.rgb(45,55,110));
            canvas.drawLine(x+18,y+38,x+14+swing,y+56-air,p);
            canvas.drawLine(x+30,y+38,x+34-swing,y+56,p);
            p.setColor(Color.rgb(0,145,150));
            canvas.drawLine(x+15,y+22,x+8-swing*.7f,y+39,p);
            canvas.drawLine(x+33,y+22,x+42+swing*.7f,y+38,p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(Color.rgb(0,165,165));
            canvas.drawRoundRect(x+10,y+16,x+38,y+45,10,10,p);
            p.setColor(Color.rgb(255,150,35));
            canvas.drawRect(x+10,y+34,x+38,y+41,p);
            p.setColor(Color.rgb(190,125,80));
            canvas.drawCircle(x+24,y+8,15,p);
            p.setColor(Color.WHITE);
            canvas.drawArc(x+8,y-12,x+41,y+12,180,180,true,p);
            canvas.drawRoundRect(x+8,y-4,x+41,y+4,5,5,p);
            p.setColor(Color.rgb(255,150,35));
            canvas.drawCircle(x+24,y-7,6,p);
            p.setColor(Color.BLACK);
            canvas.drawCircle(x+24+face*6,y+8,2.6f,p);
            p.setStrokeWidth(3); p.setStyle(Paint.Style.STROKE);
            canvas.drawArc(x+18+face*3,y+9,x+31+face*3,y+18,15,110,false,p);
            float lx = x + 24 + face*27, ly = y + 42 + (float)Math.sin(tick/6.0)*3;
            p.setColor(Color.rgb(90,60,25));
            canvas.drawLine(x+42+swing*.7f,y+38,lx,ly-12,p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(Color.argb(65,255,220,90));
            canvas.drawCircle(lx,ly,27,p);
            p.setColor(Color.rgb(255,190,45));
            canvas.drawRoundRect(lx-8,ly-12,lx+8,ly+13,5,5,p);
            p.setColor(Color.rgb(255,245,180));
            canvas.drawCircle(lx,ly,5,p);
        }

        void button(float x,float y,float w,float h,String s,String sub) {
            p.setColor(Color.argb(215,20,95,105));
            canvas.drawRoundRect(x,y,x+w,y+h,18,18,p);
            p.setColor(Color.rgb(255,190,60)); p.setStrokeWidth(3);
            p.setStyle(Paint.Style.STROKE);
            canvas.drawRoundRect(x,y,x+w,y+h,18,18,p);
            p.setStyle(Paint.Style.FILL);
            text(s,x+w/2,y+(sub.isEmpty()?42:34),29,Color.WHITE,Paint.Align.CENTER);
            if (!sub.isEmpty()) text(sub,x+w/2,y+56,17,Color.rgb(210,245,245),Paint.Align.CENTER);
        }

        @Override protected void onDraw(Canvas c) {
            canvas = c; update();
            scale = getWidth()/960f;
            ox = (getWidth() - 960*scale)/2; oy = (getHeight() - 540*scale)/2;
            c.drawColor(Color.BLACK);
            c.save(); c.translate(ox,oy); c.scale(scale,scale);
            drawBackground();

            if (state == 0) {
                palm(150,470,1.35f,Color.rgb(25,135,70));
                palm(810,470,1.15f,Color.rgb(25,135,70));
                text("حارس الواحة",480,92,58,Color.WHITE,Paint.Align.CENTER);
                text("اجمع القطرات، اقفز مرتين، وأعد الحياة إلى الماء",
                        480,132,22,Color.rgb(20,80,90),Paint.Align.CENTER);
                for (int i = 0; i < 4; i++)
                    button(275,158+i*76,410,60,modes[i],descs[i]);
            } else {
                c.save();
                float sh = shake > 0 ? (float)(Math.random()*shake-shake/2f) : 0;
                c.translate(-cam+sh,0); drawWorld(); c.restore();

                p.setColor(Color.argb(150,0,0,0));
                canvas.drawRoundRect(14,12,470,62,16,16,p);
                String hud = "❤ " + lives + "   💧 " + got + "/" + drops.size()
                        + "   ⭐ " + score;
                if (mode == 1) hud += "   ⏱ " + Math.max(0,timeLeft/60);
                if (mode == 2) hud = "❤ " + lives + "   المسافة " + (int)(px/50)
                        + "م   ⭐ " + score;
                text(hud,28,47,25,Color.WHITE,Paint.Align.LEFT);
                if (!msg.isEmpty())
                    text(msg,480,92,25,Color.rgb(160,30,30),Paint.Align.CENTER);
                if (state == 3) drawHeli();
                p.setColor(Color.argb(105,0,0,0));
                canvas.drawCircle(72,462,48,p); canvas.drawCircle(192,462,48,p);
                canvas.drawCircle(872,452,58,p);
                text("◀",72,477,42,Color.WHITE,Paint.Align.CENTER);
                text("▶",192,477,42,Color.WHITE,Paint.Align.CENTER);
                text("⬆",872,470,48,Color.WHITE,Paint.Align.CENTER);

                if (state == 2) {
                    p.setColor(Color.argb(175,0,0,0));
                    canvas.drawRect(0,0,960,540,p);
                    text(endTitle,480,190,50,Color.WHITE,Paint.Align.CENTER);
                    text("النقاط: " + score + "    القطرات: " + got,
                            480,250,30,Color.rgb(255,220,120),Paint.Align.CENTER);
                    button(300,330,360,60,"العب مجددًا","");
                    button(300,405,360,60,"القائمة الرئيسية","");
                }
            }
            c.restore();
            invalidate();
        }
    }
}
