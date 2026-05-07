package LinkList;

import java.util.Scanner;

public class NilaiHurufMahasiswa {
    static Scanner input = new Scanner(System.in);
    static ListMahasiswa list = new ListMahasiswa();

    public static void main(String[] args) {
        while (true) {
            System.out.println("\nMENU UTAMA LINKED LIST");
            System.out.println("1. Sisip Depan");
            System.out.println("2. Sisip Belakang");
            System.out.println("3. Sisip Tengah");
            System.out.println("4. Hapus Node berdasarkan Posisi");
            System.out.println("5. Urutkan Data");
            System.out.println("6. Keluar");
            System.out.print("Pilihan: ");
            int menu = input.nextInt();
            input.nextLine();

            if (menu >= 1 && menu <= 3) {
                Mahasiswa mhs = inputData();
                if (menu == 1) {
                    list.sisipDepan(mhs);
                } else if (menu == 2) {
                    list.sisipBelakang(mhs);
                } else if (menu == 3) {
                    System.out.print("Sisip di posisi ke: ");
                    int pos = input.nextInt();
                    list.sisipTengah(mhs, pos);
                }
                System.out.println("Data berhasil disimpan.");
            } else if (menu == 4) {
                System.out.print("Hapus data di posisi ke: ");
                int pos = input.nextInt();
                list.hapusPosisi(pos);
                System.out.println("Data berhasil dihapus.");
            } else if (menu == 5) {
                System.out.println("1. Ascending (A-E)");
                System.out.println("2. Descending (E-A)");
                System.out.print("Pilih: ");
                int sortMode = input.nextInt();
                list.urutkanList(sortMode == 1);
                System.out.println("Data berhasil diurutkan.");
            } else if (menu == 6) {
                System.out.println("Program Selesai.");
                break;
            } else {
                System.out.println("Pilihan tidak valid.");
            }
            list.tampil();
        }
    }

    static Mahasiswa inputData() {
        System.out.print("NIM: "); String nim = input.nextLine();
        System.out.print("Nama: "); String nama = input.nextLine();
        System.out.print("Jurusan: "); String jur = input.nextLine();
        System.out.print("Nilai (A-E): "); char nilai = input.next().toUpperCase().charAt(0);
        return new Mahasiswa(nim, nama, jur, nilai);
    }
}