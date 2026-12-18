package kontrak;

public interface KontrolSesi {

    // Memulai sesi billing dan timer hitung mundur
    void mulaiSesi();

    // Menambah durasi sewa (dalam jam) saat sesi berjalan
    void tambahWaktu(int tambahanJam);

    // Mengakhiri sesi billing
    void akhiriSesi();
}
