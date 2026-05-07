package ClassAndObject.TV;
import java.util.Scanner;

public class ClassUtama {

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        ClassTV RemoteTV = new ClassTV();

        int pilihan = 0;
        int nilai_input = 0;

        do {
            System.out.println("\n===========================");
            RemoteTV.menu();
            System.out.println("0. Keluar");
            System.out.println("===========================");
            System.out.print("Pilih Menu: ");

            pilihan = input.nextInt();

            if (pilihan == 1)
            {
                System.out.print("Masukkan Nomor Channel: ");
                nilai_input = input.nextInt();
                RemoteTV.ganti_channel(nilai_input);
            }
            else if (pilihan == 2)
            {
                System.out.print("Tambah suara berapa? ");
                nilai_input = input.nextInt();
                RemoteTV.tambah_suara(nilai_input);
            }
            else if (pilihan == 3)
            {
                System.out.print("Kurang suara berapa? ");
                nilai_input = input.nextInt();
                RemoteTV.kurang_suara(nilai_input);
            }
            else if (pilihan == 4)
            {
                System.out.print("Tambah terang berapa? ");
                nilai_input = input.nextInt();
                RemoteTV.tambah_terang(nilai_input);
            }
            else if (pilihan == 5)
            {
                System.out.print("Kurang terang berapa? ");
                nilai_input = input.nextInt();
                RemoteTV.kurang_terang(nilai_input);
            }
            else if (pilihan == 6)
            {
                RemoteTV.tampil_daftar_channel();
            }
            else if (pilihan == 7)
            {
                System.out.println("Pilih: 1.TV, 2.HDMI 1, 3.HDMI 2, 4.AV");
                System.out.print("Kode Input: ");
                nilai_input = input.nextInt();
                RemoteTV.ganti_input_source(nilai_input);
            }
            else if (pilihan == 8)
            {
                System.out.println("Pilih: 1.16:9, 2.4:3, 3.Zoom");
                System.out.print("Kode Ratio: ");
                nilai_input = input.nextInt();
                RemoteTV.ganti_ratio(nilai_input);
            }
            else if (pilihan == 9)
            {
                RemoteTV.setting_channel_random();
            }
            else if (pilihan == 0)
            {
                System.out.println("TV Mati.");
            }
            else
            {
                System.out.println("Menu tidak ada.");
            }

        } while (pilihan != 0);
    }
}