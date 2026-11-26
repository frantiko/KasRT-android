package com.frantiko.kasrt;

import java.io.Serializable;

public final class Transaksi implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final String EXTRA = "com.frantiko.kasrt.TRANSAKSI";

    public enum Jenis { MASUK, KELUAR }

    public final String id;
    public final String namaWarga;
    public final String noRumah;
    public final long nominal;
    public final Jenis jenis;
    public final String kategori;
    public final boolean lunas;
    public final boolean rutin;
    public final String tanggal;

    public Transaksi(String id, String namaWarga, String noRumah, long nominal, Jenis jenis,
                     String kategori, boolean lunas, boolean rutin, String tanggal) {
        this.id = id;
        this.namaWarga = namaWarga;
        this.noRumah = noRumah;
        this.nominal = nominal;
        this.jenis = jenis;
        this.kategori = kategori;
        this.lunas = lunas;
        this.rutin = rutin;
        this.tanggal = tanggal;
    }
}
