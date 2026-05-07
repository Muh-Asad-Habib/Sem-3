package MonteCarlo;

import java.util.Random;

public class MonteCarlo {

    public static void main(String[] args) {

        int[][] dataHistoris = {
                {4, 5},
                {5, 10},
                {6, 15},
                {7, 30},
                {8, 25},
                {9, 15}
        };

        int totalFrekuensi = hitungTotalFrekuensi(dataHistoris);

        System.out.println("Data Historis Permintaan:");
        delay();
        for (int[] data : dataHistoris) {
            System.out.println("Permintaan " + data[0] + " unit = " + data[1] + " kali");
            delay();
        }

        System.out.println("\nDistribusi Densitas:");
        delay();
        double[][] distribusiDensitas =
                hitungDistribusiDensitas(dataHistoris, totalFrekuensi);
        for (double[] densitas : distribusiDensitas) {
            System.out.println("Permintaan " + (int) densitas[0] + " unit = " + densitas[1]);
            delay();
        }

        System.out.println("\nKumulatif Distribusi Densitas:");
        delay();
        double[][] kumulatifDistribusi =
                hitungKumulatifDistribusi(distribusiDensitas);
        for (double[] kumulatif : kumulatifDistribusi) {
            System.out.println("Permintaan " + (int) kumulatif[0] + " unit = " + kumulatif[1]);
            delay();
        }

        Random random = new Random();
        int jumlahHari = 10;
        int totalPenjualanSimulasi = 0;

        System.out.println("\nSimulasi Prediksi Penjualan 10 Hari Ke Depan:");
        delay();
        for (int hari = 1; hari <= jumlahHari; hari++) {
            double nilaiRandom = random.nextDouble();
            int permintaan =
                    seleksiPermintaanBerbasisRandom(kumulatifDistribusi, nilaiRandom);

            totalPenjualanSimulasi += permintaan;

            System.out.println(
                    "Hari ke-" + hari +
                            " | Nilai Random = " + nilaiRandom +
                            " | Prediksi Penjualan = " + permintaan + " unit"
            );
            delay();
        }

        double rataRataPenjualan =
                (double) totalPenjualanSimulasi / jumlahHari;

        System.out.println("\nRata-rata Penjualan per Hari = "
                + rataRataPenjualan + " unit");
    }

    public static void delay() {
        try {
            Thread.sleep(1000); // delay 1 detik
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public static int hitungTotalFrekuensi(int[][] dataHistoris) {
        int total = 0;
        for (int[] data : dataHistoris) {
            total += data[1];
        }
        return total;
    }

    public static double[][] hitungDistribusiDensitas(int[][] dataHistoris, int totalFrekuensi) {
        double[][] distribusiDensitas = new double[dataHistoris.length][2];
        for (int i = 0; i < dataHistoris.length; i++) {
            distribusiDensitas[i][0] = dataHistoris[i][0];
            distribusiDensitas[i][1] =
                    (double) dataHistoris[i][1] / totalFrekuensi;
        }
        return distribusiDensitas;
    }

    public static double[][] hitungKumulatifDistribusi(double[][] distribusiDensitas) {
        double[][] kumulatifDistribusi =
                new double[distribusiDensitas.length][2];
        double kumulatif = 0;
        for (int i = 0; i < distribusiDensitas.length; i++) {
            kumulatif += distribusiDensitas[i][1];
            kumulatifDistribusi[i][0] = distribusiDensitas[i][0];
            kumulatifDistribusi[i][1] = kumulatif;
        }
        return kumulatifDistribusi;
    }

    public static int seleksiPermintaanBerbasisRandom(
            double[][] kumulatifDistribusi, double nilaiRandom) {
        for (double[] data : kumulatifDistribusi) {
            if (nilaiRandom <= data[1]) {
                return (int) data[0];
            }
        }
        return (int) kumulatifDistribusi[kumulatifDistribusi.length - 1][0];
    }
}