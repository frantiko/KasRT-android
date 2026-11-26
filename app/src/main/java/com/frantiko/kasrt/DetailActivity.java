package com.frantiko.kasrt;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import androidx.core.content.IntentCompat;

public class DetailActivity extends KasActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        Transaksi item = IntentCompat.getSerializableExtra(getIntent(), Transaksi.EXTRA, Transaksi.class);
        if (item == null) {
            finish();
            return;
        }
        tampilkan(R.layout.activity_detail, true);
        String bukti = getString(R.string.receipt, item.id, item.namaWarga, item.noRumah, item.tanggal,
                getString(item.jenis == Transaksi.Jenis.MASUK ? R.string.incoming : R.string.outgoing),
                item.kategori, KasCalculator.formatRupiah(item.nominal),
                getString(item.lunas ? R.string.paid : R.string.unpaid),
                getString(item.rutin ? R.string.yes : R.string.no));
        TextView detail = findViewById(R.id.receipt);
        detail.setText(bukti);
        findViewById(R.id.share).setOnClickListener(v -> {
            Intent kirim = new Intent(Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, bukti);
            bukaAplikasi(Intent.createChooser(kirim, getString(R.string.share)));
        });
        findViewById(R.id.dial).setOnClickListener(v ->
                bukaAplikasi(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:081234567890"))));
    }
}
