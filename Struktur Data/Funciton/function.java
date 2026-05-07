import java.util.Scanner;

public class function {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        String[] kodeBarang = { "A", "B", "C" };
        String[] namaBarang = { "Barang A", "Barang B", "Barang C" };
        double[] hargaBarang = { 100.0, 200.0, 300.0 };
        double[] diskonBarang = { 0.1, 0.0, 0.0 };

        int[] jumlahBeli = new int[kodeBarang.length];

        inputPesanan(input, kodeBarang, namaBarang, hargaBarang, jumlahBeli);

        double totalHarga = hitungTotalHarga(hargaBarang, jumlahBeli);
        double diskonTerbesar = hitungDiskonTerbesar(jumlahBeli, diskonBarang);
        double totalDiskon = hitungTotalDiskon(totalHarga, diskonTerbesar);
        double totalSetelahDiskon = totalHarga - totalDiskon;

        tampilkanTotal(totalHarga, totalDiskon, totalSetelahDiskon);

        double jumlahBayar = inputJumlahBayar(input);
        double kembalian = hitungKembalian(jumlahBayar, totalSetelahDiskon);
        tampilkanKembalian(kembalian);

        tampilkanAnalisisPembelian(jumlahBeli, hargaBarang, diskonTerbesar, namaBarang);
    }

    public static void tampilkanAnalisisPembelian(int[] jumlahBeli, double[] hargaBarang,
                                                  double diskonTerbesar, String[] namaBarang) {
        double maxBayar = -1.0;
        int idxMax = -1;

        double minBayar = Double.MAX_VALUE;
        int idxMin = -1;

        boolean adaBarang = false;

        for (int i = 0; i < jumlahBeli.length; i++) {
            if (jumlahBeli[i] > 0) {
                adaBarang = true;
                double totalPerItem = jumlahBeli[i] * hargaBarang[i] * (1.0 - diskonTerbesar);

                if (totalPerItem > maxBayar) {
                    maxBayar = totalPerItem;
                    idxMax = i;
                }

                if (totalPerItem < minBayar) {
                    minBayar = totalPerItem;
                    idxMin = i;
                }
            }
        }

        System.out.println("\n--- Analisis Barang (Tertinggi & Terendah) ---");
        if (adaBarang) {
            System.out.printf("1. Total Bayar Paling TINGGI: %s (Rp%.1f)\n", namaBarang[idxMax], maxBayar);
            System.out.printf("2. Total Bayar Paling RENDAH: %s (Rp%.1f)\n", namaBarang[idxMin], minBayar);
        } else {
            System.out.println("Tidak ada barang yang dibeli.");
        }
    }

    public static void tampilkanMenu(String[] kodeBarang, String[] namaBarang, double[] hargaBarang) {
        System.out.println("\n--- DAFTAR MENU BARANG ---");
        for (int i = 0; i < namaBarang.length; i++) {
            System.out.printf("[%s] %s - Rp%.1f\n", kodeBarang[i], namaBarang[i], hargaBarang[i]);
        }
    }

    public static void inputPesanan(Scanner input, String[] kodeBarang, String[] namaBarang,
                                    double[] hargaBarang, int[] jumlahBeli) {
        while (true) {
            tampilkanMenu(kodeBarang, namaBarang, hargaBarang);
            System.out.print("\nPilih Kode Barang (A/B/C) atau (X) untuk bayar: ");
            String pilihan = input.next().toUpperCase();

            if (pilihan.equals("X")) break;

            int indeks = -1;
            for (int i = 0; i < kodeBarang.length; i++) {
                if (kodeBarang[i].equals(pilihan)) {
                    indeks = i;
                    break;
                }
            }

            if (indeks != -1) {
                System.out.print("Masukkan jumlah " + namaBarang[indeks] + ": ");
                int qty = input.nextInt();
                if (qty >= 0) {
                    jumlahBeli[indeks] += qty;
                    System.out.println(qty + " " + namaBarang[indeks] + " ditambahkan.");
                }
            } else {
                System.out.println("Kode tidak ditemukan.");
            }
        }
    }

    public static double hitungTotalHarga(double[] hargaBarang, int[] jumlahBeli) {
        double totalHarga = 0.0;
        for (int i = 0; i < hargaBarang.length; i++) {
            totalHarga += jumlahBeli[i] * hargaBarang[i];
        }
        return totalHarga;
    }

    public static double hitungDiskonTerbesar(int[] jumlahBeli, double[] diskonBarang) {
        double diskonTerbesar = 0.0;
        for (int i = 0; i < jumlahBeli.length; i++) {
            if (jumlahBeli[i] >= 3 && diskonBarang[i] > diskonTerbesar) {
                diskonTerbesar = diskonBarang[i];
            }
        }
        return diskonTerbesar;
    }

    public static double hitungTotalDiskon(double totalHarga, double diskonTerbesar) {
        return totalHarga * diskonTerbesar;
    }

    public static void tampilkanTotal(double totalHarga, double totalDiskon, double totalSetelahDiskon) {
        System.out.println("\n--- Rincian Pembayaran ---");
        System.out.println("Total Harga: " + totalHarga);
        System.out.println("Total Diskon: " + totalDiskon);
        System.out.println("Total Harga Setelah Diskon: " + totalSetelahDiskon);
    }

    public static double inputJumlahBayar(Scanner input) {
        System.out.print("\nJumlah Uang Bayar: ");
        return input.nextDouble();
    }

    public static double hitungKembalian(double jumlahBayar, double totalSetelahDiskon) {
        return jumlahBayar - totalSetelahDiskon;
    }

    public static void tampilkanKembalian(double kembalian) {
        System.out.println("Kembalian: " + kembalian);
    }
}