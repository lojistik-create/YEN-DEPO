package com.hero.overlay;
import android.app.*;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;

public class MainActivity extends Activity {
    String[] herolar = {"Kertenkele","Kedi","Köpek","Tilki","Tavşan","Sincap","Kurbağa","Fare","Panda","Ayı",
        "Aslan","Kaplan","Kurt","Rakun","Kirpi","Kaplumbağa","Yılan","Örümcek","Akrep","Penguen",
        "Baykuş","Papağan","Kartal","Güvercin","Köpekbalığı","Yunus","Ahtapot","Bukalemun","Ejderha","T-Rex",
        "Ninja","Astronot","Şövalye","Korsan","Sihirbaz","Robot Adam","Kovboy","Süper Kahraman","Dedektif","Kaşif"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(Color.parseColor("#1e1e2e"));
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 32, 32, 32);

        TextView title = new TextView(this);
        title.setText("MASAÜSTÜ KAHRAMANINI SEÇ (40 HERO)");
        title.setTextColor(Color.WHITE);
        title.setTextSize(18);
        layout.addView(title);

        Button stopBtn = new Button(this);
        stopBtn.setText("KARAKTERİ KAPAT / DURDUR");
        stopBtn.setBackgroundColor(Color.parseColor("#e63946"));
        stopBtn.setTextColor(Color.WHITE);
        stopBtn.setOnClickListener(v -> stopService(new Intent(this, OverlayService.class)));
        layout.addView(stopBtn);

        for (String h : herolar) {
            Button b = new Button(this);
            b.setText(h);
            b.setOnClickListener(v -> baslat(h));
            layout.addView(b);
        }
        sv.addView(layout);
        setContentView(sv);
    }

    void baslat(String hero) {
        if (!Settings.canDrawOverlays(this)) {
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName()));
            startActivityForResult(i, 101);
            Toast.makeText(this, "Lütfen 'Diğer uygulamaların üzerinde göster' iznini açın!", Toast.LENGTH_LONG).show();
            return;
        }
        Intent svc = new Intent(this, OverlayService.class);
        svc.putExtra("hero", hero);
        startService(svc);
        finish();
    }
}
