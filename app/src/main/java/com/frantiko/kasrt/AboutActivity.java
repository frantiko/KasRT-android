package com.frantiko.kasrt;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

public class AboutActivity extends KasActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        tampilkan(R.layout.activity_about, true);
        findViewById(R.id.logo).setOnClickListener(v ->
                Toast.makeText(this, R.string.toast_logo, Toast.LENGTH_SHORT).show());
        findViewById(R.id.source).setOnClickListener(v -> bukaAplikasi(new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://github.com/frantiko/KasRT-android"))));
    }
}
