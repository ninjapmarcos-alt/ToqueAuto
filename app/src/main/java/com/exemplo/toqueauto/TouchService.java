package com.exemplo.toqueauto;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Color;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class TouchService extends AccessibilityService {
    static TouchService instance;
    WindowManager wm;
    View panel, target;
    WindowManager.LayoutParams pp, tp;
    Handler h = new Handler(Looper.getMainLooper());
    boolean running = false;
    int size = 120;

    Runnable loop = new Runnable() {
        public void run() {
            if (!running) return;
            tap(tp.x + size / 2f, tp.y + size / 2f);
            long iv = getSharedPreferences("c", 0).getLong("i", 500);
            h.postDelayed(this, Math.max(50, iv));
        }
    };

    @Override protected void onServiceConnected() {
        instance = this;
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
    }

    void tap(float x, float y) {
        Path p = new Path();
        p.moveTo(x, y);
        GestureDescription g = new GestureDescription.Builder()
            .addStroke(new GestureDescription.StrokeDescription(p, 0, 50)).build();
        dispatchGesture(g, null, null);
    }

    int type() { return WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY; }

    void showPanel() {
        if (panel != null || wm == null) return;
        int base = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
            | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
            | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS;

        // alvo (arraste até onde quer tocar)
        TextView t = new TextView(this);
        t.setText("+"); t.setTextSize(28); t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER);
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(Color.argb(150, 220, 30, 30));
        t.setBackground(d);
        target = t;
        tp = new WindowManager.LayoutParams(size, size, type(), base, PixelFormat.TRANSLUCENT);
        tp.gravity = Gravity.TOP | Gravity.START;
        tp.x = 400; tp.y = 800;
        t.setOnTouchListener(new View.OnTouchListener() {
            float dx, dy;
            public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    dx = e.getRawX() - tp.x; dy = e.getRawY() - tp.y;
                } else if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    tp.x = (int) (e.getRawX() - dx); tp.y = (int) (e.getRawY() - dy);
                    wm.updateViewLayout(target, tp);
                }
                return true;
            }
        });
        wm.addView(target, tp);

        // painel com play/pausa e fechar
        LinearLayout l = new LinearLayout(this);
        l.setBackgroundColor(Color.argb(200, 30, 30, 30));
        final Button play = new Button(this); play.setText("▶");
        Button close = new Button(this); close.setText("✕");
        l.addView(play); l.addView(close);
        panel = l;
        pp = new WindowManager.LayoutParams(WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT, type(), base, PixelFormat.TRANSLUCENT);
        pp.gravity = Gravity.TOP | Gravity.START;
        pp.x = 20; pp.y = 200;
        wm.addView(panel, pp);

        play.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                running = !running;
                if (running) {
                    tp.flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
                    play.setText("⏸");
                    h.post(loop);
                } else {
                    tp.flags &= ~WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
                    play.setText("▶");
                }
                wm.updateViewLayout(target, tp);
            }
        });
        close.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { hidePanel(); }
        });
    }

    void hidePanel() {
        running = false;
        h.removeCallbacks(loop);
        try { if (panel != null) wm.removeView(panel); } catch (Exception ignored) {}
        try { if (target != null) wm.removeView(target); } catch (Exception ignored) {}
        panel = null; target = null;
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent e) {}
    @Override public void onInterrupt() {}
    @Override public boolean onUnbind(android.content.Intent i) {
        hidePanel(); instance = null; return super.onUnbind(i);
    }
}
