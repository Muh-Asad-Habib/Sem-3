public class Array {
    public static void main(String[] args) {

        // 1. Deklarasi dan Inisialisasi Array
        // Membuat sebuah array integer bernama 'nilai' dengan 5 elemen.
        int[] nilai = new int[5];

        // 2. Mengisi elemen-elemen array
        // Indeks array di Java dimulai dari 0.
        nilai[0] = 85;
        nilai[1] = 90;
        nilai[2] = 78;
        nilai[3] = 95;
        nilai[4] = 88;

        System.out.println("## Menampilkan Isi Array ##");

        // 3. Mengakses dan menampilkan elemen array menggunakan perulangan (loop)
        for (int i = 0; i < nilai.length; i++) {
            System.out.println("Nilai ke-" + (i + 1) + ": " + nilai[i]);
        }

        System.out.println("\n----------------------------------\n");

        // 4. Menghitung jumlah total nilai dalam array
        int total = 0;
        // Menggunakan perulangan 'for-each' yang lebih sederhana
        for (int angka : nilai) {
            total = total + angka; // atau bisa disingkat 'total += angka;'
        }

        System.out.println("## Hasil Perhitungan ##");
        System.out.println("Jumlah total dari semua nilai adalah: " + total);

        // Menghitung nilai rata-rata
        double rataRata = (double) total / nilai.length;
        System.out.println("Nilai rata-ratanya adalah: " + rataRata);
    }
}