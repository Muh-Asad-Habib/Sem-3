import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;

public class HitungGajiPegawaiArray {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        String[] departemen = {"IT", "Keuangan", "Produksi"};
        String[] jabatan = {"Staff", "Supervisor", "Manager"};
        double[] gajiPokok = {3000, 5000, 8000};
        double[] tunjanganKeluarga = {1000, 1500, 2000};
        double pajak = 0.02;
        double[] tunjanganAnak = {500, 600, 700};

        List<String> namaKaryawan = new ArrayList<>();
        List<Integer> pilihanDepartemen = new ArrayList<>();
        List<Integer> pilihanJabatan = new ArrayList<>();
        List<Integer> pilihanStatus = new ArrayList<>();
        List<Integer> jumlahAnak = new ArrayList<>();
        List<Double> totalGaji = new ArrayList<>();

        int karyawanKe = 0;

        do {

            System.out.println("Data Karyawan ke-" + (karyawanKe + 1));

            System.out.println("Pilih Departemen:");
            for (int i = 0; i < departemen.length; i++) {
                System.out.println((i + 1) + ". " + departemen[i]);
            }
            System.out.print("Pilihan Departemen: ");
            pilihanDepartemen.add(input.nextInt() - 1);

            System.out.println("Pilih Jabatan:");
            for (int i = 0; i < jabatan.length; i++) {
                System.out.println((i + 1) + ". " + jabatan[i]);
            }
            System.out.print("Pilihan Jabatan: ");
            pilihanJabatan.add(input.nextInt() - 1);
            System.out.println("Pilih Status Pernikahan:");
            System.out.println("1. Belum Menikah");
            System.out.println("2. Menikah");
            System.out.println("3. Duda/Janda");
            System.out.print("Pilihan Status Pernikahan: ");
            int status = input.nextInt();
            pilihanStatus.add(status);

            double tunjanganKeluargaPegawai = 0.0;
            double tunjanganAnakPegawai = 0.0;

            int jabIndex = pilihanJabatan.get(karyawanKe);

            if (status == 2) {
                System.out.print("Jumlah Anak: ");
                int anak = input.nextInt();
                jumlahAnak.add(anak);
                if (anak > 0 && anak <= 3) {
                    tunjanganKeluargaPegawai = tunjanganKeluarga[jabIndex];
                    tunjanganAnakPegawai = tunjanganAnak[jabIndex] * anak;
                } else if (anak > 3) {
                    tunjanganKeluargaPegawai = tunjanganKeluarga[jabIndex];
                }
            } else if (status == 3) {
                tunjanganKeluargaPegawai = tunjanganKeluarga[jabIndex];
                jumlahAnak.add(0);
            } else {
                jumlahAnak.add(0);
            }

            double gaji = gajiPokok[jabIndex] + tunjanganKeluargaPegawai + tunjanganAnakPegawai;
            double pajakPegawai = gaji * pajak;
            gaji -= pajakPegawai;

            totalGaji.add(gaji);

            System.out.println("Total Gaji Karyawan ke-" + (karyawanKe + 1) + ": " + gaji);

            System.out.print("Nama Karyawan: ");
            namaKaryawan.add(input.next());

            System.out.print("Input data karyawan baru? (y/n): ");
            String lanjut = input.next();

            if (lanjut.equals("n") || lanjut.equals("N")) {
                break;
            }

            karyawanKe++;
        } while (true);

        if (namaKaryawan.isEmpty()) {
            System.out.println("Tidak ada data karyawan yang diinput.");
            return;
        }

        System.out.println("\nData Semua Karyawan:");
        for (int i = 0; i < namaKaryawan.size(); i++) {
            System.out.println("Karyawan ke-" + (i + 1));
            System.out.println("Nama: " + namaKaryawan.get(i));
            System.out.println("Departemen: " + departemen[pilihanDepartemen.get(i)]);
            System.out.println("Jabatan: " + jabatan[pilihanJabatan.get(i)]);
            System.out.println("Jumlah Anak: " + jumlahAnak.get(i));
            System.out.println("Total Gaji: " + totalGaji.get(i));
            System.out.println();
        }

        double gajiTertinggi = -1.0;
        double gajiTerendah = Double.MAX_VALUE;
        int indeksTertinggi = -1;
        int indeksTerendah = -1;

        for (int i = 0; i < totalGaji.size(); i++) {
            double gajiSaatIni = totalGaji.get(i);

            if (gajiSaatIni > gajiTertinggi) {
                gajiTertinggi = gajiSaatIni;
                indeksTertinggi = i;
            }

            if (gajiSaatIni < gajiTerendah) {
                gajiTerendah = gajiSaatIni;
                indeksTerendah = i;
            }
        }

        System.out.println("--- Analisis Gaji Karyawan ---");
        System.out.println("Karyawan dengan Gaji Tertinggi: Karyawan ke-" + (indeksTertinggi + 1)
                + " | Total Gaji: " + gajiTertinggi);
        System.out.println("Karyawan dengan Gaji Terendah: Karyawan ke-" + (indeksTerendah + 1)
                + " | Total Gaji: " + gajiTerendah);
    }
}