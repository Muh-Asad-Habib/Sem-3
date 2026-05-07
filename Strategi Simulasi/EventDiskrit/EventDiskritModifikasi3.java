package EventDiskrit;

import java.util.Random;

public class EventDiskritModifikasi3 {

    static Random random = new Random();

    static final int MAKS_PASIEN = 5;
    static final int MAKS_WAKTU = 60;

    static int akumulasiWaktuKedatangan = 0;
    static int akumulasiWaktuPelayanan = 0;

    static void pelayananGigi(int pasien) {
        int waktuPelayanan = random.nextInt(16) + 5;
        akumulasiWaktuPelayanan += waktuPelayanan;

        System.out.println(
                "Pasien " + pasien +
                        " selesai dari poli GIGI pada waktu " +
                        (akumulasiWaktuKedatangan + akumulasiWaktuPelayanan)
        );
    }

    static void pelayananTHT(int pasien) {
        int waktuPelayanan = random.nextInt(16) + 5;
        akumulasiWaktuPelayanan += waktuPelayanan;

        System.out.println(
                "Pasien " + pasien +
                        " selesai dari poli THT pada waktu " +
                        (akumulasiWaktuKedatangan + akumulasiWaktuPelayanan)
        );
    }

    static void kedatanganPasien() {
        int pasien = 0;

        while (pasien < MAKS_PASIEN &&
                (akumulasiWaktuKedatangan + akumulasiWaktuPelayanan) < MAKS_WAKTU) {

            int waktuKedatangan = random.nextInt(11);
            akumulasiWaktuKedatangan += waktuKedatangan;

            try {
                Thread.sleep(waktuKedatangan * 1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            pasien++;

            System.out.println(
                    "Pasien " + pasien +
                            " datang pada waktu " +
                            (akumulasiWaktuKedatangan + akumulasiWaktuPelayanan)
            );

            pelayananPasien(pasien);
        }

        System.out.println("\n=== HASIL AKUMULASI ===");
        System.out.println("Total Pasien Dilayani            : " + pasien);
        System.out.println("Total Akumulasi Waktu Kedatangan : " + akumulasiWaktuKedatangan);
        System.out.println("Total Akumulasi Waktu Pelayanan  : " + akumulasiWaktuPelayanan);
        System.out.println("Total Waktu Sistem               : " +
                (akumulasiWaktuKedatangan + akumulasiWaktuPelayanan));
    }

    static void pelayananPasien(int pasien) {
        if (random.nextBoolean()) {
            pelayananGigi(pasien);
        } else {
            pelayananTHT(pasien);
        }
    }

    public static void main(String[] args) {
        kedatanganPasien();
    }
}
