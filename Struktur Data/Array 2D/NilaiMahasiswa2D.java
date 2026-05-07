import java.util.Scanner;

public class NilaiMahasiswa2D {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        System.out.print("Jumlah mahasiswa: ");
        int jumlahMahasiswa = input.nextInt();

        System.out.print("Jumlah mata kuliah: ");
        int jumlahMataKuliah = input.nextInt();

        String[] namaMhs = new String[jumlahMahasiswa];
        String[][] mataKuliah = new String[jumlahMahasiswa][jumlahMataKuliah];
        double[][] nilaiAkhir = new double[jumlahMahasiswa][jumlahMataKuliah];
        String[][] nilaiHuruf = new String[jumlahMahasiswa][jumlahMataKuliah];

        double[] totalNilaiAkhir = new double[jumlahMahasiswa];
        double[] maxNilaiPerMhs = new double[jumlahMahasiswa];
        double[] minNilaiPerMhs = new double[jumlahMahasiswa];
        String[] matkulMaxPerMhs = new String[jumlahMahasiswa];
        String[] matkulMinPerMhs = new String[jumlahMahasiswa];

        for (int i = 0; i < jumlahMahasiswa; i++) {
            System.out.println("\nData Mahasiswa ke-" + (i + 1));
            System.out.print("Nama Mahasiswa: ");
            namaMhs[i] = input.next();

            totalNilaiAkhir[i] = 0;

            for (int j = 0; j < jumlahMataKuliah; j++) {
                System.out.print("  Nama Mata Kuliah: ");
                mataKuliah[i][j] = input.next();

                System.out.print("  Nilai Absen: ");
                double absen = input.nextDouble();
                System.out.print("  Nilai Tugas: ");
                double tugas = input.nextDouble();
                System.out.print("  Nilai Mid: ");
                double mid = input.nextDouble();
                System.out.print("  Nilai Final: ");
                double finaL = input.nextDouble();

                nilaiAkhir[i][j] = (0.1 * absen) + (0.2 * tugas) + (0.3 * mid) + (0.4 * finaL);

                if (nilaiAkhir[i][j] >= 85) nilaiHuruf[i][j] = "A";
                else if (nilaiAkhir[i][j] >= 75) nilaiHuruf[i][j] = "B";
                else if (nilaiAkhir[i][j] >= 65) nilaiHuruf[i][j] = "C";
                else if (nilaiAkhir[i][j] >= 50) nilaiHuruf[i][j] = "D";
                else nilaiHuruf[i][j] = "E";

                totalNilaiAkhir[i] += nilaiAkhir[i][j];

                if (j == 0) {
                    maxNilaiPerMhs[i] = nilaiAkhir[i][j];
                    minNilaiPerMhs[i] = nilaiAkhir[i][j];
                    matkulMaxPerMhs[i] = mataKuliah[i][j];
                    matkulMinPerMhs[i] = mataKuliah[i][j];
                } else {
                    if (nilaiAkhir[i][j] > maxNilaiPerMhs[i]) {
                        maxNilaiPerMhs[i] = nilaiAkhir[i][j];
                        matkulMaxPerMhs[i] = mataKuliah[i][j];
                    }
                    if (nilaiAkhir[i][j] < minNilaiPerMhs[i]) {
                        minNilaiPerMhs[i] = nilaiAkhir[i][j];
                        matkulMinPerMhs[i] = mataKuliah[i][j];
                    }
                }
            }
        }

        System.out.println("\n\nDaftar Nilai Mahasiswa");
        System.out.println("-----------------------------------------------------------------");
        System.out.printf("%-15s | %-15s | %-11s | %-11s\n", "Mahasiswa", "Nama MK", "Nilai Akhir", "Nilai Huruf");
        System.out.println("-----------------------------------------------------------------");

        for (int i = 0; i < jumlahMahasiswa; i++) {
            for (int j = 0; j < jumlahMataKuliah; j++) {
                System.out.printf("%-15s | %-15s | %-11s | %-11s\n",
                        namaMhs[i], mataKuliah[i][j], nilaiAkhir[i][j], nilaiHuruf[i][j]);
            }
        }
        System.out.println("-----------------------------------------------------------------");
        for (int i = 0; i < jumlahMahasiswa; i++) {
            System.out.println("Nilai Tertinggi untuk " + namaMhs[i] + " : " + maxNilaiPerMhs[i]);
        }

        System.out.println("\n\n---------------------------------------------------------");
        System.out.println("Nilai Tertinggi dan Terendah Per Mahasiswa:");
        System.out.println("---------------------------------------------------------");

        for (int i = 0; i < jumlahMahasiswa; i++) {
            System.out.println("Mahasiswa " + namaMhs[i] + ":");
            System.out.println("  Nilai Tertinggi: " + matkulMaxPerMhs[i] + " = " + maxNilaiPerMhs[i]);
            System.out.println("  Nilai Terendah : " + matkulMinPerMhs[i] + " = " + minNilaiPerMhs[i]);
        }

        System.out.println("\n---------------------------------------------------------");
        System.out.println("Akumulasi Nilai Akhir Per Mahasiswa:");
        System.out.println("---------------------------------------------------------");

        for (int i = 0; i < jumlahMahasiswa; i++) {
            System.out.println("Mahasiswa " + namaMhs[i] + ": " + totalNilaiAkhir[i]);
        }

        int indexTertinggi = 0;
        int indexTerendah = 0;
        double maxAkumulasi = totalNilaiAkhir[0];
        double minAkumulasi = totalNilaiAkhir[0];

        for (int i = 1; i < jumlahMahasiswa; i++) {
            if (totalNilaiAkhir[i] > maxAkumulasi) {
                maxAkumulasi = totalNilaiAkhir[i];
                indexTertinggi = i;
            }
            if (totalNilaiAkhir[i] < minAkumulasi) {
                minAkumulasi = totalNilaiAkhir[i];
                indexTerendah = i;
            }
        }

        System.out.println("\n---------------------------------------------------------");
        System.out.println("Akumulasi Nilai Tertinggi dan Terendah:");
        System.out.println("---------------------------------------------------------");

        System.out.println("Akumulasi Nilai Tertinggi: " + namaMhs[indexTertinggi] +
                " dengan nilai " + maxAkumulasi);
        System.out.println("Akumulasi Nilai Terendah : " + namaMhs[indexTerendah] +
                " dengan nilai " + minAkumulasi);
        System.out.println("---------------------------------------------------------");
    }
}