package com.example.absensikaryawan.data

/**
 * Alamat backend (REST API). WAJIB diakhiri tanda "/".
 *
 * - Emulator Android          : http://10.0.2.2/absensi_api/
 *   (10.0.2.2 = komputer yang menjalankan emulator)
 * - Smartphone via Wi-Fi/USB  : http://<IP-LAPTOP>/absensi_api/
 *   contoh: http://192.168.1.10/absensi_api/
 *   (cek IP laptop dengan perintah `ipconfig`, HP dan laptop harus satu jaringan)
 * - Jika memakai `php -S 0.0.0.0:8080`: http://<IP-LAPTOP>:8080/
 */
object ApiConfig {
    const val BASE_URL = "http://192.168.1.5/absensi_api/"
}
