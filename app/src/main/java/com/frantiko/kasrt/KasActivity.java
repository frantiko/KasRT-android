package com.frantiko.kasrt;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

abstract class KasActivity extends AppCompatActivity {
    protected void tampilkan(int layout, boolean tombolNaik) {
        setContentView(R.layout.activity_shell);
        ViewGroup panel = findViewById(R.id.content_panel);
        getLayoutInflater().inflate(layout, panel, true);
        setSupportActionBar(findViewById(R.id.toolbar));
        getSupportActionBar().setDisplayHomeAsUpEnabled(tombolNaik);

        // Jaga konten tetap terlihat saat bilah sistem atau keyboard muncul.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.shell), (view, insets) -> {
            Insets area = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            view.setPadding(area.left, area.top, area.right, area.bottom);
            return insets;
        });
    }

    protected void bukaAplikasi(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.no_handler, Toast.LENGTH_SHORT).show();
        }
    }
}
