import java.util.Scanner;

public class function2 {
    public static int faktorial(int a) {
        int hasil = 1;
        for (int i = 1; i <= a; i++) {
            hasil *= i;
        }
        return hasil;
    }

    public static void main(String args[]) {
        Scanner input = new Scanner(System.in);

        System.out.println("--- Program Tabel Kombinasi & Permutasi ---");

        System.out.print("Masukkan jumlah elemen (n): ");
        int jumlahData = input.nextInt();

        String[] dataN = new String[jumlahData];

        System.out.println("Masukkan huruf satu per satu:");
        for (int i = 0; i < jumlahData; i++) {
            System.out.print("Data ke-" + (i + 1) + ": ");
            dataN[i] = input.next();
        }

        System.out.print("\nMasukkan nilai k (jumlah yang diambil): ");
        int k = input.nextInt();

        int n = dataN.length;

        if (k > n) {
            System.out.println("Error: Nilai k tidak boleh lebih besar dari n.");
        } else {

            if (k == 2) {

                System.out.println("\n--- Tabel Kombinasi ---");
                for (int i = 0; i < n; i++) {
                    for (int j = i + 1; j < n; j++) {
                        System.out.printf("| %s | %s |\n", dataN[i], dataN[j]);
                    }
                }

                System.out.println("\n--- Tabel Permutasi ---");
                for (int i = 0; i < n; i++) {
                    for (int j = 0; j < n; j++) {
                        if (i != j) {
                            System.out.printf("| %s | %s |\n", dataN[i], dataN[j]);
                        }
                    }
                }

            } else {
                System.out.println("\n(Tabel hanya tersedia untuk k = 2)");
            }
        }
    }
}