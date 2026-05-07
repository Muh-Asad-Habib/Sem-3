import java.util.Random;

public class BubblesortDescending {
    public static void main(String[] args) throws InterruptedException {

        int n = 6;
        int[] arr = new int[n];
        Random rand = new Random();

        for (int c = 0; c < n; c++) {
            arr[c] = rand.nextInt(100) + 1;
        }

        System.out.print("Array Awal (Random): [");
        for (int i = 0; i < arr.length; i++) {
            System.out.print(arr[i]);
            if (i < arr.length - 1) {
                System.out.print(", ");
            }
        }
        System.out.println("]");

        System.out.println("--- Memulai Simulasi Bubble Sort DESCENDING ---");

        for (int i = 0; i < n - 1; i++) {
            System.out.println("\n--- Putaran ke-" + (i + 1) + " ---");

            for (int j = 0; j < n - i - 1; j++) {

                System.out.print("   Membandingkan: index[" + j + "](" + arr[j] + ") < index[" + (j + 1) + "](" + arr[j + 1] + ")? ");

                if (arr[j] < arr[j + 1]) {
                    System.out.println("   -> Ya. TUKAR!");
                    int temp = arr[j];
                    arr[j] = arr[j + 1];
                    arr[j + 1] = temp;
                } else {
                    System.out.println("   -> Tidak. Lanjut.");
                }

                System.out.print("     -> Array saat ini: [");
                for (int k = 0; k < arr.length; k++) { // Pakai 'k' agar tidak bentrok
                    System.out.print(arr[k]);
                    if (k < arr.length - 1) {
                        System.out.print(", ");
                    }
                }
                System.out.println("]");

                Thread.sleep(500);
            }

        }

        System.out.println("\n-------------------------------------------");
        System.out.println("--- Proses Sorting Selesai ---");

        System.out.print("Output Akhir (Descending): [");
        for (int i = 0; i < arr.length; i++) {
            System.out.print(arr[i]);
            if (i < arr.length - 1) {
                System.out.print(", ");
            }
        }
        System.out.println("]");
    }
}