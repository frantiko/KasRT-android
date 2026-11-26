package com.frantiko.kasrt;

import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.assertEquals;

public class KasCalculatorTest {
    private Transaksi item(long nominal, Transaksi.Jenis jenis) {
        return new Transaksi("id", "Warga", "01", nominal, jenis, "Sosial", true, false, "01/11/2026");
    }

    private final List<Transaksi> daftar = Arrays.asList(
            item(250000, Transaksi.Jenis.MASUK), item(50000, Transaksi.Jenis.MASUK),
            item(350000, Transaksi.Jenis.KELUAR));

    @Test public void menjumlahkanPemasukan() {
        assertEquals(300000L, KasCalculator.totalMasuk(daftar));
    }

    @Test public void menjumlahkanPengeluaran() {
        assertEquals(350000.0, KasCalculator.totalKeluar(daftar), 0.0);
    }

    @Test public void pengeluaranLebihBesarMenghasilkanDefisit() {
        assertEquals(-50000L, KasCalculator.hitungSaldo(daftar));
    }

    @Test public void saldoAwalNol() {
        assertEquals(0L, KasCalculator.hitungSaldo(Collections.emptyList()));
    }

    @Test public void formatTanpaPecahan() {
        assertEquals("Rp250.000", KasCalculator.formatRupiah(250000));
    }
}
