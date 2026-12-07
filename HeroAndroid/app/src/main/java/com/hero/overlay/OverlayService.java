package com.hero.overlay;
import android.app.Service;
import android.content.Intent;
import android.graphics.*;
import android.os.*;
import android.view.*;
import java.util.Random;

public class OverlayService extends Service {
    WindowManager wm;
    HeroView view;
    String hero = "Kertenkele";

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.hasExtra("hero")) hero = intent.getStringExtra("hero");
        if (view != null) { view.setHero(hero); return START_STICKY; }
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        view = new HeroView(this, hero);
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
            240, 240,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        );
        p.gravity = Gravity.TOP | Gravity.LEFT;
        p.x = 200; p.y = 400;
        view.setParams(p, wm);
        wm.addView(view, p);
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (view != null && wm != null) wm.removeView(view);
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }

    static class HeroView extends View {
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        WindowManager.LayoutParams p;
        WindowManager wm;
        String hero;
        float vx = 5f, vy = 4f, faz = 0f;
        int sw = 1080, sh = 2200;
        Random rnd = new Random();
        Handler h = new Handler(Looper.getMainLooper());

        HeroView(Service ctx, String hero) {
            super(ctx);
            this.hero = hero;
            DisplayMetrics dm = ctx.getResources().getDisplayMetrics();
            sw = dm.widthPixels; sh = dm.heightPixels;
            h.post(loop);
        }

        void setHero(String hName) { this.hero = hName; invalidate(); }
        void setParams(WindowManager.LayoutParams params, WindowManager manager) { this.p = params; this.wm = manager; }

        Runnable loop = new Runnable() {
            @Override
            public void run() {
                if (p != null && wm != null) {
                    faz += 0.25f;
                    if (rnd.nextInt(60) == 0) { vx = (rnd.nextFloat() - 0.5f) * 14f; vy = (rnd.nextFloat() - 0.5f) * 14f; }
                    p.x += (int) vx; p.y += (int) vy;
                    if (p.x < 0 || p.x > sw - 220) vx = -vx;
                    if (p.y < 50 || p.y > sh - 260) vy = -vy;
                    try { wm.updateViewLayout(HeroView.this, p); } catch (Exception ignored) {}
                }
                invalidate();
                h.postDelayed(this, 25);
            }
        };

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                vx = (rnd.nextBoolean() ? 1 : -1) * 16f;
                vy = (rnd.nextBoolean() ? 1 : -1) * 16f;
                return true;
            }
            return super.onTouchEvent(e);
        }

        @Override
        protected void onDraw(Canvas c) {
            float cx = 120, cy = 120;
            float salinim = (float) Math.sin(faz) * 12f;
            paint.setColor(Color.parseColor("#4ea825"));
            if (hero.equals("Ahtapot")) paint.setColor(Color.parseColor("#9b5de5"));
            else if (hero.equals("Ninja")) paint.setColor(Color.parseColor("#222222"));
            else if (hero.equals("Tilki")) paint.setColor(Color.parseColor("#e85d25"));
            else if (hero.equals("Köpekbalığı")) paint.setColor(Color.parseColor("#607d8b"));
            else if (hero.equals("Süper Kahraman")) paint.setColor(Color.parseColor("#0077b6"));

            // Govde ve hareketli uzuvlar
            c.drawCircle(cx, cy, 42, paint);
            c.drawCircle(cx - 25, cy + salinim, 22, paint);
            c.drawCircle(cx + 25, cy - salinim, 22, paint);

            // Gozler
            paint.setColor(Color.WHITE);
            c.drawCircle(cx - 14, cy - 10, 10, paint);
            c.drawCircle(cx + 14, cy - 10, 10, paint);
            paint.setColor(Color.BLACK);
            c.drawCircle(cx - 14, cy - 10, 5, paint);
            c.drawCircle(cx + 14, cy - 10, 5, paint);

            // Isim etiketi
            paint.setColor(Color.WHITE);
            paint.setTextSize(26);
            paint.setTextAlign(Paint.Align.CENTER);
            c.drawText(hero, cx, cy - 55, paint);
        }
    }
}
