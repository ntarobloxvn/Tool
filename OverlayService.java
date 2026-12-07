package com.palofsc.bloxauto;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;

// Dịch vụ nền hiển thị thanh điều khiển nổi trên màn hình game
public class OverlayService extends Service {
    private WindowManager wm;
    private LinearLayout root;
    private boolean running = false;

    @Override public void onCreate() {
        super.onCreate();

        // Tạo notification channel cho foreground service
        String ch = "bloxauto";
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel c = new NotificationChannel(ch, "BloxAuto", NotificationManager.IMPORTANCE_LOW);
            getSystemService(NotificationManager.class).createNotificationChannel(c);
        }
        Notification n = new Notification.Builder(this, ch)
                .setContentTitle("BloxAuto đang chạy")
                .setSmallIcon(android.R.drawable.ic_menu_compass)
                .build();
        startForeground(1, n);

        // Tạo layout nút nổi
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        // Nút START: bật AutoService
        Button start = new Button(this);
        start.setText("START");
        start.setOnClickListener(v -> {
            running = true;
            Intent i = new Intent(this, AutoService.class);
            i.setAction(AutoService.ACTION_START);
            startService(i);
        });
        root.addView(start);

        // Nút STOP: tắt AutoService
        Button stop = new Button(this);
        stop.setText("STOP");
        stop.setOnClickListener(v -> {
            running = false;
            Intent i = new Intent(this, AutoService.class);
            i.setAction(AutoService.ACTION_STOP);
            startService(i);
        });
        root.addView(stop);

        // Tham số cửa sổ overlay
        int type = Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.x = 40; lp.y = 300;

        // Cho phép kéo thả thanh nút nổi
        root.setOnTouchListener(new View.OnTouchListener() {
            int ix, iy; float tx, ty;
            @Override public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        ix = lp.x; iy = lp.y; tx = e.getRawX(); ty = e.getRawY();
                        return false;
                    case MotionEvent.ACTION_MOVE:
                        lp.x = ix + (int)(e.getRawX() - tx);
                        lp.y = iy + (int)(e.getRawY() - ty);
                        wm.updateViewLayout(root, lp);
                        return false;
                }
                return false;
            }
        });

        wm.addView(root, lp);
    }

    @Override public int onStartCommand(Intent i, int f, int s) { return START_STICKY; }
    @Override public void onDestroy() {
        super.onDestroy();
        if (root != null && wm != null) wm.removeView(root);
    }
    @Override public IBinder onBind(Intent i) { return null; }
}
