package com.frantiko.kasrt;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.widget.PopupMenu;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.IntentCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.Comparator;
import java.util.List;

public class MainActivity extends KasActivity implements KasPagerAdapter.PilihTransaksi {
    private static final String TAG = "KasRT_Lifecycle";
    private static final String STATE_URUTAN = "urutan";
    private DrawerLayout drawer;
    private Toolbar toolbar;
    private int urutan;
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
                    perbaruiHalaman();
                    pager.setCurrentItem(1, false);
                }
            });

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        Log.d(TAG, "onCreate");
        tampilkan(R.layout.activity_main, false);
        urutan = state == null ? 0 : state.getInt(STATE_URUTAN);
        halaman = new KasPagerAdapter(daftarTerurut(), this);
        pager = findViewById(R.id.pager);
        pager.setAdapter(halaman);
        TabLayout tabs = findViewById(R.id.tabs);
        new TabLayoutMediator(tabs, pager, (tab, posisi) ->
                tab.setText(posisi == 0 ? R.string.summary : R.string.transactions)).attach();
        findViewById(R.id.add).setOnClickListener(v -> form.launch(new Intent(this, FormActivity.class)));

        pasangNavigasi();
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() {
                if (drawer.isDrawerVisible(GravityCompat.START)) {
                    drawer.closeDrawer(GravityCompat.START);
                } else {
                    konfirmasiKeluar();
                }
            }
        });
    }

    private void pasangNavigasi() {
        drawer = findViewById(R.id.drawer);
        toolbar = findViewById(R.id.toolbar);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawer, toolbar,
                R.string.open_drawer, R.string.close_drawer);
        drawer.addDrawerListener(toggle);
        toggle.syncState();
        NavigationView navigasi = findViewById(R.id.navigation);
        navigasi.setNavigationItemSelectedListener(item -> {
            drawer.closeDrawer(GravityCompat.START);
            if (item.getItemId() == R.id.home_action) {
                pager.setCurrentItem(0, true);
            } else if (item.getItemId() == R.id.about_action) {
                startActivity(new Intent(this, AboutActivity.class));
            } else if (item.getItemId() == R.id.exit_action) {
                konfirmasiKeluar();
            }
            return true;
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.toolbar, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.sort_action) {
            pilihUrutan();
            return true;
        }
        if (item.getItemId() == R.id.reset_action) {
            new MaterialAlertDialogBuilder(this)
                    .setMessage(R.string.confirm_reset)
                    .setNegativeButton(R.string.cancel, null)
                    .setPositiveButton(R.string.reset, (dialog, which) -> {
                        repository.reset();
                        urutan = 0;
                        perbaruiHalaman();
                    }).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void pilihUrutan() {
        View anchor = toolbar.findViewById(R.id.sort_action);
        PopupMenu popup = new PopupMenu(this, anchor == null ? toolbar : anchor, Gravity.END);
        popup.getMenu().add(Menu.NONE, R.string.sort_amount, Menu.NONE, R.string.sort_amount);
        popup.getMenu().add(Menu.NONE, R.string.sort_date, Menu.NONE, R.string.sort_date);
        popup.setOnMenuItemClickListener(item -> {
            urutan = item.getItemId();
            perbaruiHalaman();
            pager.setCurrentItem(1, true);
            return true;
        });
        popup.show();
    }

    private List<Transaksi> daftarTerurut() {
        List<Transaksi> daftar = repository.semua();
        if (urutan == R.string.sort_amount) {
            daftar.sort(Comparator.comparingLong((Transaksi item) -> item.nominal).reversed());
        } else if (urutan == R.string.sort_date) {
            // Tanggal disimpan dd/MM/yyyy. Bandingkan tahun, bulan, lalu hari.
            daftar.sort(Comparator.comparing((Transaksi item) -> item.tanggal.substring(6))
                    .thenComparing(item -> item.tanggal.substring(3, 5))
                    .thenComparing(item -> item.tanggal.substring(0, 2)).reversed());
        }
        return daftar;
    }

    private void perbaruiHalaman() {
        halaman.perbarui(daftarTerurut());
    }

    @Override public void buka(Transaksi item) {
        startActivity(new Intent(this, DetailActivity.class).putExtra(Transaksi.EXTRA, item));
    }

    @Override public void konfirmasiHapus(Transaksi item) {
        new MaterialAlertDialogBuilder(this)
                .setMessage(getString(R.string.confirm_delete, item.namaWarga,
                        KasCalculator.formatRupiah(item.nominal)))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    repository.hapus(item.id);
                    perbaruiHalaman();
                }).show();
    }

    private void konfirmasiKeluar() {
        new MaterialAlertDialogBuilder(this)
                .setMessage(R.string.confirm_exit)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.exit, (dialog, which) -> finish()).show();
    }

    @Override protected void onSaveInstanceState(@NonNull Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt(STATE_URUTAN, urutan);
    }

    @Override protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart");
    }

    @Override protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume");
    }

    @Override protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause");
    }

    @Override protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop");
    }

    @Override protected void onRestart() {
        super.onRestart();
        Log.d(TAG, "onRestart");
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
    }
}
