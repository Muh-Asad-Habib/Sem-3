import java.util.Scanner;
import java.util.Random;

public class SelectionSortAscending {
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

        for (int i = n - 1; i > 0; i--) {
            int maxIdx = i;

            System.out.println("Proses untuk posisi indeks ke-" + i + " (Nilai saat ini: " + arr[i] + "):");

            for (int j = i - 1; j >= 0; j--) {
                if (arr[j] > arr[maxIdx]) {
                    System.out.println("   -> Ditemukan kandidat Max baru: " + arr[j] + " (di indeks " + j + ") > " + arr[maxIdx]);
                    maxIdx = j;
                }
            }

            if (maxIdx != i) {
                System.out.println("   => TUKAR posisi: Angka " + arr[maxIdx] + " ditukar dengan " + arr[i]);
                int temp = arr[maxIdx];
                arr[maxIdx] = arr[i];
                arr[i] = temp;
            } else {
                System.out.println("   => TIDAK ADA TUKAR (Posisi " + i + " sudah paling besar)");
            }

            System.out.print("   Status Array: ");
            for (int k = 0; k < n; k++) {
                System.out.print(arr[k] + " ");
            }
            System.out.println("\n--------------------------------------------------");
        }

        System.out.println("Array setelah diurutkan:");
        for (int i = 0; i < n; i++) {
            System.out.print(arr[i] + " ");
        }
        System.out.println();
    }
}