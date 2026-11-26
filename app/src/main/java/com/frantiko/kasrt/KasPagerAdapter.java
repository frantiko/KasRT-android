package com.frantiko.kasrt;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

final class KasPagerAdapter extends RecyclerView.Adapter<KasPagerAdapter.Holder> {
    interface PilihTransaksi {
        void buka(Transaksi item);
        void konfirmasiHapus(Transaksi item);
    }

    private List<Transaksi> daftar;
    private final PilihTransaksi pilihan;

    KasPagerAdapter(List<Transaksi> daftar, PilihTransaksi pilihan) {
        this.daftar = daftar;
        this.pilihan = pilihan;
    }

    void perbarui(List<Transaksi> daftar) {
        this.daftar = daftar;
        notifyItemRangeChanged(0, getItemCount());
    }

    @Override public int getItemCount() {
        return 2;
    }

    @Override public int getItemViewType(int position) {
        return position == 0 ? R.layout.page_summary : R.layout.page_list;
    }

    @NonNull @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int layout) {
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(layout, parent, false));
    }

    @Override public void onBindViewHolder(@NonNull Holder holder, int position) {
        View page = holder.itemView;
        if (position == 0) {
            tampilkanNominal(page, R.id.saldo, KasCalculator.hitungSaldo(daftar));
            tampilkanNominal(page, R.id.masuk, KasCalculator.totalMasuk(daftar));
            tampilkanNominal(page, R.id.keluar, KasCalculator.totalKeluar(daftar));
        } else {
            RecyclerView list = page.findViewById(R.id.list);
            list.setLayoutManager(new LinearLayoutManager(page.getContext()));
            list.setAdapter(new DaftarAdapter(daftar, pilihan));
        }
    }

    private void tampilkanNominal(View page, int id, long nominal) {
        TextView nilai = page.findViewById(id);
        nilai.setText(KasCalculator.formatRupiah(nominal));
    }

    static final class Holder extends RecyclerView.ViewHolder {
        Holder(View view) {
            super(view);
        }
    }

    private static final class DaftarAdapter extends RecyclerView.Adapter<Holder> {
        private final List<Transaksi> daftar;
        private final PilihTransaksi pilihan;

        DaftarAdapter(List<Transaksi> daftar, PilihTransaksi pilihan) {
            this.daftar = daftar;
            this.pilihan = pilihan;
        }

        @Override public int getItemCount() {
            return daftar.size();
        }

        @NonNull @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
            return new Holder(LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.row_transaction, parent, false));
        }

        @Override public void onBindViewHolder(@NonNull Holder holder, int position) {
            Transaksi item = daftar.get(position);
            TextView row = (TextView) holder.itemView;
            int jenis = item.jenis == Transaksi.Jenis.MASUK ? R.string.incoming : R.string.outgoing;
            row.setText(row.getResources().getString(R.string.row, item.namaWarga, item.noRumah,
                    row.getResources().getString(jenis), KasCalculator.formatRupiah(item.nominal), item.tanggal,
                    item.kategori, row.getResources().getString(item.lunas ? R.string.paid : R.string.unpaid)));
            row.setOnClickListener(v -> pilihan.buka(item));
            // Ikat menu ke transaksi, karena posisi baris dapat berubah setelah diurutkan.
            row.setOnCreateContextMenuListener((menu, view, info) ->
                    menu.add(R.string.delete).setOnMenuItemClickListener(action -> {
                        pilihan.konfirmasiHapus(item);
                        return true;
                    }));
        }
    }
}
