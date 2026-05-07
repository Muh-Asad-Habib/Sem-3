package Insertion_Sort;

import java.util.Scanner;
import java.util.Random;

public class InsertionSort {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Random random = new Random();

        System.out.print("Masukkan jumlah angka: ");
        int n = scanner.nextInt();
        int[] arr = new int[n];

        for (int i = 0; i < n; i++) {
            arr[i] = random.nextInt(100) + 1;
        }

        System.out.print("Array Awal: ");
        for (int i = 0; i < n; i++) {
            System.out.print(arr[i] + " ");
        }
        System.out.println("\n--------------------------------------------------");

        for (int i = n - 2; i >= 0; i--) {
            int key = arr[i];
            int j = i + 1;

            System.out.println("Proses untuk Key: " + key + " (di indeks asal " + i + "):");

            boolean adaGeser = false;

            while (j < n && arr[j] < key) {
                System.out.println("   -> Kondisi Terpenuhi (" + arr[j] + " < " + key + "): Geser angka " + arr[j] + " dari indeks " + j + " ke " + (j - 1));

                arr[j - 1] = arr[j];
                j++;
                adaGeser = true;
            }

            arr[j - 1] = key;

            if(adaGeser) {
                System.out.println("   => SISIPKAN Key " + key + " di posisi indeks " + (j - 1));
            } else {
                System.out.println("   => Posisi Tetap (Tidak ada angka di kanan yang lebih kecil)");
            }

            System.out.print("   Status Array: ");
            for (int k = 0; k < n; k++) {
                System.out.print(arr[k] + " ");
            }
            System.out.println("\n--------------------------------------------------");
        }

        System.out.println("Array setelah diurutkan (Final):");
        for (int i = 0; i < n; i++) {
            System.out.print(arr[i] + " ");
        }
        System.out.println();
    }
}