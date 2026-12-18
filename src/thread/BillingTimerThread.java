package thread;

import java.time.LocalDateTime;
import javax.swing.SwingUtilities;
import kontrak.KontrolSesi;
import model.Transaksi;

public class BillingTimerThread extends Thread implements KontrolSesi {

    // Interface sederhana untuk mengirim perubahan waktu ke GUI
    public interface TimerListener {
        void saatTick(String sisaWaktu);
        void saatSelesai(boolean waktuHabis);
    }

    private final Transaksi transaksi;
    private final TimerListener listener;
    private int sisaDetik;
    private boolean berjalan = false;
    private boolean modeDemo = false;
    private boolean sudahSelesai = false;

    public BillingTimerThread(Transaksi transaksi, boolean modeDemo, TimerListener listener) {
        this.transaksi = transaksi;
        this.modeDemo = modeDemo;
        this.listener = listener;
        this.sisaDetik = transaksi.getDurasiJam() * 3600;
        setDaemon(true);
    }

    @Override
    public void mulaiSesi() {
        if (!berjalan && !sudahSelesai) {
            berjalan = true;
            updateTampilan();
            start();
        }
    }

    @Override
    public synchronized void tambahWaktu(int tambahanJam) {
        if (tambahanJam <= 0 || sudahSelesai) {
            return;
        }
        sisaDetik += tambahanJam * 3600;
        transaksi.tambahJam(tambahanJam);
        updateTampilan();
    }

    @Override
    public void akhiriSesi() {
        berjalan = false;
        interrupt();
        selesaikanSesi(false);
    }

    @Override
    public void run() {
        while (berjalan && getSisaDetik() > 0) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                if (!berjalan) {
                    break;
                }
            }

            if (!berjalan) {
                break;
            }

            boolean habis;
            synchronized (this) {
                // Mode normal: kurangi 1 detik. Mode demo: kurangi 600 detik (10 menit) per detik
                int pengurangan = modeDemo ? 600 : 1;
                sisaDetik = Math.max(0, sisaDetik - pengurangan);
                habis = (sisaDetik == 0);
            }

            updateTampilan();

            if (habis) {
                berjalan = false;
                selesaikanSesi(true);
                break;
            }
        }
    }

    private void updateTampilan() {
        if (listener == null) {
            return;
        }
        String teksWaktu = formatWaktu(getSisaDetik());
        SwingUtilities.invokeLater(() -> listener.saatTick(teksWaktu));
    }

    private synchronized void selesaikanSesi(boolean waktuHabis) {
        if (sudahSelesai) {
            return;
        }
        sudahSelesai = true;
        transaksi.setWaktuSelesai(LocalDateTime.now());

        if (listener != null) {
            SwingUtilities.invokeLater(() -> listener.saatSelesai(waktuHabis));
        }
    }

    public synchronized int getSisaDetik() {
        return sisaDetik;
    }

    public String getSisaWaktuTeks() {
        return formatWaktu(getSisaDetik());
    }

    public void setModeDemo(boolean modeDemo) {
        this.modeDemo = modeDemo;
    }

    public Transaksi getTransaksi() {
        return transaksi;
    }

    public static String formatWaktu(int totalDetik) {
        int jam = totalDetik / 3600;
        int menit = (totalDetik % 3600) / 60;
        int detik = totalDetik % 60;
        return String.format("%02d:%02d:%02d", jam, menit, detik);
    }
}
