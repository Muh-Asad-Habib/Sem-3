import java.util.Scanner;

public class SegitigaPascal {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        System.out.print("Masukkan tinggi segitiga Pascal: ");
        int tinggi = input.nextInt();

        int[][] segitiga = new int[tinggi][];

        for (int i = 0; i < tinggi; i++) {
            segitiga[i] = new int[i + 1];

            segitiga[i][0] = 1;
            segitiga[i][i] = 1;

            for (int j = 1; j < i; j++) {
                segitiga[i][j] = segitiga[i - 1][j - 1] + segitiga[i - 1][j];
            }
        }

        System.out.println("Hasil Segitiga Pascal:");
        for (int i = 0; i < tinggi; i++) {
            for (int k = 0; k < tinggi - i; k++) {
                System.out.print(" ");
            }
            for (int j = 0; j <= i; j++) {
                System.out.printf("%4d", segitiga[i][j]);
            }
            System.out.println();
        }
    }
}