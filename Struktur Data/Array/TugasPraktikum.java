package Array;

import java.util.Scanner;

public class TugasPraktikum {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        System.out.print("Masukkan Jumlah Koefisien : ");
        int n = input.nextInt();

        System.out.print("Masukkan Jumlah Pangkat   : ");
        int jPangkat = input.nextInt();

        System.out.print("Masukkan Jumlah konstanta : ");
        int m = input.nextInt();

        int jumOp = (n + m) - 1;
        if (jumOp < 0) {
            jumOp = 0;
        }

        System.out.println("Jumlah operator adalah " + jumOp + " (Otomatis)");

        int[] koefisien = new int[n];
        int[] pangkat = new int[n];
        int[] konstanta = new int[m];
        String[] operator = new String[jumOp];

        for (int i = 0; i < n; i++) {
            System.out.print("Masukkan Koefisien " + (i + 1) + " : ");
            koefisien[i] = input.nextInt();

            System.out.print("Masukkan Pangkat " + (i + 1) + "   : ");
            pangkat[i] = input.nextInt();
        }

        for (int i = 0; i < m; i++) {
            System.out.print("Masukkan konstanta " + (i + 1) + " : ");
            konstanta[i] = input.nextInt();
        }

        for (int i = 0; i < jumOp; i++) {
            System.out.print("Masukkan Operator " + (i + 1) + "  : ");
            operator[i] = input.next();
        }

        System.out.print("Persamaannya adalah : ");
        for (int i = 0; i < n; i++) {
            System.out.print(koefisien[i] + "X^" + pangkat[i]);

            if (i < jumOp) {
                System.out.print(operator[i]);
            }
        }
        for (int i = 0; i < m; i++) {
            System.out.print(konstanta[i]);
        }
        System.out.println();

        System.out.print("maka turunannya adalah : ");
        for (int i = 0; i < n; i++) {
            int turunKoef = koefisien[i] * pangkat[i];
            int turunPangkat = pangkat[i] - 1;

            if (turunKoef != 0) {
                System.out.print(turunKoef + "X");
                if (turunPangkat > 1) {
                    System.out.print("^" + turunPangkat);
                }
            }
        }
        System.out.println();

        System.out.print("Maka Integralnya adalah : ");
        for (int i = 0; i < n; i++) {
            int pembilang = 1;
            int penyebut = pangkat[i];
            int intPangkat = pangkat[i] + 1;
            System.out.print(pembilang + "/" + penyebut + "X^" + intPangkat);

            if (i < jumOp) {
                System.out.print(operator[i]);
            }
        }
        for (int i = 0; i < m; i++) {
            System.out.print(konstanta[i] + "X");
        }
        System.out.println("+C");
    }
}