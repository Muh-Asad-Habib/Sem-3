package Greedy;

import java.util.Random;

public class Greedy_Pecahan {

    public static void main(String[] args) {
        int[] pecahan = {100000, 50000, 20000, 10000, 5000, 2000, 1000, 500, 100};

        Random random = new Random();

        int Jumlah = (random.nextInt(50000) + 1) * 100;

        System.out.println("=== SIMULASI PENGHITUNGAN PECAHAN UANG ===");
        System.out.println("Sedang membangkitkan nominal acak...");

        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("Jumlah Uang yang akan dihitung : Rp " + Jumlah);
        System.out.println("----------------------------------------------");
        System.out.println("Mulai memproses pecahan...");
        System.out.println("");

        for (int i = 0; i < pecahan.length; i++) {
            if (Jumlah >= pecahan[i]) {
                int n = Jumlah / pecahan[i];
                Jumlah %= pecahan[i];

                try {
                    Thread.sleep(800);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                System.out.println(">> Ditemukan Pecahan " + pecahan[i] + " \tsebanyak " + n + " lembar/keping.");
            }
        }

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("");
        System.out.println("----------------------------------------------");
        System.out.println("Perhitungan Selesai.");
    }
}