import java.util.Scanner;

public class HitungGajiPegawaiArray1 {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        String[] departemen = {"IT", "Keuangan", "Produksi"};
        String[] jabatan = {"Staff", "Supervisor", "Manager"};
        double[] gajiPokok = {3000, 5000, 8000};
        double[] tunjanganKeluarga = {1000, 1500, 2000};
        double[] tunjanganAnak = {500, 600, 700};
        double pajak = 0.02;

        int kapasitas = 2;
        String[] namaKaryawan = new String[kapasitas];
        int[] pilihanDepartemen = new int[kapasitas];
        int[] pilihanJabatan = new int[kapasitas];
        int[] pilihanStatus = new int[kapasitas];
        int[] jumlahAnak = new int[kapasitas];
        double[] totalGaji = new double[kapasitas];

        int karyawanKe = 0;

        do {
            if (karyawanKe >= kapasitas) {
                int kapasitasBaru = kapasitas * 2;

                String[] namaBaru = new String[kapasitasBaru];
                int[] deptBaru = new int[kapasitasBaru];
                int[] jabatanBaru = new int[kapasitasBaru];
                int[] statusBaru = new int[kapasitasBaru];
                int[] anakBaru = new int[kapasitasBaru];
                double[] gajiBaru = new double[kapasitasBaru];

                for (int i = 0; i < kapasitas; i++) {
                    namaBaru[i] = namaKaryawan[i];
                    deptBaru[i] = pilihanDepartemen[i];
                    jabatanBaru[i] = pilihanJabatan[i];
                    statusBaru[i] = pilihanStatus[i];
                    anakBaru[i] = jumlahAnak[i];
                    gajiBaru[i] = totalGaji[i];
                }

                namaKaryawan = namaBaru;
                pilihanDepartemen = deptBaru;
                pilihanJabatan = jabatanBaru;
                pilihanStatus = statusBaru;
                jumlahAnak = anakBaru;
                totalGaji = gajiBaru;

                kapasitas = kapasitasBaru;
            }

            System.out.println("Data Karyawan ke-" + (karyawanKe + 1));

            System.out.println("Pilih Departemen:");
            for (int i = 0; i < departemen.length; i++) {
                System.out.println((i + 1) + ". " + departemen[i]);
            }
            System.out.print("Pilihan Departemen: ");
            pilihanDepartemen[karyawanKe] = input.nextInt() - 1;

            System.out.println("Pilih Jabatan:");
            for (int i = 0; i < jabatan.length; i++) {
                System.out.println((i + 1) + ". " + jabatan[i]);
            }
            System.out.print("Pilihan Jabatan: ");
            pilihanJabatan[karyawanKe] = input.nextInt() - 1;

            System.out.println("Pilih Status Pernikahan:");
            System.out.println("1. Belum Menikah");
            System.out.println("2. Menikah");
            System.out.println("3. Duda/Janda");
            System.out.print("Pilihan Status Pernikahan: ");
            int status = input.nextInt();
            pilihanStatus[karyawanKe] = status;

            double tunjanganKeluargaPegawai = 0.0;
            double tunjanganAnakPegawai = 0.0;

            int jabIndex = pilihanJabatan[karyawanKe];

            if (status == 2) { // Menikah
                System.out.print("Jumlah Anak: ");
                int anak = input.nextInt();
                jumlahAnak[karyawanKe] = anak;

                if (anak > 0 && anak <= 3) {
                    tunjanganKeluargaPegawai = tunjanganKeluarga[jabIndex];
                    tunjanganAnakPegawai = tunjanganAnak[jabIndex] * anak;
                } else if (anak > 3) {
                    tunjanganKeluargaPegawai = tunjanganKeluarga[jabIndex];
                }
            } else if (status == 3) {
                tunjanganKeluargaPegawai = tunjanganKeluarga[jabIndex];
                jumlahAnak[karyawanKe] = 0;
            } else {
                jumlahAnak[karyawanKe] = 0;
            }

            double gaji = gajiPokok[jabIndex] + tunjanganKeluargaPegawai + tunjanganAnakPegawai;
            double pajakPegawai = gaji * pajak;
            gaji -= pajakPegawai;

            totalGaji[karyawanKe] = gaji;

            System.out.println("Total Gaji Karyawan ke-" + (karyawanKe + 1) + ": " + gaji);

            System.out.print("Nama Karyawan: ");
            namaKaryawan[karyawanKe] = input.next();

            System.out.print("Input data karyawan baru? (y/n): ");
            String lanjut = input.next();
            if (lanjut.equalsIgnoreCase("n")) {
                break;
            }
            karyawanKe++;

        } while (true);

        System.out.println("\nData Semua Karyawan:");
        for (int i = 0; i < karyawanKe; i++) {
            System.out.println("Karyawan ke-" + (i + 1));
            System.out.println("Nama: " + namaKaryawan[i]);
            System.out.println("Departemen: " + departemen[pilihanDepartemen[i]]);
            System.out.println("Jabatan: " + jabatan[pilihanJabatan[i]]);
            System.out.println("Jumlah Anak: " + jumlahAnak[i]);
            System.out.println("Total Gaji: " + totalGaji[i]);
            System.out.println();
        }

        input.close();
    }
}