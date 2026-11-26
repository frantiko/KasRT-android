package com.frantiko.kasrt;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.IntentCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class MainActivity extends KasActivity {
    private ViewPager2 pager;
    private KasPagerAdapter halaman;
    private final TransaksiRepository repository = TransaksiRepository.getInstance();

    private final ActivityResultLauncher<Intent> form = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() != RESULT_OK || result.getData() == null) return;
                Transaksi item = IntentCompat.getSerializableExtra(result.getData(),
                        Transaksi.EXTRA, Transaksi.class);
                if (item != null) {
                    repository.tambah(item);
                    halaman.perbarui(repository.semua());
                    pager.setCurrentItem(1, false);
                }
            });

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        tampilkan(R.layout.activity_main, false);
        halaman = new KasPagerAdapter(repository.semua(), item ->
                startActivity(new Intent(this, DetailActivity.class).putExtra(Transaksi.EXTRA, item)));
        pager = findViewById(R.id.pager);
        pager.setAdapter(halaman);
        TabLayout tabs = findViewById(R.id.tabs);
        new TabLayoutMediator(tabs, pager, (tab, posisi) ->
                tab.setText(posisi == 0 ? R.string.summary : R.string.transactions)).attach();
        findViewById(R.id.add).setOnClickListener(v -> form.launch(new Intent(this, FormActivity.class)));

        // Dari daftar, tombol kembali membuka ringkasan sebelum keluar.
        OnBackPressedCallback kembali = new OnBackPressedCallback(false) {
            @Override public void handleOnBackPressed() {
                pager.setCurrentItem(0, true);
            }
        };
        getOnBackPressedDispatcher().addCallback(this, kembali);
        pager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override public void onPageSelected(int position) {
                kembali.setEnabled(position == 1);
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(Menu.NONE, R.id.about_action, Menu.NONE, R.string.about);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.about_action) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
