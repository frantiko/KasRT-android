package com.frantiko.kasrt;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public final class KasCalculator {
    private KasCalculator() {}

    public static long hitungSaldo(List<Transaksi> daftar) {
        return totalMasuk(daftar) - totalKeluar(daftar);
    }

    public static long totalMasuk(List<Transaksi> daftar) {
        return jumlah(daftar, Transaksi.Jenis.MASUK);
    }

    public static long totalKeluar(List<Transaksi> daftar) {
        return jumlah(daftar, Transaksi.Jenis.KELUAR);
    }

    private static long jumlah(List<Transaksi> daftar, Transaksi.Jenis jenis) {
        long total = 0;
        for (Transaksi item : daftar) {
            if (item.jenis == jenis) {
                total += item.nominal;
            }
        }
        return total;
    }

    public static String formatRupiah(long nominal) {
        NumberFormat angka = NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID"));
        return "Rp" + angka.format(nominal);
    }
}
