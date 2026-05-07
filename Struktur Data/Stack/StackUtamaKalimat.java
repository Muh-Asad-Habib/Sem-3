package Stack;

import java.util.Scanner;

public class StackUtamaKalimat {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        StackKalimat tumpuk = new StackKalimat();

        System.out.println("=== Program Pembalik Kalimat (Per Kata) ===");
        System.out.print("Masukkan Kalimat: ");

        String input = scanner.nextLine();

        String[] kata = input.split(" ");

        for (int i = 0; i < kata.length; i++) {
            tumpuk.push(kata[i]);
        }

        System.out.println("\n=== Hasil Pembalikan ===");

        while (!tumpuk.isEmpty()) {
            System.out.print(tumpuk.pop() + " ");
        }

        System.out.println();
    }
}