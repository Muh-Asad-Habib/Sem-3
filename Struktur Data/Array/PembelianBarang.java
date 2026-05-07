import java.util.Scanner;

public class PembelianBarang {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        String[] kodeBarang = {"A", "B", "C"};
        String[] namaBarang = {"Barang A (Diskon 10% jika >= 3)", "Barang B (Diskon 5% jika >= 2)", "Barang C (Diskon 20% jika >= 5)"};
        double[] hargaBarang = {100.0, 200.0, 300.0};

        double[] diskonBarang = {0.1, 0.05, 0.20};
        int[] syaratDiskon = {3, 2, 5};

        int[] jumlahBeli = new int[kodeBarang.length];

        System.out.println("--- SELAMAT DATANG DI TOKO ---");
        while (true) {
            System.out.println("\nDaftar Barang:");
            for (int i = 0; i < namaBarang.length; i++) {
                System.out.printf("%d. [%s] %s - Rp%.1f\n", (i + 1), kodeBarang[i], namaBarang[i], hargaBarang[i]);
            }
            System.out.print("\nPilih Kode Barang (A/B/C) atau (X) untuk bayar: ");
            String pilihan = input.next().toUpperCase();

            if (pilihan.equals("X")) {
                break;
            }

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
                    jumlahBeli[indeks] += qty; // Tambahkan ke jumlah yang sudah ada
                    System.out.println(qty + " " + namaBarang[indeks] + " ditambahkan ke keranjang.");
                } else {
                    System.out.println("Jumlah tidak valid.");
                }
            } else {
                System.out.println("Kode barang tidak ditemukan. Silakan coba lagi.");
            }
        }

        System.out.println("\n--- Menghitung Total Belanja ---");

        double totalHarga = 0.0;
        double totalDiskon = 0.0;
        double[] hargaSetelahDiskonPerItem = new double[kodeBarang.length];

        for (int i = 0; i < kodeBarang.length; i++) {
            if (jumlahBeli[i] > 0) {
                double hargaAsliItem = jumlahBeli[i] * hargaBarang[i];
                double diskonDapat = 0.0;

                if (jumlahBeli[i] >= syaratDiskon[i]) {
                    diskonDapat = hargaAsliItem * diskonBarang[i];
                }

                hargaSetelahDiskonPerItem[i] = hargaAsliItem - diskonDapat;
                totalHarga += hargaAsliItem;
                totalDiskon += diskonDapat;
            }
        }

        double totalSetelahDiskon = totalHarga - totalDiskon;

        System.out.println("Total Harga: " + totalHarga);
        System.out.println("Total Diskon: " + totalDiskon);
        System.out.println("Total Harga Setelah Diskon: " + totalSetelahDiskon);

        System.out.print("\nJumlah Uang Bayar: ");
        double jumlahBayar = input.nextDouble();

        double kembalian = jumlahBayar - totalSetelahDiskon;
        System.out.println("Kembalian: " + kembalian);

        double minJumlahBayar = 0.0;
        int indeksBarangTerendah = -1;

        for (int i = 0; i < kodeBarang.length; i++) {
            if (jumlahBeli[i] > 0) {
                if (indeksBarangTerendah == -1 || hargaSetelahDiskonPerItem[i] < minJumlahBayar) {
                    minJumlahBayar = hargaSetelahDiskonPerItem[i];
                    indeksBarangTerendah = i;
                }
            }
        }

        System.out.println("\n--- Analisis Pembelian ---");
        if (indeksBarangTerendah != -1) {
            System.out.println("Barang dengan Jumlah Bayar Terendah: " +
                    namaBarang[indeksBarangTerendah]);
            System.out.println("Jumlah Bayar: " + minJumlahBayar);
        } else {
            System.out.println("Tidak ada barang yang dibeli.");
        }
    }
}