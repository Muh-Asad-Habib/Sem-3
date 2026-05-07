package EventDiskrit;

import java.util.Random;

public class EventDiskritModifikasi4 {

    static Random random = new Random();

    static final int MAKS_PASIEN = 5;
    static final int MAKS_WAKTU = 60;

    static int akumulasiWaktuKedatangan = 0;
    static int akumulasiWaktuPelayanan = 0;
    static int akumulasiWaktuTunggu = 0;

    static int waktuSistemKosong = 0;

    static int jumlahPasienGigi = 0;
    static int jumlahPasienTHT = 0;

    static void pelayananGigi(int pasien, int waktuDatang) {
        jumlahPasienGigi++;

        int waktuPelayanan = random.nextInt(16) + 5;

        int waktuMulai = Math.max(waktuDatang, waktuSistemKosong);
        int waktuTunggu = waktuMulai - waktuDatang;

        akumulasiWaktuTunggu += waktuTunggu;
        akumulasiWaktuPelayanan += waktuPelayanan;

        waktuSistemKosong = waktuMulai + waktuPelayanan;

        System.out.println(
                "Pasien " + pasien +
                        " ke poli GIGI | Tunggu: " + waktuTunggu +
                        " | Selesai pada waktu " + waktuSistemKosong
        );
    }

    static void pelayananTHT(int pasien, int waktuDatang) {
        jumlahPasienTHT++;

        int waktuPelayanan = random.nextInt(16) + 5;

        int waktuMulai = Math.max(waktuDatang, waktuSistemKosong);
        int waktuTunggu = waktuMulai - waktuDatang;

        akumulasiWaktuTunggu += waktuTunggu;
        akumulasiWaktuPelayanan += waktuPelayanan;

        waktuSistemKosong = waktuMulai + waktuPelayanan;

        System.out.println(
                "Pasien " + pasien +
                        " ke poli THT | Tunggu: " + waktuTunggu +
                        " | Selesai pada waktu " + waktuSistemKosong
        );
    }

    static void kedatanganPasien() {
        int pasien = 0;

        while (pasien < MAKS_PASIEN &&
                waktuSistemKosong < MAKS_WAKTU) {

            int waktuKedatangan = random.nextInt(11);
            akumulasiWaktuKedatangan += waktuKedatangan;

            try {
                Thread.sleep(waktuKedatangan * 1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            pasien++;

            int waktuDatang = akumulasiWaktuKedatangan;

            System.out.println(
                    "\nPasien " + pasien +
                            " datang pada waktu " + waktuDatang
            );

            pelayananPasien(pasien, waktuDatang);
        }

        System.out.println("\n=== HASIL SIMULASI ANTRIAN ===");
        System.out.println("Total Pasien Dilayani        : " + pasien);
        System.out.println("Pasien Poli GIGI             : " + jumlahPasienGigi);
        System.out.println("Pasien Poli THT              : " + jumlahPasienTHT);
        System.out.println("Total Waktu Kedatangan       : " + akumulasiWaktuKedatangan);
        System.out.println("Total Waktu Pelayanan        : " + akumulasiWaktuPelayanan);
        System.out.println("Total Waktu Tunggu           : " + akumulasiWaktuTunggu);
        System.out.println("Waktu Sistem Berakhir        : " + waktuSistemKosong);
    }

    static void pelayananPasien(int pasien, int waktuDatang) {
        if (random.nextBoolean()) {
            pelayananGigi(pasien, waktuDatang);
        } else {
            pelayananTHT(pasien, waktuDatang);
        }
    }

    public static void main(String[] args) {
        kedatanganPasien();
    }
}
