package Stack;

import java.util.Random;
import java.util.Scanner;

public class StackUtama {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Stack tumpuk = new Stack();

        System.out.print("Masukkan Kalimat/Kata: ");
        String input = scanner.nextLine();

        for (int i = 0; i < input.length(); i++) {
            tumpuk.push(input.charAt(i));
        }

        System.out.print("Isi Stack Awal : ");
        tumpuk.tampil();
        System.out.println();

        tumpuk.pop();
        tumpuk.tampil();
        System.out.println();

        tumpuk.pop();
        tumpuk.tampil();
        System.out.println();

        tumpuk.pop();
        tumpuk.tampil();
        System.out.println();

        for (int i = 0; i < 5; i++) {
            tumpuk.pop();
        }

        tumpuk.tampil();
        System.out.println();

        char n[] = new char[20];
        Random nilai = new Random();

        for (int i = 0; i < 5; i++) {
            n[i] = (char) ('A' + nilai.nextInt(26));
        }

        System.out.print("Isi Array n : ");
        for (int j = 0; j < 5; j++) {
            System.out.print(n[j] + " ");
        }

        for (int i = 0; i < 5; i++) {
            tumpuk.push(n[i]);
        }

        System.out.println();
        System.out.print("Isi Tumpukan Stack : ");
        tumpuk.tampil();
    }
}