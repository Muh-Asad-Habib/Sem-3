import java.util.Scanner;

public class JarakWilayah {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        String[] wilayah = {"Wilayah A", "Wilayah B", "Wilayah C", "Wilayah D"};
        double[][] koordinat = {
                {1.0, 2.0},
                {3.0, 4.0},
                {5.0, 6.0},
                {7.0, 8.0}
        };

        int jumlahWilayah = wilayah.length;

        System.out.println("Daftar Wilayah:");
        for (int i = 0; i < jumlahWilayah; i++) {
            System.out.println(i + ". " + wilayah[i] + " (" + koordinat[i][0] + ", " + koordinat[i][1] + ")");
        }

        System.out.print("Nomor wilayah pertama: ");
        int wilayahPertama = input.nextInt();

        System.out.print("Nomor wilayah kedua: ");
        int wilayahKedua = input.nextInt();

        if (wilayahPertama < 0 || wilayahPertama >= jumlahWilayah ||
                wilayahKedua < 0 || wilayahKedua >= jumlahWilayah) {
            System.out.println("Wilayah tidak valid");
        } else {
            double deltaX = koordinat[wilayahKedua][0] - koordinat[wilayahPertama][0];
            double deltaY = koordinat[wilayahKedua][1] - koordinat[wilayahPertama][1];

            double jarak = Math.sqrt((deltaX * deltaX) + (deltaY * deltaY));

            System.out.println("Jarak antara " + wilayah[wilayahPertama] +
                    " dan " + wilayah[wilayahKedua] + " adalah " + jarak);
        }
    }
}