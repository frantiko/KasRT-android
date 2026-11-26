package com.frantiko.kasrt;

import java.util.ArrayList;
import java.util.List;

public final class TransaksiRepository {
    private static final TransaksiRepository INSTANCE = new TransaksiRepository();
    private final ArrayList<Transaksi> transaksi = new ArrayList<>();

    private TransaksiRepository() {
        reset();
    }

    public void reset() {
        transaksi.clear();
        transaksi.add(new Transaksi("1", "Rina", "A-01", 50000, Transaksi.Jenis.MASUK,
                "Kebersihan", true, true, "01/11/2026"));
        transaksi.add(new Transaksi("2", "Budi", "A-02", 75000, Transaksi.Jenis.MASUK,
                "Keamanan", true, true, "02/11/2026"));
        transaksi.add(new Transaksi("3", "Siti", "B-03", 25000, Transaksi.Jenis.KELUAR,
                "Sosial", true, false, "03/11/2026"));
        transaksi.add(new Transaksi("4", "Agus", "B-04", 10000, Transaksi.Jenis.KELUAR,
                "Lainnya", true, false, "04/11/2026"));
    }

    public static TransaksiRepository getInstance() {
        return INSTANCE;
    }

    public void tambah(Transaksi item) {
        transaksi.add(0, item);
    }

    public List<Transaksi> semua() {
        // Salinan daftar menjaga isi repository saat dibaca oleh layar utama.
        return new ArrayList<>(transaksi);
    }

    public void hapus(String id) {
        transaksi.removeIf(item -> item.id.equals(id));
    }
}
