# KasRT

KasRT membantu bendahara RT mencatat iuran warga dan pengeluaran kas. Tab **Ringkasan** menampilkan total masuk, total keluar, dan saldo dalam rupiah. Empat transaksi contoh menghasilkan saldo awal **Rp90.000**. Transaksi disimpan di memori selama proses aplikasi berjalan. Saat proses baru dimulai, aplikasi memuat kembali data contoh.

## Cara menjalankan

1. Buka folder proyek yang berisi `settings.gradle.kts` di Android Studio.
2. Siapkan Android SDK Platform 37 melalui SDK Manager dan JDK 25 untuk Gradle, lalu jalankan **Sync Project with Gradle Files**.
3. Pilih konfigurasi **app** dan emulator atau perangkat Android 7.0 (API 24) ke atas. Klik **Run** untuk memasang dan membuka aplikasi.

Untuk membangun APK debug dan menjalankan unit test dari PowerShell, buka direktori proyek dan jalankan perintah berikut. Pastikan `JAVA_HOME` menunjuk ke JDK atau perintah `java` tersedia di PATH.

```powershell
.\gradlew.bat assembleDebug test
```

APK tersedia di `app/build/outputs/apk/debug/app-debug.apk`.

## Fitur

- **Catat transaksi.** Ketuk tombol **+**, isi nama warga, nomor rumah dan nominal, lalu pilih jenis, kategori, status lunas, penanda iuran rutin, dan tanggal. Setelah disimpan, transaksi muncul di daftar dan saldo diperbarui.
- **Periksa kas.** Geser antara tab **Ringkasan** dan **Transaksi**. Menu **Urutkan** menampilkan nominal terbesar atau tanggal terbaru lebih dahulu.
- **Lihat bukti.** Ketuk transaksi untuk membuka detail, membagikan bukti sebagai teks, atau membuka dialer dengan nomor bendahara.
- **Kelola data.** Tekan lama pada transaksi untuk menghapusnya. Menu **Reset Data** memulihkan empat transaksi contoh. Kedua tindakan meminta konfirmasi.
- **Navigasi.** Tombol hamburger membuka **Beranda**, **Tentang**, dan **Keluar**. Layar Tentang memuat identitas mahasiswa dan tautan kode sumber.

## Pemetaan materi kuliah

Kelas aplikasi berada di `app/src/main/java/com/frantiko/kasrt/`, resource di `app/src/main/res/`, dan unit test di `app/src/test/java/com/frantiko/kasrt/`.

