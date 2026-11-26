package com.frantiko.kasrt;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;

import androidx.appcompat.widget.SwitchCompat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.UUID;

public class FormActivity extends KasActivity {
    private static final String STATE_TANGGAL = "tanggal";
    private final Calendar tanggal = Calendar.getInstance();
    private final SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy", Locale.forLanguageTag("id-ID"));

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        tampilkan(R.layout.activity_form, true);
        if (state != null) {
            tanggal.setTimeInMillis(state.getLong(STATE_TANGGAL, tanggal.getTimeInMillis()));
        }
        perbaruiTanggal();
        findViewById(R.id.tanggal).setOnClickListener(v -> pilihTanggal());
        findViewById(R.id.save).setOnClickListener(v -> simpan());
    }

    private void pilihTanggal() {
        new DatePickerDialog(this, (picker, tahun, bulan, hari) -> {
            tanggal.set(tahun, bulan, hari);
            perbaruiTanggal();
        }, tanggal.get(Calendar.YEAR), tanggal.get(Calendar.MONTH),
                tanggal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void perbaruiTanggal() {
        Button tombol = findViewById(R.id.tanggal);
        tombol.setText(getString(R.string.date, format.format(tanggal.getTime())));
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putLong(STATE_TANGGAL, tanggal.getTimeInMillis());
    }

    private String bacaWajib(EditText field) {
        String nilai = field.getText().toString().trim();
        if (nilai.isEmpty()) {
            field.setError(getString(R.string.required));
        }
        return nilai;
    }

    private void simpan() {
        String nama = bacaWajib(findViewById(R.id.nama));
        String rumah = bacaWajib(findViewById(R.id.rumah));
        EditText fieldNominal = findViewById(R.id.nominal);
        String angka = bacaWajib(fieldNominal);
        if (nama.isEmpty() || rumah.isEmpty() || angka.isEmpty()) return;

        long nominal;
        try {
            nominal = Long.parseLong(angka);
        } catch (NumberFormatException e) {
            fieldNominal.setError(getString(R.string.invalid));
            return;
        }
        if (nominal <= 0) {
            fieldNominal.setError(getString(R.string.invalid));
            return;
        }

        RadioGroup pilihan = findViewById(R.id.jenis);
        Transaksi.Jenis jenis = pilihan.getCheckedRadioButtonId() == R.id.radio_masuk
                ? Transaksi.Jenis.MASUK : Transaksi.Jenis.KELUAR;
        Spinner kategori = findViewById(R.id.kategori);
        CheckBox lunas = findViewById(R.id.lunas);
        SwitchCompat rutin = findViewById(R.id.rutin);
        Transaksi item = new Transaksi(UUID.randomUUID().toString(), nama, rumah, nominal,
                jenis, kategori.getSelectedItem().toString(), lunas.isChecked(),
                rutin.isChecked(), format.format(tanggal.getTime()));
        // Pemanggil menambahkan transaksi setelah menerima hasil sukses.
        setResult(RESULT_OK, new Intent().putExtra(Transaksi.EXTRA, item));
        finish();
    }
}
