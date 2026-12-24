# MARAS.ID — Super App Android (Live Website) v1.1.0

Versi ini berbeda dari paket v1.0 yang memakai app.maras.id. Aplikasi menampilkan **website https://maras.id/** secara langsung dalam Android WebView. Tidak ada halaman katalog buatan, injeksi CSS, perubahan tema, API proxy, atau database tambahan. Perubahan website otomatis tercermin ketika halaman dimuat ulang.

## Fitur
- Tampilan website asli, termasuk menu, banner, produk, pencarian, promo dan artikel.
- Keranjang aktual: https://maras.id/shop-cart/
- Wishlist: https://maras.id/wishlist/
- Akun: https://maras.id/my-account/
- Toko: https://maras.id/shop/
- Service: https://maras.id/service/
- Shortcut launcher melalui tekan lama ikon aplikasi, jika launcher mendukungnya.
- Navigasi kembali Android, indikator loading dan opsi coba ulang saat gagal.
- Cookie first-party dan DOM storage agar sesi WooCommerce dapat bertahan (perlu uji).
- Tautan HTTPS eksternal dialihkan ke browser/aplikasi, misalnya WhatsApp atau marketplace.
- Pemilih file untuk unggahan yang diminta oleh website, tanpa izin penyimpanan luas.
- HTTPS saja, SSL error dibatalkan, tanpa API key atau JavaScript bridge.
- Ikon M sementara; dapat diganti dengan aset logo resmi.

## A. Hostinger Agency
Tidak perlu membuat subdomain app.maras.id atau mengunggah backend baru. Pertahankan WordPress, tema, WooCommerce dan domain maras.id yang sudah berjalan di Hostinger.
1. Pastikan maras.id dapat diakses lewat HTTPS.
2. Uji tampilan responsif dan seluruh menu situs pada Chrome Android.
3. Pastikan website tidak memblokir Android System WebView (bila ada WAF atau plugin keamanan).
4. Kelola produk, harga, kategori, banner dan halaman dari WordPress yang sama.
5. Pembayaran dikelola WooCommerce / payment gateway yang ada; jangan menaruh API key di Android.

## B. Android Studio
1. Ekstrak ZIP. Buka folder yang berisi settings.gradle dalam Android Studio.
2. Gunakan JDK 17 (atau JDK yang kompatibel), Android SDK Platform 36, Build Tools 36.0.0 dan Gradle 9.1.0. Plugin Android Gradle 9.0.1.
3. Jika Gradle wrapper tidak tersedia (tidak disertakan), pasang Gradle 9.1.0 dari sumber resmi, lalu jalankan:
   `gradle wrapper --gradle-version 9.1.0`
   Atau gunakan Gradle lokal lewat pengaturan Android Studio.
4. Sync Project with Gradle Files.
5. Gunakan Run untuk emulator / USB Android 6.0+ dengan Android System WebView terbaru.
6. Build > Generate App Bundles or APKs > Generate APKs. APK debug biasanya:
   app/build/outputs/apk/debug/app-debug.apk
7. Untuk rilis: Build > Generate Signed Bundle/APK, pilih Android App Bundle. Simpan keystore secara aman dan jangan membagikannya. Periksa persyaratan Google Play saat submit.

## C. Opsi build APK via GitHub Actions
Jika Anda memiliki GitHub, buat repository pribadi, unggah isi proyek ini termasuk folder .github, buka Actions > Build MARAS.ID debug APK > Run workflow.
Setelah job sukses, unduh artifact MARAS-ID-debug-APK. Contoh workflow disediakan, belum dijalankan. Jangan mengunggah keystore produksi atau password.

## D. Checklist uji sebelum rilis
- [ ] Beranda benar-benar sama dengan tampilan mobile website.
- [ ] Menu Tani, Bangunan, Nelayan, Digital, Service, Solusi, Sehat.
- [ ] Pencarian, foto, produk varian dan wishlist.
- [ ] Tambah ke keranjang, masuk/daftar, alamat dan riwayat order.
- [ ] Checkout sandbox, payment gateway, hasil redirect, kembali ke aplikasi.
- [ ] Tautan WhatsApp, marketplace, situs jaringan dan hotline.
- [ ] Upload form dan opsi download/invoice. Download eksternal mungkin meminta login lagi karena sesi WebView berbeda.
- [ ] Kondisi internet mati, coba ulang, SSL error, rotasi, tombol back, pintasan launcher.
- [ ] Tinjau privasi, keamanan, data safety, kebijakan penghapusan akun jika relevan dan kebijakan Google Play.

## E. Batas versi
- Source code, bukan APK/AAB yang sudah dikompilasi. Belum diuji pada emulator atau perangkat Android.
- Tautan eksternal dibuka di browser/aplikasi. Cookie pihak ketiga diblokir; gateway tertentu, OAuth, popup otomatis, POST lintas domain, download terautentikasi, atau deep link khusus mungkin perlu penyesuaian setelah pengujian. Jangan mengaktifkan pembayaran produksi hanya berdasarkan preview.
- Data, login, fitur wishlist, pembayaran, ongkir, status pesanan dan top up bergantung pada konfigurasi situs; aplikasi tidak menciptakan fungsi WordPress baru.
- Push notification, top up otomatis, wallet dan integrasi API native tidak termasuk.
- Tampilan mengikuti versi mobile yang dikirim oleh theme WordPress (bukan tangkapan layar atau salinan desktop).
- Saat situs atau jaringan tidak dapat diakses aplikasi menampilkan panel pemulihan; tidak ada checkout offline.
- Rilis Google Play tunduk pada kebijakan kualitas minimum dan seluruh persyaratan review; penayangan website saja tidak menjamin persetujuan.
