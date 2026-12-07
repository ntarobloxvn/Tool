package com.palofsc.bloxauto;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.Intent;
import android.graphics.Path;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.util.List;

public class AutoService extends AccessibilityService {

    public static final String ACTION_START = "START_AUTO";
    public static final String ACTION_STOP  = "STOP_AUTO";

    private static final String ROBLOX_PKG = "com.roblox.client";
    private static final long HOLD_MS = 3200L;       // thời gian giữ captcha (ms)
    private static final long RETRY_MS = 1500L;      // chu kỳ quét lại (ms)
    private static final long REJOIN_DELAY = 4000L;  // chờ trước khi rejoin (ms)

    // Tọa độ mù cho captcha engine (chỉnh theo độ phân giải máy)
    private static final float CAPTCHA_X = 540f;
    private static final float CAPTCHA_Y = 1200f;

    private boolean running = false;
    private final Handler h = new Handler(Looper.getMainLooper());

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.getAction() != null) {
            if (ACTION_START.equals(intent.getAction())) {
                running = true;
                h.post(scanRunnable);
            } else if (ACTION_STOP.equals(intent.getAction())) {
                running = false;
                h.removeCallbacksAndMessages(null);
            }
        }
        return START_STICKY;
    }

    // Vòng lặp quét: tìm captcha, phát hiện kick
    private final Runnable scanRunnable = new Runnable() {
        @Override public void run() {
            if (!running) return;
            AccessibilityNodeInfo root = getRootInActiveWindow();
            boolean captchaHandled = false;

            if (root != null) {
                // Ưu tiên tìm node captcha "Hold"
                captchaHandled = findAndHoldCaptcha(root);
                // Phát hiện hộp thoại kick
                if (detectKickDialog(root)) {
                    h.postDelayed(() -> rejoinBloxFruits(), REJOIN_DELAY);
                }
            }

            // Nếu không tìm thấy node → dùng tọa độ mù (captcha OpenGL)
            if (!captchaHandled) {
                performHold(CAPTCHA_X, CAPTCHA_Y);
            }

            h.postDelayed(this, RETRY_MS);
        }
    };

    // Tìm node captcha theo text và giữ
    private boolean findAndHoldCaptcha(AccessibilityNodeInfo root) {
        List<AccessibilityNodeInfo> nodes = root.findAccessibilityNodeInfosByText("Hold");
        if (nodes == null || nodes.isEmpty()) {
            nodes = root.findAccessibilityNodeInfosByText("Nhấn và giữ");
        }
        if (nodes == null || nodes.isEmpty()) return false;

        for (AccessibilityNodeInfo n : nodes) {
            if (n == null) continue;
            Rect r = new Rect();
            n.getBoundsInScreen(r);
            if (r.width() <= 0 || r.height() <= 0) continue;
            performHold(r.centerX(), r.centerY());
            return true;
        }
        return false;
    }

    // Thực hiện gesture nhấn-giữ tại (x,y)
    private void performHold(float x, float y) {
        Path p = new Path();
        p.moveTo(x, y);
        GestureDescription.StrokeDescription stroke =
                new GestureDescription.StrokeDescription(p, 0, HOLD_MS);
        GestureDescription gd = new GestureDescription.Builder()
                .addStroke(stroke).build();
        dispatchGesture(gd, null, null);
    }

    // Phát hiện hộp thoại kick/mất kết nối
    private boolean detectKickDialog(AccessibilityNodeInfo root) {
        String[] keys = {"Disconnected", "Kicked", "Mất kết nối", "Bị kick", "Error 267", "Error 268"};
        for (String k : keys) {
            List<AccessibilityNodeInfo> list = root.findAccessibilityNodeInfosByText(k);
            if (list != null && !list.isEmpty()) return true;
        }
        return false;
    }

    // Về home → mở lại Roblox → deep link Blox Fruits
    private void rejoinBloxFruits() {
        try {
            Intent home = new Intent(Intent.ACTION_MAIN);
            home.addCategory(Intent.CATEGORY_HOME);
            home.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(home);

            h.postDelayed(() -> {
                Intent launch = getPackageManager().getLaunchIntentForPackage(ROBLOX_PKG);
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(launch);
                }
                // Deep link vào Blox Fruits (placeId 2753915549)
                h.postDelayed(() -> {
                    Intent deep = new Intent(Intent.ACTION_VIEW,
                            android.net.Uri.parse("roblox://placeId=2753915549"));
                    deep.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    try { startActivity(deep); } catch (Exception ignored) {}
                }, REJOIN_DELAY);
            }, RETRY_MS);
        } catch (Exception ignored) {}
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) { }
    @Override public void onInterrupt() { }
}