| Sesi | Materi | Penerapan | File atau kelas |
| --- | --- | --- | --- |
| 1 | Pengenalan proyek dan manifest | Modul aplikasi Java menetapkan paket dan SDK minimum. Manifest mendaftarkan empat activity serta menetapkan layar pembuka melalui MAIN dan LAUNCHER. | `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, `MainActivity` |
| 2 | Layout dan view | Form menempatkan kolom isian dalam ScrollView. Ringkasan memakai TextView untuk menampilkan total dan saldo. | `layout/activity_form.xml`, `layout/page_summary.xml`, `KasPagerAdapter` |
| 2 | Resources dan event | Label dan pilihan kategori berasal dari resource. Ketukan pada logo Tentang menampilkan Toast. | `values/strings.xml`, `layout/activity_about.xml`, `AboutActivity.onCreate()` |
| 3 | Explicit intent dan extras | Ketukan pada transaksi membuka DetailActivity dengan objek Transaksi yang mengimplementasikan Serializable. Kunci extra yang sama dipakai pengirim dan penerima. | `MainActivity.buka()`, `Transaksi.EXTRA`, `DetailActivity.onCreate()` |
| 3 | Return result | Form memanggil `setResult()` dan `finish()`. Pemanggil menerima transaksi melalui `registerForActivityResult()` dan menambahkannya ke repository. | `FormActivity.simpan()`, `MainActivity.form`, `TransaksiRepository.tambah()` |
| 3 | Lifecycle dan saveInstanceState | Layar utama mencatat tujuh callback lifecycle. Saat activity dibuat ulang, Bundle memulihkan urutan daftar dan tanggal pilihan pada layar masing-masing. | `MainActivity` dan `FormActivity`, metode `onSaveInstanceState()` dan `onCreate()` |
| 3 | Implicit intent | ACTION_SEND membagikan bukti, ACTION_DIAL membuka dialer, dan ACTION_VIEW membuka tautan kode sumber. | `DetailActivity`, `AboutActivity`, `KasActivity.bukaAplikasi()` |
| 4 | Logging | Filter Logcat dengan `tag:KasRT_Lifecycle`. Buka form lalu kembali untuk mengamati urutan callback layar utama. | `MainActivity.java` |
| 4 | Debugger | Pasang breakpoint pada baris `repository.tambah(item)`, jalankan **Debug app**, lalu simpan transaksi. Periksa `item.nominal` dan `item.jenis` di panel Variables. | Callback hasil form dalam `MainActivity.java` |
| 4 | Unit test | JUnit menguji total masuk, total keluar, saldo defisit, daftar kosong, dan format rupiah. Pengujian total keluar memakai `assertEquals` dengan delta. | `KasCalculator.java`, `KasCalculatorTest.java` |
| 4 | AndroidX | AppCompatActivity menjadi dasar layar. Activity Result API dan OnBackPressedDispatcher menangani hasil form dan tombol Back. | `KasActivity`, `MainActivity`, `app/build.gradle.kts` |
| 5 | Button dan FAB | FAB membuka form. Tombol Simpan memvalidasi isian dan mengembalikan transaksi. | `layout/activity_main.xml`, `layout/activity_form.xml`, `MainActivity`, `FormActivity` |
| 5 | Input controls dan picker | EditText, RadioGroup, Spinner, CheckBox, dan SwitchCompat mengumpulkan data transaksi. DatePickerDialog memilih tanggal. | `layout/activity_form.xml`, `FormActivity.simpan()`, `FormActivity.pilihTanggal()` |
| 5 | Options menu dan popup menu | Toolbar menyediakan Urutkan dan Reset Data. Urutkan membuka PopupMenu dengan pilihan Nominal dan Tanggal. | `menu/toolbar.xml`, `MainActivity.onOptionsItemSelected()`, `MainActivity.pilihUrutan()` |
| 5 | Context menu dan dialog | Tekan lama pada baris membuka menu Hapus. Dialog meminta konfirmasi sebelum transaksi dihapus, data direset, atau aplikasi ditutup. | `KasPagerAdapter.DaftarAdapter`, `MainActivity.konfirmasiHapus()`, `MainActivity.onOptionsItemSelected()`, `MainActivity.konfirmasiKeluar()` |
| 5 | Navigasi Up dan Back | Up pada form, detail, dan Tentang menuju parent activity yang ditetapkan di manifest. Back di beranda menutup drawer yang terbuka atau menampilkan dialog keluar. | `app/src/main/AndroidManifest.xml`, `KasActivity.tampilkan()`, `MainActivity.onCreate()` |
| 5 | Drawer | Tombol hamburger membuka DrawerLayout. NavigationView menampilkan Beranda, Tentang, dan Keluar. | `layout/activity_main.xml`, `menu/navigation.xml`, `MainActivity.pasangNavigasi()` |
| 5 | Tabs dan ViewPager2 | TabLayoutMediator menghubungkan tab Ringkasan dan Transaksi dengan dua halaman ViewPager2. | `layout/activity_main.xml`, `MainActivity`, `KasPagerAdapter` |
| 5 | RecyclerView | Adapter mengikat data transaksi ke ViewHolder. Ketukan pada baris membuka detail transaksi tersebut. | `layout/page_list.xml`, `layout/row_transaction.xml`, `KasPagerAdapter.DaftarAdapter`, `KasPagerAdapter.Holder` |

## Screenshot

---

© 2026 Renal. Dibuat untuk Tugas 1 Pemrograman Android, Universitas Siber Asia.
Tidak untuk digunakan ulang atau didistribusikan tanpa izin.
