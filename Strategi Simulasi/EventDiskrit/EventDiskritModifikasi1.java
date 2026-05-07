package EventDiskrit;

import java.util.Random;

public class EventDiskritModifikasi1 {

    static Random random = new Random();

    static final int MAKS_PASIEN = 5;
    static final int MAKS_WAKTU = 120;

    static void pelayananGigi(int pasien) {
        int waktuPelayanan = random.nextInt(16) + 5;
        System.out.println("Pasien " + pasien + " selesai dari poli GIGI pada waktu " + waktuPelayanan);
    }

    static void pelayananTHT(int pasien) {
        int waktuPelayanan = random.nextInt(16) + 5;
        System.out.println("Pasien " + pasien + " selesai dari poli THT pada waktu " + waktuPelayanan);
    }

    static void kedatanganPasien() {
        int pasien = 0;
        int totalWaktu = 0;

        while (pasien < MAKS_PASIEN && totalWaktu < MAKS_WAKTU) {
            int waktuKedatangan = random.nextInt(11);
            totalWaktu += waktuKedatangan;

            try {
                Thread.sleep(waktuKedatangan * 1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            pasien++;
            System.out.println("Pasien " + pasien + " datang pada waktu " + totalWaktu);
            pelayananPasien(pasien);
        }

        System.out.println("Simulasi berhenti");
    }

    static void pelayananPasien(int pasien) {
        pelayananGigi(pasien);
        pelayananTHT(pasien);
    }

    public static void main(String[] args) {
        kedatanganPasien();
    }
}
