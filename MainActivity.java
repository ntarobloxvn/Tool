package com.palofsc.bloxauto;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(60, 120, 60, 60);

        // Hướng dẫn sử dụng
        TextView tv = new TextView(this);
        tv.setText("BloxAuto\n1) Bật Accessibility\n2) Cấp Overlay\n3) Khởi động dịch vụ nền\n4) Mở Roblox → Blox Fruits → nhấn START trên nút nổi");
        ll.addView(tv);

        // Bước 1: mở cài đặt Accessibility
        Button a = new Button(this);
        a.setText("1. Bật Accessibility");
        a.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        ll.addView(a);

        // Bước 2: cấp quyền vẽ overlay
        Button o = new Button(this);
        o.setText("2. Cấp quyền Overlay");
        o.setOnClickListener(v -> startActivity(new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName()))));
        ll.addView(o);

        // Bước 3: khởi động OverlayService dạng foreground
        Button s = new Button(this);
        s.setText("3. Khởi động dịch vụ nền");
        s.setOnClickListener(v -> {
            Intent i = new Intent(this, OverlayService.class);
            startForegroundService(i);
        });
        ll.addView(s);

        // Bước 4: mở Roblox
        Button r = new Button(this);
        r.setText("4. Mở Roblox");
        r.setOnClickListener(v -> {
            Intent i = getPackageManager().getLaunchIntentForPackage("com.roblox.client");
            if (i != null) startActivity(i);
        });
        ll.addView(r);

        setContentView(ll);
    }
}
